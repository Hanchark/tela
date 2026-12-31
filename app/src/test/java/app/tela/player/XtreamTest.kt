package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XtreamTest {
    @Test fun normalizesServer() {
        assertEquals("http://srv.example:8080", Xtream.normalizeServer(" srv.example:8080/ "))
        assertEquals("https://a.b", Xtream.normalizeServer("https://a.b/player_api.php?username=x&password=y"))
        assertEquals("http://a.b:80", Xtream.normalizeServer("http://a.b:80/get.php?username=u&password=p&type=m3u"))
    }

    @Test fun buildsUrlsWithEncodedCredentials() {
        assertEquals("http://s:1/player_api.php?username=jo%40o&password=p%26ss&action=get_live_streams",
            Xtream.apiUrl("s:1", "jo@o", "p&ss", "get_live_streams"))
        assertEquals("http://s:1/xmltv.php?username=u&password=p", Xtream.epgUrl("http://s:1/", "u", "p"))
    }

    @Test fun parsesAuth() {
        val ok = Xtream.parseAuth("""{"user_info":{"username":"u","auth":1,"status":"Active","exp_date":"1798761600","allowed_output_formats":["m3u8","ts","rtmp"]},"server_info":{"url":"s"}}""")
        assertTrue(ok.ok); assertTrue(ok.message.startsWith("Assinatura ativa até")); assertEquals("m3u8", Xtream.chooseFormat(ok.formats))
        val nullExp = Xtream.parseAuth("""{"user_info":{"auth":"1","status":"Active","exp_date":null,"allowed_output_formats":["ts"]}}""")
        assertTrue(nullExp.ok); assertEquals("Assinatura ativa", nullExp.message); assertEquals("ts", Xtream.chooseFormat(nullExp.formats))
        val bad = Xtream.parseAuth("""{"user_info":{"auth":0}}""")
        assertFalse(bad.ok); assertEquals("Usuário ou senha incorretos.", bad.message)
        val expired = Xtream.parseAuth("""{"user_info":{"auth":1,"status":"Expired","exp_date":"1600000000"}}""")
        assertFalse(expired.ok); assertTrue(expired.message.startsWith("Assinatura vencida em"))
        assertFalse(Xtream.parseAuth("<html>nginx</html>").ok)
        assertFalse(Xtream.parseAuth("[]").ok)
    }

    @Test fun parsesCategoriesAndLiveStreams() {
        val cats = Xtream.parseCategories("""[{"category_id":"1","category_name":"Notícias ","parent_id":0},{"category_id":2,"category_name":"Esportes"}]""")
        assertEquals(mapOf("1" to "Notícias", "2" to "Esportes"), cats)
        val json = """[
          {"num":1,"name":"Canal A","stream_type":"live","stream_id":101,"stream_icon":"http://l/a.png","epg_channel_id":"a.br","category_id":"1"},
          {"num":"2","name":"Canal B","stream_type":"live","stream_id":"102","stream_icon":null,"epg_channel_id":null,"category_id":2},
          {"num":3,"name":"Filme","stream_type":"movie","stream_id":900,"category_id":"1"},
          {"num":4,"name":"Sem id","stream_type":"live","category_id":"1"},
          {"num":5,"name":"","stream_type":"live","stream_id":105,"category_id":"99"}
        ]"""
        val ch = Xtream.parseLive(json, "srv:8080", "us er", "p/w", cats, "m3u8", "L9")
        assertEquals(3, ch.size)
        assertEquals("http://srv:8080/live/us+er/p%2Fw/101.m3u8", ch[0].url)
        assertEquals("Notícias", ch[0].group); assertEquals("a.br", ch[0].tvgId); assertEquals("http://l/a.png", ch[0].logo)
        assertEquals("Esportes", ch[1].group); assertEquals("", ch[1].logo); assertEquals("", ch[1].tvgId); assertEquals(2, ch[1].number)
        assertEquals("Canal 105", ch[2].name); assertEquals("", ch[2].group); assertEquals("L9", ch[2].listId)
        assertTrue(Xtream.parseLive("{\"error\":1}", "s", "u", "p", cats, "ts").isEmpty())
    }

    @Test fun roundTripsThroughM3u() {
        val cats = mapOf("1" to "News \"HD\"")
        val ch = Xtream.parseLive("""[{"num":1,"name":"X, Y","stream_type":"live","stream_id":7,"epg_channel_id":"x.id","category_id":"1"}]""", "h", "u", "p", cats, "ts")
        val back = M3uParser.parse(Xtream.toM3u(ch)).channels
        assertEquals(1, back.size)
        assertEquals("X, Y", back[0].name); assertEquals("x.id", back[0].tvgId); assertEquals("http://h/live/u/p/7.ts", back[0].url)
        assertEquals("News 'HD'", back[0].group)
    }
}
