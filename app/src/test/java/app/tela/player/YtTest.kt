package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class YtTest {
    private fun fx(name: String): String {
        val f = listOf("src/test/resources/yt/$name.html", "app/src/test/resources/yt/$name.html").map(::File).first { it.exists() }
        return f.readText()
    }

    @Test fun urlHelpers() {
        assertTrue(Yt.isYouTubeUrl("https://www.youtube.com/@CazeTV/live"))
        assertFalse(Yt.isYouTubeUrl("https://tvbrasil-stream.ebc.com.br/index.m3u8"))
        assertEquals("@CazeTV", Yt.handleOf("https://www.youtube.com/@CazeTV/live"))
        assertEquals("@legadilettanti", Yt.handleOf("https://www.youtube.com/@legadilettanti/streams"))
        assertEquals("channel/UC123", Yt.handleOf("https://www.youtube.com/channel/UC123/live?x=1"))
        assertTrue(Yt.usesStreamsList("https://www.youtube.com/@legadilettanti/streams"))
        assertFalse(Yt.usesStreamsList("https://www.youtube.com/@CazeTV/live"))
        assertEquals("https://www.youtube.com/@legadilettanti/live", Yt.liveUrl("https://www.youtube.com/@legadilettanti/streams"))
        assertEquals("https://www.youtube.com/watch?v=abcdefghijk", Yt.watchUrl("abcdefghijk"))
    }

    @Test fun parsesLivePage() {
        val li = Yt.parse(fx("live"))
        assertTrue(li.live); assertEquals("7s6IIFdlRtU", li.videoId)
        assertTrue(li.title, li.title.contains("NBB"))
        val li2 = Yt.parse(fx("live2"))
        assertTrue(li2.live); assertEquals("zoIU3k7W92I", li2.videoId)
    }

    @Test fun livePageWithoutCanonical() {
        val li = Yt.parse(fx("live_noncanonical"))
        assertTrue(li.live); assertEquals(11, li.videoId.length)
        assertTrue(li.title, li.title.startsWith("AO VIVO"))
    }

    @Test fun upcomingAndOfflineAreNotLive() {
        assertFalse(Yt.parse(fx("upcoming")).live)
        assertFalse(Yt.parse(fx("upcoming2")).live)
        assertFalse(Yt.parse(fx("offline")).live)
        assertFalse(Yt.parse("<html>nada</html>").live)
        assertTrue(Yt.canStop(fx("offline")))
    }

    @Test fun unescapes() {
        assertEquals("A & B \"C\"", Yt.htmlUnescape("A &amp; B &quot;C&quot;"))
        assertEquals("x & y/z", Yt.jsonUnescape("x \\u0026 y\\/z"))
    }

    @Test fun youtubeListIsOfficialFormat() {
        val f = listOf("src/main/assets/youtube.m3u", "app/src/main/assets/youtube.m3u").map(::File).first { it.exists() }
        val r = M3uParser.parse(f.readText())
        assertTrue(r.channels.size >= 60)
        val groups = r.channels.map { it.group }.toSet()
        assertEquals(setOf("YouTube", "YouTube · Esportes Brasil", "YouTube · Federações", "YouTube · Esportes Mundo", "YouTube · Filmes (Português)", "YouTube · Filmes Clássicos"), groups)
        r.channels.forEach { c ->
            assertTrue(c.url, Regex("^https://www\\.youtube\\.com/@[A-Za-z0-9_.\\-]+/(live|streams|videos)$").matches(c.url) ||
                Regex("^https://www\\.youtube\\.com/channel/UC[A-Za-z0-9_\\-]{22}/videos$").matches(c.url))
            assertTrue(c.isYouTube)
        }
        assertEquals("urls must be unique", r.channels.size, r.channels.map { it.url.lowercase() }.toSet().size)
        // one handle may appear only once per kind (live/streams vs videos): NetMovies has both /live and /videos
        assertEquals("handles must be unique per kind", r.channels.size, r.channels.map { Yt.handleOf(it.url).lowercase() + "|" + Yt.usesVideosList(it.url) }.toSet().size)
        // known typo-squats must never appear
        val bad = setOf("@f1", "@fivb", "@ijf", "@lnftv", "@cbfs", "@nsports_oficial", "@fastTvOfficial".lowercase(), "@vidioindonesia", "@bepitv", "@metropoles", "@tvmax", "@ivc", "@ivcnetwork")
        r.channels.forEach { assertFalse(it.url, Yt.handleOf(it.url).lowercase() in bad) }
        val names = r.channels.associate { it.name to it.url }
        assertEquals("https://www.youtube.com/@LNFoficial/live", names["LNFTV (Liga Nacional de Futsal)"])
        assertEquals("https://www.youtube.com/@paolozerbi1121/live", names["Paolo Zerbi (Lombardia – Eccellenza/Promozione)"])
        assertEquals("https://www.youtube.com/@bepitv_/streams", names["Be.Pi TV (Serie D / Eccellenza / Serie B Femminile)"])
        assertTrue(names.containsKey("Liga FUTVE (Venezuela)"))
        assertEquals("https://www.youtube.com/@germanfootball/live", names["German Football (DFB)"])
        assertEquals("https://www.youtube.com/@metropolesesportes/streams", names["Metrópoles Esportes"])
        assertEquals("https://www.youtube.com/@NicaSportsTV/live", names["NicaSports (Nicarágua)"])
        assertEquals("https://www.youtube.com/@TVMAXPANAMAYT/live", names["TVMAX Panamá (TVN)"])
        assertEquals("https://www.youtube.com/@IVCNetworks/live", names["IVC Networks (Venezuela)"])
    }

    @Test fun onDemandVideosChannels() {
        assertTrue(Yt.usesVideosList("https://www.youtube.com/@looke/videos"))
        assertTrue(Yt.usesVideosList("https://www.youtube.com/@looke/videos/"))
        assertFalse(Yt.usesVideosList("https://www.youtube.com/@looke/live"))
        assertFalse(Yt.usesStreamsList("https://www.youtube.com/@looke/videos"))
        assertEquals("@looke", Yt.handleOf("https://www.youtube.com/@looke/videos"))
        assertEquals("channel/UCy6sWF4taso5GtrfDGhwpBA", Yt.handleOf("https://www.youtube.com/channel/UCy6sWF4taso5GtrfDGhwpBA/videos"))
        assertEquals("https://www.youtube.com/@looke/videos", Yt.videosUrl("https://www.youtube.com/@looke/live"))
        assertEquals("https://www.youtube.com/channel/UCy6sWF4taso5GtrfDGhwpBA/videos", Yt.videosUrl("https://www.youtube.com/channel/UCy6sWF4taso5GtrfDGhwpBA/videos"))
        assertTrue(Yt.isOnDemand(Channel("NetMovies", "https://www.youtube.com/@looke/videos")))
        assertFalse(Yt.isOnDemand(Channel("NetMovies", "https://www.youtube.com/@looke/live")))
        // never a live entry, never checked, never in "Ao vivo agora"
        assertEquals(null, Yt.info(Channel("NetMovies", "https://www.youtube.com/@looke/videos")))
        var called = false; var got: LiveInfo? = LiveInfo(true)
        Yt.checkOne(Channel("NetMovies", "https://www.youtube.com/@looke/videos")) { called = true; got = it }
        assertTrue(called); assertEquals(null, got)
    }

    @Test fun filmesSectionHasOfficialChannels() {
        val f = listOf("src/main/assets/youtube.m3u", "app/src/main/assets/youtube.m3u").map(::File).first { it.exists() }
        val ch = M3uParser.parse(f.readText()).channels
        val pt = ch.filter { it.group == "YouTube · Filmes (Português)" }.map { it.url }
        val cl = ch.filter { it.group == "YouTube · Filmes Clássicos" }.map { it.url }
        assertEquals(listOf("@looke/live", "@looke/videos", "@FilmelierTVBR/videos", "@europafilmes/videos", "@O2PlayFilmes/videos", "@SwenFilmes/videos", "@museumazzaropi/videos", "@CanalEba/videos", "@filmplusbr/videos", "channel/UC8L4Qu7R0S1MHpVWjO6xx9A/videos").map { "https://www.youtube.com/$it" }, pt)
        assertEquals(listOf("@SFStudiosClassics/videos", "channel/UCy6sWF4taso5GtrfDGhwpBA/videos", "@Mosfilm_eng/videos", "@loc/videos", "@britishfilminstitute/videos", "@KoreanFilm/videos", "@CultCinemaClassics/videos").map { "https://www.youtube.com/$it" }, cl)
        (pt + cl).forEach { assertTrue(Yt.isYouTubeUrl(it)) }
        // only the single NetMovies /live entry is eligible for the live refresh among the new ones
        assertEquals(listOf("https://www.youtube.com/@looke/live"), (pt + cl).filter { !Yt.usesVideosList(it) })
        assertEquals(10, pt.size); assertEquals(7, cl.size); assertEquals(17, pt.size + cl.size)
    }

    @Test fun wvcMime() {
        assertEquals("application/x-mpegURL", Wvc.mimeFor(Channel("a", "https://x.com/live/index.m3u8")))
        assertEquals("audio/*", Wvc.mimeFor(Channel("r", "https://flow.example.br:8008/radio-128.mp3")))
        assertEquals("audio/*", Wvc.mimeFor(Channel("r", "https://x.com/stream", group = "Rádios")))
        assertEquals("video/*", Wvc.mimeFor(Channel("v", "https://x.com/live/123.ts")))
        assertEquals("application/dash+xml", Wvc.mimeFor(Channel("d", "https://x.com/a.mpd")))
    }
}
