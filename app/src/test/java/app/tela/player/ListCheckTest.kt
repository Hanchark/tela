package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListCheckTest {
    private val m3u = "#EXTM3U\n#EXTINF:-1,Canal Um\nhttps://a.example/1.m3u8\n#EXTINF:-1,Canal Dois\nhttps://a.example/2.m3u8\n"
    private val emptyM3u = "#EXTM3U\n# comment only\n"

    @Test fun m3uFetchErrors() {
        val s = ListCheck.classifyM3u("O servidor demorou demais para responder.", null)
        assertEquals(ListCheck.Kind.ERROR, s.kind); assertTrue(s.failed)
        assertEquals("Erro: O servidor demorou demais para responder.", s.label)
        val http = ListCheck.classifyM3u("Endereço não encontrado (erro 404). Confira se o link da lista está certo.", null)
        assertTrue(http.failed); assertTrue(http.label.startsWith("Erro:"))
    }

    @Test fun m3uEmptyOrUnparseable() {
        assertEquals(ListCheck.Kind.EMPTY, ListCheck.classifyM3u(null, null).kind)
        assertEquals("Sem canais", ListCheck.classifyM3u(null, "").label)
        assertEquals("Sem canais", ListCheck.classifyM3u(null, "   ").label)
        val html = ListCheck.classifyM3u(null, "<html>not a list</html>")
        assertEquals(ListCheck.Kind.ERROR, html.kind); assertTrue(html.failed)
        assertTrue(html.label, html.label.contains("não devolveu uma lista M3U"))
        val empty = ListCheck.classifyM3u(null, emptyM3u)
        assertEquals(ListCheck.Kind.EMPTY, empty.kind); assertEquals("Sem canais", empty.label); assertTrue(empty.failed)
    }

    @Test fun m3uOkAndSample() {
        val ok = ListCheck.classifyM3u(null, m3u)
        assertEquals(ListCheck.Kind.OK, ok.kind); assertFalse(ok.failed)
        assertEquals("OK · 2 canais", ok.label)
        val all = ListCheck.classifyM3u(null, m3u, reachable = 3, sampled = 3)
        assertEquals(ListCheck.Kind.OK, all.kind); assertEquals("OK · 2 canais", all.label)
        val some = ListCheck.classifyM3u(null, m3u, reachable = 2, sampled = 3)
        assertEquals(ListCheck.Kind.PARTIAL, some.kind); assertFalse(some.failed)
        assertEquals("2 de 3 canais respondendo", some.label)
        val none = ListCheck.classifyM3u(null, m3u, reachable = 0, sampled = 3)
        assertEquals(ListCheck.Kind.ERROR, none.kind); assertTrue(none.failed)
        assertEquals("0 de 3 canais respondendo", none.label)
    }

    @Test fun xtreamAuth() {
        val ok = ListCheck.classifyXtream(true, "Assinatura ativa até 31/12/2026")
        assertEquals(ListCheck.Kind.OK, ok.kind); assertFalse(ok.failed)
        assertEquals("OK · Assinatura ativa até 31/12/2026", ok.label)
        val bad = ListCheck.classifyXtream(false, "Usuário ou senha incorretos.")
        assertTrue(bad.failed); assertEquals("Erro: Usuário ou senha incorretos.", bad.label)
        val expired = Xtream.parseAuth("""{"user_info":{"auth":1,"status":"Expired","exp_date":"1600000000","allowed_output_formats":["ts"]}}""")
        val st = ListCheck.classifyXtream(expired.ok, expired.message)
        assertTrue(st.failed); assertTrue(st.label, st.label.startsWith("Erro:") && st.label.contains("vencida"))
    }

    @Test fun neverDeletesBuiltIn() {
        val builtin = Playlist("publicos", "Oficial", "", builtIn = true)
        val yt = Playlist("youtube", "YouTube", "", builtIn = true)
        val mine = Playlist("u1", "Minha", "https://x", builtIn = false)
        val dead = Playlist("u2", "Quebrada", "https://y", builtIn = false)
        val all = listOf(builtin, yt, mine, dead)
        assertTrue(ListCheck.deletable(all, setOf("publicos", "youtube", "u2")).map { it.id } == listOf("u2"))
        assertTrue(ListCheck.deletable(all, setOf("publicos")).isEmpty())
        val results = mapOf("publicos" to ListCheck.Status(ListCheck.Kind.OK, "oficial"),
            "u2" to ListCheck.classifyM3u("timeout", null),
            "u1" to ListCheck.classifyM3u(null, m3u, 2, 3))
        assertEquals(setOf("u2"), ListCheck.failedIds(results))
        assertTrue(ListCheck.deletable(all, ListCheck.failedIds(results)).all { !it.builtIn })
    }
}
