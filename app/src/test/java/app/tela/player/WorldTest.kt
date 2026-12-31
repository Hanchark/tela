package app.tela.player

import org.junit.Assert.*
import org.junit.Test

class WorldTest {

    @Test
    fun flagAndPortugueseNames() {
        assertEquals("🇧🇷", World.flagForCode("BR"))
        assertEquals("🇹🇷", World.flagForCode("tr"))
        assertEquals("🇬🇧", World.flagForCode("UK"))
        assertEquals("🇯🇵", World.flagForCode("JP"))
        assertEquals("Brasil", World.portugueseName("BR", "Brazil"))
        assertEquals("Turquia", World.portugueseName("TR", "Turkey"))
        assertEquals("Reino Unido", World.portugueseName("UK", "United Kingdom"))
        assertEquals("Japão", World.portugueseName("JP", "Japan"))
        assertEquals("Portugal", World.portugueseName("PT", "Portugal"))
    }

    @Test
    fun parsesFamelackCountriesMetadata() {
        val sample = """
            {
              "BR": {"country": "Brazil", "hasChannels": true, "channelCount": 195},
              "TR": {"country": "Turkey", "hasChannels": true, "channelCount": 181},
              "UK": {"country": "United Kingdom", "hasChannels": true, "channelCount": 221},
              "AQ": {"country": "Antarctica", "hasChannels": false, "channelCount": 0}
            }
        """.trimIndent()
        val list = World.parseCountriesJson(sample)
        assertEquals(3, list.size)
        assertEquals(listOf("BR", "UK", "TR"), list.map { it.code })
        assertEquals("Reino Unido", list[1].namePt)
        assertEquals("🇬🇧", list[1].flag)
    }

    @Test
    fun parsesFamelackCountryChannelsAndFiltersGeoAndNsfw() {
        val tr = WorldCountry("TR", "Turquia", "Turkey", "🇹🇷", 181)
        val json = """
            [
              {
                "name": "24 TV",
                "sources": {
                  "streams": [
                    "https://kanal24-live.lg.mncdn.com/kanal24_turkmedya/live.m3u8",
                    "https://tv.ensonhaber.com/tv24/tv24.m3u8"
                  ],
                  "youtube": ["https://www.youtube-nocookie.com/embed/qFKEi2BqHYc"]
                },
                "languages": ["tur"],
                "country": "tr",
                "isGeoBlocked": false
              },
              {
                "name": "Blocked TV",
                "sources": {"streams": ["https://example.com/geo.m3u8"]},
                "languages": ["tur"],
                "isGeoBlocked": true
              },
              {
                "name": "Adult XXX TV",
                "sources": {"streams": ["https://example.com/xxx.m3u8"]},
                "languages": ["eng"],
                "isGeoBlocked": false
              },
              {
                "name": "YT News TR",
                "sources": {"youtube": ["https://www.youtube-nocookie.com/embed/3Z7ZOgCT4SU"]},
                "languages": ["tur"],
                "isGeoBlocked": false
              }
            ]
        """.trimIndent()
        val logos = mapOf("24 tv" to "https://i.imgur.com/8FO41es.png")
        val chs = World.parseFamelackCountryJson(json, tr, logos)
        assertEquals(2, chs.size)

        val ch1 = chs[0]
        assertEquals("24 TV", ch1.name)
        assertEquals("https://kanal24-live.lg.mncdn.com/kanal24_turkmedya/live.m3u8", ch1.url)
        assertEquals(listOf("https://tv.ensonhaber.com/tv24/tv24.m3u8"), ch1.fallbackUrls)
        assertEquals("https://i.imgur.com/8FO41es.png", ch1.logo)
        assertEquals("TUR", ch1.lang)
        assertEquals("world:tr", ch1.listId)
        assertTrue(ch1.isWorld)
        assertFalse(ch1.isYouTube)

        val ch2 = chs[1]
        assertEquals("YT News TR", ch2.name)
        assertEquals("https://www.youtube.com/watch?v=3Z7ZOgCT4SU", ch2.url)
        assertTrue(ch2.isYouTube)
        assertEquals("3Z7ZOgCT4SU", Yt.directVideoId(ch2.url))
    }

    @Test
    fun parsesIptvOrgM3uFallbackAndFiltersNsfwAndGeoBlocked() {
        val tr = WorldCountry("TR", "Turquia", "Turkey", "🇹🇷", 10)
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-logo="https://i.imgur.com/a.png" group-title="News",24 TV (1080p)
            https://kanal24.example/live.m3u8
            #EXTINF:-1 group-title="XXX",Redlight HD
            https://xxx.example/live.m3u8
            #EXTINF:-1 group-title="General",Geo Channel [Geo-blocked]
            https://geo.example/live.m3u8
        """.trimIndent()
        val chs = World.parseIptvOrgM3u(m3u, tr)
        assertEquals(1, chs.size)
        assertEquals("24 TV", chs[0].name)
        assertEquals("https://i.imgur.com/a.png", chs[0].logo)
        assertEquals("world:tr", chs[0].listId)
    }

    @Test
    fun directYouTubeVideoIdExtraction() {
        assertEquals("qFKEi2BqHYc", Yt.directVideoId("https://www.youtube-nocookie.com/embed/qFKEi2BqHYc"))
        assertEquals("3Z7ZOgCT4SU", Yt.directVideoId("https://www.youtube.com/watch?v=3Z7ZOgCT4SU"))
        assertEquals("-RogqxfnBdg", Yt.directVideoId("https://youtu.be/-RogqxfnBdg"))
        assertNull(Yt.directVideoId("https://www.youtube.com/@CazeTV/live"))
        assertTrue(Yt.isYouTubeUrl("https://www.youtube-nocookie.com/embed/qFKEi2BqHYc"))
    }
}
