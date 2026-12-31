package app.tela.player

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader
import java.io.PushbackInputStream
import java.io.Writer

/**
 * 1.4.1: reads a picked / opened .m3u or .m3u8 file in the background, streaming it into a temp file
 * in cacheDir (decoded as UTF-8 text, gunzipped if needed) and then inspecting that temp file line by
 * line. The whole playlist is never held as one String.
 */
object PlaylistFiles {
    class Result(
        val file: File?,
        val displayName: String,
        val inspection: M3uParser.Inspection?,
        val error: String?,
    ) {
        val ok: Boolean get() = file != null && error == null && inspection?.kind == M3uParser.Kind.CHANNELS
        val channels: Int get() = inspection?.channels ?: 0
        val listName: String get() = M3uParser.listNameFromFile(displayName)
    }

    private const val MAX_LINE = 1 shl 20

    private fun dir(c: Context) = File(c.cacheDir, "import").apply { mkdirs() }

    /** Deletes temp imports older than a day (left over if the app was closed mid-import). */
    fun cleanOld(c: Context) {
        val limit = System.currentTimeMillis() - 24 * 3600_000L
        dir(c).listFiles()?.forEach { if (it.lastModified() < limit) it.delete() }
    }

    fun displayName(c: Context, uri: Uri): String {
        var name: String? = null
        runCatching {
            c.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cur ->
                if (cur.moveToFirst() && !cur.isNull(0)) name = cur.getString(0)
            }
        }
        if (name.isNullOrBlank()) name = uri.lastPathSegment?.substringAfterLast('/')?.let { Uri.decode(it) }
        return name?.takeIf { it.isNotBlank() } ?: "lista"
    }

    /** Must be called off the main thread. Never throws: failures (including OutOfMemoryError) become [Result.error]. */
    fun readToTemp(c: Context, uri: Uri): Result {
        val display = displayName(c, uri)
        var tmp: File? = null
        try {
            val input = c.contentResolver.openInputStream(uri) ?: return Result(null, display, null, "Não consegui abrir o arquivo.")
            tmp = File.createTempFile("lista-", ".m3u", dir(c))
            var tooLong = false
            input.use { raw ->
                BufferedReader(openText(raw), 64 * 1024).use { reader ->
                    tmp.bufferedWriter(Charsets.UTF_8, 64 * 1024).use { out ->
                        if (!copyLines(reader, out)) tooLong = true
                    }
                }
            }
            if (tooLong) {
                tmp.delete()
                return Result(null, display, null, M3uParser.MSG_NOT_PLAYLIST)
            }
            val inspection = tmp.bufferedReader(Charsets.UTF_8, 64 * 1024).use { M3uParser.inspect(it) }
            val error = when (inspection.kind) {
                M3uParser.Kind.CHANNELS -> null
                M3uParser.Kind.HLS_SEGMENTS -> M3uParser.MSG_SEGMENTS
                M3uParser.Kind.NO_CHANNELS -> M3uParser.MSG_NO_CHANNELS
                M3uParser.Kind.NOT_PLAYLIST -> M3uParser.MSG_NOT_PLAYLIST
            }
            if (error != null) { tmp.delete(); return Result(null, display, inspection, error) }
            return Result(tmp, display, inspection, null)
        } catch (e: Throwable) {
            tmp?.delete()
            val msg = if (e is OutOfMemoryError) "O arquivo é grande demais para a memória deste aparelho."
            else "Não consegui ler o arquivo: " + (e.message ?: e.javaClass.simpleName)
            return Result(null, display, null, msg)
        }
    }

    /** Copies line by line. Returns false if a single line is absurdly long (binary / not a playlist). */
    private fun copyLines(reader: BufferedReader, out: Writer): Boolean {
        val sb = StringBuilder(256)
        val buf = CharArray(16 * 1024)
        var skipLf = false
        while (true) {
            val n = reader.read(buf)
            if (n < 0) break
            var i = 0
            while (i < n) {
                val ch = buf[i]
                if (skipLf) {
                    skipLf = false
                    if (ch == '\n') { i++; continue }
                }
                if (ch == '\n' || ch == '\r') {
                    if (sb.length > MAX_LINE) return false
                    out.write(sb.toString()); out.write("\n")
                    sb.setLength(0)
                    if (ch == '\r') skipLf = true
                    i++
                    continue
                }
                sb.append(ch)
                if (sb.length > MAX_LINE) return false
                i++
            }
        }
        if (sb.isNotEmpty()) { out.write(sb.toString()); out.write("\n") }
        return true
    }

    /** Gunzips if needed and picks UTF-8 (default) or UTF-16 by BOM. */
    private fun openText(raw: InputStream): java.io.Reader {
        val un = Net.maybeGunzip(raw)
        val pb = PushbackInputStream(BufferedInputStream(un, 64 * 1024), 4)
        val head = ByteArray(4)
        var n = 0
        while (n < 4) { val r = pb.read(head, n, 4 - n); if (r < 0) break; n += r }
        var skip = 0
        val charset = when {
            n >= 2 && head[0] == 0xFF.toByte() && head[1] == 0xFE.toByte() -> { skip = 2; Charsets.UTF_16LE }
            n >= 2 && head[0] == 0xFE.toByte() && head[1] == 0xFF.toByte() -> { skip = 2; Charsets.UTF_16BE }
            n >= 3 && head[0] == 0xEF.toByte() && head[1] == 0xBB.toByte() && head[2] == 0xBF.toByte() -> { skip = 3; Charsets.UTF_8 }
            else -> Charsets.UTF_8
        }
        if (n > 0) pb.unread(head, 0, n)
        var skipped = 0
        while (skipped < skip) { val r = pb.read(); if (r < 0) break; skipped++ }
        return InputStreamReader(pb, charset)
    }
}

