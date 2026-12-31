package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kxml2.io.KXmlParser
import java.io.File
import java.io.StringReader

class ParserTest {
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
        not a url
    """.trimIndent()

    @Test fun parsesAttributesAndTitleWithCommas() {
        val r = M3uParser.parse(sample, "L1")
        assertEquals(4, r.channels.size)
        val c = r.channels[0]
        assertEquals("Canal Um, HD", c.name)
        assertEquals("Notícias, Brasil", c.group)
        assertEquals("Canal.Um", c.tvgId)
        assertEquals("Canal Um HD", c.tvgName)
        assertEquals("https://logo/1.png", c.logo)
        assertEquals("L1", c.listId)
        assertEquals(listOf("https://epg.example.com/guide.xml.gz", "https://epg2.example.com/g.xml"), r.epgUrls)
    }

    @Test fun parsesVlcOptsKodiHeadersAndExtgrp() {
        val r = M3uParser.parse(sample)
        assertEquals("MeuPlayer/2.0", r.channels[1].userAgent)
        assertEquals("https://site.example/", r.channels[1].referrer)
        val k = r.channels[2]
        assertEquals("https://example.com/k.m3u8", k.url)
        assertEquals("Foo Bar", k.userAgent)
        assertEquals("https://r.example/", k.referrer)
        assertEquals("Esportes", k.group)
        assertEquals("http://example.com/bare/stream", r.channels[3].url)
    }

    @Test fun listDefaultsApplyWhenChannelHasNone() {
        val r = M3uParser.parse(sample, "L", defaultUa = "UA-Lista", defaultRef = "https://lista/")
        assertEquals("UA-Lista", r.channels[0].userAgent)
        assertEquals("MeuPlayer/2.0", r.channels[1].userAgent)
        assertEquals("https://lista/", r.channels[0].referrer)
    }

    @Test fun detectsM3u() {
        assertTrue(M3uParser.looksLikeM3u("\uFEFF#EXTM3U\n"))
        assertTrue(!M3uParser.looksLikeM3u("<html>"))
    }

    @Test fun starterListIsValid() {
        val f = listOf("src/main/assets/starter.m3u", "app/src/main/assets/starter.m3u").map(::File).first { it.exists() }
        val r = M3uParser.parse(f.readText())
        assertTrue(r.channels.size >= 36)
        val groups = r.channels.map { it.group }.toSet()
        assertTrue(groups.containsAll(listOf("Públicas", "Legislativas", "Educativas", "Religiosas", "Notícias", "Internacionais", "Rádios")))
        r.channels.forEach { assertTrue(it.url, it.url.startsWith("https://")) }
        val allowed = listOf(".ebc.com.br", ".camara.leg.br", ".senado.leg.br", ".stream.uol.com.br", ".samcast.com.br", ".al.se.leg.br",
            ".al.mt.gov.br", ".cdnsimba.com.br", ".logicahost.com.br", ".rtp.pt", "dwamdstream102.akamaized.net", "playerservices.streamtheworld.com",
            "streaming.procergs.com.br", "isaocorp.cloudecast.com", "streamtv.novotempo.com")
        r.channels.forEach { c -> val h = java.net.URI(c.url).host.lowercase(); assertTrue("host not official: ${c.url}", allowed.any { h.endsWith(it) || h == it }) }
    }

    private val xml = """<?xml version="1.0" encoding="UTF-8"?>
        <tv>
          <channel id="canal.um"><display-name>Canal Um HD</display-name></channel>
          <channel id="outro.id"><display-name lang="pt">Sem ID</display-name></channel>
          <programme start="20261115120000 -0300" stop="20261115130000 -0300" channel="canal.um"><title lang="pt">Jornal do Meio-Dia</title><desc>Notícias</desc></programme>
          <programme start="20261115130000 -0300" stop="20261115143000 -0300" channel="canal.um"><title>Filme da Tarde</title></programme>
          <programme start="20261115120000 +0000" stop="20261115123000 +0000" channel="outro.id"><title>Programa X</title></programme>
          <programme start="20250101000000 +0000" stop="20250101010000 +0000" channel="canal.um"><title>Velho</title></programme>
          <programme start="20261115120000 -0300" stop="20261115130000 -0300" channel="nao.quero"><title>Fora</title></programme>
        </tv>"""

    private fun parseXml(wanted: MutableSet<String>?): XmltvParser.Result {
        val p = KXmlParser(); p.setInput(StringReader(xml))
        val now = XmltvParser.parseTime("20261115123000 -0300")
        return XmltvParser.parse(p, now - 6 * 3600_000L, now + 36 * 3600_000L, wanted)
    }

    @Test fun xmltvTimeWithOffset() {
        assertEquals(XmltvParser.parseTime("20261115150000 +0000"), XmltvParser.parseTime("20261115120000 -0300"))
        assertEquals(0L, XmltvParser.parseTime(""))
    }

    @Test fun xmltvNowNextAndWindow() {
        val ch = M3uParser.parse(sample).channels
        val wanted = HashSet<String>()
        ch.forEach { c -> listOf(c.tvgId, c.tvgName, c.name).forEach { v -> XmltvParser.norm(v).takeIf { it.isNotEmpty() }?.let(wanted::add) } }
        val res = parseXml(wanted)
        val idx = EpgIndex(res)
        assertNull(res.programmes["nao.quero"])           // filtered: no channel uses it
        assertEquals(2, res.programmes["canal.um"]!!.size) // old programme dropped by window
        val now = XmltvParser.parseTime("20261115123000 -0300")
        val (cur, next) = idx.nowNext(ch[0], now)
        assertEquals("Jornal do Meio-Dia", cur!!.title)
        assertEquals("Notícias", cur.desc)
        assertEquals("Filme da Tarde", next!!.title)
        // "Sem ID" channel has no tvg-id and matches via <display-name>
        val semId = ch[1]
        val p = idx.programmesFor(semId)
        assertNotNull(p); assertEquals("Programa X", p!![0].title)
    }
}
