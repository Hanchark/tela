package app.tela.player

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executors

/**
 * Logo loader (1.3.0): memory LRU + persistent disk cache in cacheDir/logos, safe downsampling,
 * optional circular crop, de-duplicated downloads and view-recycling protection.
 *
 * - The view is tagged with the request key; a result is only applied if the view still wants that key
 *   (RecyclerView rebinds the same ImageView for another channel while a download is in flight).
 * - Bitmaps are never recycled by hand: the LRU just drops references, so a bitmap still shown by a view stays valid.
 * - Downloads go to a temp file and are renamed when complete (a half-written file is never decoded).
 * - Failed URLs are retried after [RETRY_MS] instead of never.
 */
object ImageLoader {
    private const val MAX_BYTES = 3L * 1024 * 1024
    private const val RETRY_MS = 15 * 60 * 1000L
    private const val DISK_MAX = 40L * 1024 * 1024
    private val pool = Executors.newFixedThreadPool(4)
    private val main = Handler(Looper.getMainLooper())
    private val mem = object : LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 10).toInt().coerceIn(8 shl 20, 32 shl 20)) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }
    private val failed = HashMap<String, Long>()
    private val pending = HashMap<String, MutableList<(Bitmap?) -> Unit>>()
    private var dir: File? = null

    fun init(c: Context) {
        val d = File(c.cacheDir, "logos").apply { mkdirs() }
        dir = d
        pool.execute { runCatching { trim(d) } }
    }

    fun key(url: String, sizePx: Int, circle: Boolean) = "$url@$sizePx${if (circle) "c" else ""}"

    /**
     * Loads [url] into [iv]. [onResult] runs on the main thread: immediately with true (memory hit) or false
     * (keep/show the placeholder), and later with true when the image arrives and the view still wants it.
     */
    fun load(url: String, iv: ImageView, sizePx: Int = 320, circle: Boolean = false, onResult: (Boolean) -> Unit) {
        val k = key(url, sizePx, circle)
        iv.tag = k
        if (url.isBlank() || !url.startsWith("http") && !url.startsWith("file:")) { onResult(false); return }
        mem.get(k)?.let { iv.setImageBitmap(it); onResult(true); return }
        onResult(false)
        synchronized(failed) { failed[url]?.let { if (System.currentTimeMillis() - it < RETRY_MS) return else failed.remove(url) } }
        val cb: (Bitmap?) -> Unit = { bmp -> if (bmp != null && iv.tag == k) { iv.setImageBitmap(bmp); onResult(true) } }
        val first = synchronized(pending) {
            val l = pending[k]
            if (l != null) { l.add(cb); false } else { pending[k] = mutableListOf(cb); true }
        }
        if (!first) return
        pool.execute {
            val bmp = try { fetch(url, sizePx, circle) } catch (_: Throwable) { null }
            main.post {
                if (bmp == null) synchronized(failed) { failed[url] = System.currentTimeMillis() } else mem.put(k, bmp)
                val cbs = synchronized(pending) { pending.remove(k) }.orEmpty()
                cbs.forEach { it(bmp) }
            }
        }
    }

    /** Old call shape kept for the player screens. */
    fun load(url: String, iv: ImageView, onResult: (Boolean) -> Unit) = load(url, iv, 320, false, onResult)

    private fun fileFor(url: String): File? {
        val d = dir ?: return null
        val h = MessageDigest.getInstance("SHA-1").digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
        return File(d, h)
    }

    private fun fetch(url: String, sizePx: Int, circle: Boolean): Bitmap? {
        val f: File = if (url.startsWith("file:")) File(url.removePrefix("file://").removePrefix("file:")) else {
            val target = fileFor(url) ?: return null
            if (!target.exists() || target.length() == 0L) {
                val tmp = File(target.path + ".part")
                Net.open(url).use { inp ->
                    tmp.outputStream().use { out ->
                        val buf = ByteArray(16 * 1024); var total = 0L
                        while (true) {
                            val n = inp.read(buf); if (n < 0) break
                            total += n; if (total > MAX_BYTES) throw java.io.IOException("logo too big")
                            out.write(buf, 0, n)
                        }
                    }
                }
                if (!tmp.renameTo(target)) { tmp.delete(); return null }
            } else target.setLastModified(System.currentTimeMillis())
            target
        }
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, o)
        if (o.outWidth <= 0 || o.outHeight <= 0) { if (!url.startsWith("file:")) f.delete(); return null }
        val want = sizePx.coerceIn(48, 640)
        var s = 1
        while (o.outWidth / (s * 2) >= want && o.outHeight / (s * 2) >= want) s *= 2
        val raw = BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = s }) ?: return null
        return if (circle) circleCrop(raw, want) else raw
    }

    /** Center-crop to a square of [size] px and mask it to a smooth anti-aliased circle. */
    fun circleCrop(src: Bitmap, size: Int): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val side = minOf(src.width, src.height).toFloat()
        val scale = size / side
        val m = android.graphics.Matrix().apply {
            postTranslate(-(src.width - side) / 2f, -(src.height - side) / 2f)
            postScale(scale, scale)
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).also { it.setLocalMatrix(m) }
        }
        c.drawCircle(size / 2f, size / 2f, size / 2f, p)
        return out
    }

    /** Keeps the disk cache under [DISK_MAX] (oldest first) and drops stale partial files. */
    private fun trim(d: File) {
        val files = d.listFiles()?.toMutableList() ?: return
        files.filter { it.name.endsWith(".part") }.forEach { it.delete() }
        var total = files.filter { it.exists() }.sumOf { it.length() }
        for (f in files.filter { it.exists() }.sortedBy { it.lastModified() }) {
            if (total <= DISK_MAX) break
            total -= f.length(); f.delete()
        }
    }
}
