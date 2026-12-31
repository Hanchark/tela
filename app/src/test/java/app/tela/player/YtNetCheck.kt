package app.tela.player

import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Manual network check (skipped unless TELA_NET=1): runs the app's own live check on every built-in YouTube channel. */
class YtNetCheck {
    @Test fun liveNow() {
        assumeTrue(System.getenv("TELA_NET") == "1")
        val f = listOf("src/main/assets/youtube.m3u", "app/src/main/assets/youtube.m3u").map(::File).first { it.exists() }
        val chans = M3uParser.parse(f.readText()).channels
        val out = java.util.Collections.synchronizedList(ArrayList<String>())
        val ex = Executors.newFixedThreadPool(6)
        val t0 = System.currentTimeMillis()
        chans.forEach { c -> ex.execute {
            val r = runCatching { Yt.fetch(Yt.handleOf(c.url)) }
            out.add(r.fold({ "${if (it.live) "LIVE" else "off "} | ${c.group} | ${c.name} | ${it.videoId} | ${it.title}" }, { "ERR  | ${c.group} | ${c.name} | ${it.message}" }))
        } }
        ex.shutdown(); ex.awaitTermination(10, TimeUnit.MINUTES)
        File(System.getProperty("java.io.tmpdir"), "tela_live.txt").writeText(out.sorted().joinToString("\n") + "\nelapsed ms: ${System.currentTimeMillis() - t0}\n")
    }
}
