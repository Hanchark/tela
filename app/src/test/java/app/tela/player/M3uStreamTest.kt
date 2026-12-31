package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedReader
import java.io.StringReader

class M3uStreamTest {
    private val sample = """
        #EXTM3U url-tvg="https://epg.example.com/guide.xml.gz, https://epg2.example.com/g.xml"
        #EXTINF:-1 tvg-id="Canal.Um" tvg-name="Canal Um HD" tvg-logo="https://logo/1.png" group-title="Notícias, Brasil",Canal Um, HD
        http://example.com/live/1.m3u8
        #EXTINF:-1 tvg-id="" group-title="Filmes",Sem ID
        #EXTVLCOPT:http-user-agent=MeuPlayer/2.0
        #EXTVLCOPT:http-referrer=https://site.example/
        http://example.com/live/2.ts
        #EXTINF:0,Kodi Style
        #EXTGRP:Esportes
        https://example.com/k.m3u8|User-Agent=Foo%20Bar&Referer=https://r.example/
        # comment line
        http://example.com/bare/stream
        #EXTINF:-1 tvg-chno="42" group-title="X",Numbered
        https://example.com/n.m3u8
    """.trimIndent()

    private fun reader(s: String) = BufferedReader(StringReader(s))

    private fun same(a: ParsedM3u, b: ParsedM3u) {
        assertEquals(a.epgUrls, b.epgUrls)
        assertEquals(a.channels.size, b.channels.size)
        a.channels.zip(b.channels).forEach { (x, y) ->
            assertEquals(x.name, y.name); assertEquals(x.url, y.url); assertEquals(x.group, y.group)
            assertEquals(x.logo, y.logo); assertEquals(x.tvgId, y.tvgId); assertEquals(x.tvgName, y.tvgName)
            assertEquals(x.userAgent, y.userAgent); assertEquals(x.referrer, y.referrer)
            assertEquals(x.listId, y.listId); assertEquals(x.number, y.number)
        }
    }

    @Test fun streamingParseMatchesStringParse() {
        same(M3uParser.parse(sample, "L1", "UA", "REF"), M3uParser.parse(reader(sample), "L1", "UA", "REF"))
        val bom = "\uFEFF" + sample.replace("\n", "\r\n")
        same(M3uParser.parse(bom), M3uParser.parse(reader(bom)))
        same(M3uParser.parse(""), M3uParser.parse(reader("")))
    }

    @Test fun largePlaylistStreams() {
        val sb = StringBuilder("#EXTM3U\n")
        for (i in 1..20_000) {
            sb.append("#EXTINF:-1 tvg-id=\"c$i\" group-title=\"Grupo " + (i % 50) + "\",Canal $i\n")
            sb.append("https://example.com/live/$i.m3u8\n")
        }
        val text = sb.toString()
        val streamed = M3uParser.parse(reader(text), "big")
        assertEquals(20_000, streamed.channels.size)
        same(M3uParser.parse(text, "big"), streamed)
        val ins = M3uParser.inspect(reader(text))
        assertEquals(M3uParser.Kind.CHANNELS, ins.kind)
        assertEquals(20_000, ins.channels)
    }

    @Test fun detectsHlsSegmentManifest() {
        val hls = """
            #EXTM3U
            #EXT-X-VERSION:3
            #EXT-X-TARGETDURATION:10
            #EXT-X-MEDIA-SEQUENCE:0
            #EXTINF:10.0,
            segment0.ts
            #EXTINF:10.0,
            segment1.ts
            #EXT-X-ENDLIST
        """.trimIndent()
        val ins = M3uParser.inspect(reader(hls))
        assertEquals(M3uParser.Kind.HLS_SEGMENTS, ins.kind)
        assertEquals(0, ins.channels)
        assertEquals(2, ins.relativeMedia)

        val master = """
            #EXTM3U
            #EXT-X-STREAM-INF:BANDWIDTH=800000
            low/index.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=2000000
            high/index.m3u8
        """.trimIndent()
        assertEquals(M3uParser.Kind.HLS_SEGMENTS, M3uParser.inspect(master).kind)
    }

    @Test fun plainUrlListIsAccepted() {
        val plain = "https://a.example/live.m3u8\nhttp://b.example/stream.ts\n\nhttps://c.example/x|User-Agent=Z\n"
        assertTrue(M3uParser.looksLikeM3u(plain))
        val ins = M3uParser.inspect(reader(plain))
        assertEquals(M3uParser.Kind.CHANNELS, ins.kind)
        assertEquals(3, ins.channels)
        assertEquals(3, M3uParser.parse(reader(plain)).channels.size)
    }

    @Test fun rejectsNonPlaylists() {
        assertFalse(M3uParser.looksLikeM3u("<html><body>https://example.com</body></html>"))
        assertEquals(M3uParser.Kind.NOT_PLAYLIST, M3uParser.inspect("<!DOCTYPE html>\n<html>\nhttps://example.com/a\n</html>").kind)
        assertEquals(M3uParser.Kind.NOT_PLAYLIST, M3uParser.inspect("isto é um texto qualquer\nsem links").kind)
        assertEquals(M3uParser.Kind.NOT_PLAYLIST, M3uParser.inspect("abc\u0000def\nhttps://example.com/a").kind)
        assertEquals(M3uParser.Kind.NOT_PLAYLIST, M3uParser.inspect("Uma nota\nhttps://example.com/a\noutra linha").kind)
        assertTrue(M3uParser.looksLikeM3u("\uFEFF#EXTM3U\n"))
        assertFalse(M3uParser.looksLikeM3u("<html>"))
    }

    @Test fun fileNames() {
        assertTrue(M3uParser.isPlaylistFileName("lista.m3u8"))
        assertTrue(M3uParser.isPlaylistFileName("LISTA.M3U"))
        assertTrue(M3uParser.isPlaylistFileName("minha.lista.M3U8"))
        assertTrue(M3uParser.isPlaylistFileName("/sdcard/Download/canais.m3u?x=1"))
        assertFalse(M3uParser.isPlaylistFileName("filme.mp4"))
        assertFalse(M3uParser.isPlaylistFileName(null))
        assertEquals("lista", M3uParser.listNameFromFile("lista.m3u8"))
        assertEquals("minha.lista", M3uParser.listNameFromFile("minha.lista.M3U"))
        assertEquals("Canais", M3uParser.listNameFromFile("/storage/emulated/0/Download/Canais.m3u8"))
        assertEquals("Lista do arquivo", M3uParser.listNameFromFile(".m3u8"))
    }
}
