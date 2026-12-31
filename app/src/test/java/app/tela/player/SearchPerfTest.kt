package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer
import java.util.Locale

class SearchPerfTest {
    private fun linearCategory(all: List<Channel>, cat: String): List<Channel> {
        val id = Cats.listIdOf(cat) ?: return all.filter { it.group.ifBlank { "Sem categoria" } == cat }
        val g = Cats.groupOf(cat)
        return all.filter { it.listId == id && (g == null || it.group.ifBlank { "Sem categoria" } == g) }
    }

    private fun oldFold(s: String) = Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

    private fun big(n: Int): List<Channel> {
        val groups = listOf("Notícias", "Filmes", "Esportes", "Infantil", "Documentários", "Séries")
        return (1..n).map { i ->
            Channel(
                name = if (i % 7 == 0) "São Paulo TV " + i else if (i % 11 == 0) "AÇÃO " + i else "Channel " + i + " HD",
                url = "http://example.com/" + i,
                group = groups[i % groups.size],
                listId = if (i % 2 == 0) "L1" else "L2",
                number = i,
            )
        }
    }

    private val names = mapOf("L1" to "Lista Brasil", "L2" to "Canais Açores")

    @Test fun foldMatchesOldFold() {
        val samples = listOf("", "abc", "ABC", "São Paulo", "AÇÃO", "Coração", "Ñandú", "Über", "a b", "Canal 12", "İstanbul", "日本語")
        for (s in samples) assertEquals(s, oldFold(s), ChannelSearch.fold(s))
    }

    @Test fun searchMatchesOldSemanticsOnBigList() {
        val all = big(300_000)
        val queries = listOf("sao", "SÃO", "acao", "channel 1234", "filmes", "brasil", "açores", "ACORES", "150000", "zzz")
        for (q in queries) {
            val expected = all.filter { Cats.matchesQuery(it.name, it.group, names[it.listId] ?: "", it.number, q) }
            val res = ChannelSearch.search(all, q, names, limit = Int.MAX_VALUE)
            assertEquals(q, expected.size, res.total)
            assertEquals(q, expected.map { it.url }, res.items.map { it.url })
        }
    }

    @Test fun bigSearchIsFastCappedAndCancellable() {
        val all = big(300_000)
        ChannelSearch.search(all, "channel", names) // warm up
        val t0 = System.nanoTime()
        val res = ChannelSearch.search(all, "channel", names)
        val ms = (System.nanoTime() - t0) / 1_000_000
        println("300k search 'channel': " + ms + " ms, total=" + res.total + ", shown=" + res.items.size)
        assertEquals(ChannelSearch.LIMIT, res.items.size)
        assertTrue(res.hasMore)
        assertTrue("search took " + ms + " ms", ms < 3000)

        val t1 = System.nanoTime()
        val accent = ChannelSearch.search(all, "são paulo", names)
        val ms1 = (System.nanoTime() - t1) / 1_000_000
        println("300k search 'são paulo': " + ms1 + " ms, total=" + accent.total)
        assertEquals(300_000 / 7, accent.total)

        var checks = 0
        val cancelled = ChannelSearch.search(all, "channel", names) { ++checks > 2 }
        assertTrue(cancelled.cancelled)
        assertTrue(cancelled.items.isEmpty())
    }

    @Test fun numberGroupAndListName() {
        val all = big(1000)
        assertTrue(ChannelSearch.search(all, "42", names).items.any { it.number == 42 })
        assertTrue(ChannelSearch.search(all, "esportes", names).total > 0)
        assertEquals(500, ChannelSearch.search(all, "açores", names).total)
        assertEquals(500, ChannelSearch.search(all, "BRASIL", names).total)
        val none = ChannelSearch.search(all, "nao existe", names)
        assertEquals(0, none.total)
        assertFalse(none.hasMore)
    }

    @Test fun byNumberIsDirectAndFallsBack() {
        val all = Cats.flattenLists(listOf(big(300_000)))
        val t0 = System.nanoTime()
        for (n in 1..300_000 step 7) assertEquals(n, Catalogs.byNumber(all, n)!!.number)
        println("byNumber 300k catalog, ~43k lookups: " + (System.nanoTime() - t0) / 1_000_000 + " ms")
        assertEquals(null, Catalogs.byNumber(all, 0))
        assertEquals(null, Catalogs.byNumber(all, 300_001))
        val odd = listOf(Channel("a", "u1", number = 9), Channel("b", "u2", number = 4))
        assertEquals("b", Catalogs.byNumber(odd, 4)!!.name)
    }

    @Test fun snapshotMatchesPreviousCatalogViews() {
        val builtin = listOf(
            Channel("Globo", "http://b/1", group = "Abertos", listId = "publicos"),
            Channel("Cultura", "http://b/2", group = "Educativas", listId = "publicos"),
            Channel("Globo 2", "http://b/3", group = "Abertos", listId = "publicos"),
        )
        val user = big(300_000)
        val pls = listOf(
            Playlist("publicos", "Canais abertos", "", builtIn = true),
            Playlist("L1", "Lista Brasil", "", isLocal = true),
        )
        val by = mapOf("publicos" to builtin, "L1" to user.filter { it.listId == "L1" }, "L2" to user.filter { it.listId == "L2" })
        val pls2 = pls + Playlist("L2", "Canais Açores", "")
        val t0 = System.nanoTime()
        val snap = Catalogs.build(pls2, by) { true }
        println("snapshot build 300k: " + (System.nanoTime() - t0) / 1_000_000 + " ms, all=" + snap.all.size)
        assertEquals(300_003, snap.all.size)
        assertEquals(listOf("Abertos" to 2, "Educativas" to 1), snap.builtinGroups)
        assertEquals(listOf("L1", "L2"), snap.userSections.map { it.id })
        assertEquals(150_000, snap.userSections[0].total)
        assertEquals("Canais Açores", snap.listNames["L2"])
        assertEquals(3, snap.builtinChannels.size)
        assertFalse(snap.hasYouTube)

        val l1 = Catalogs.inCategory(snap, Cats.listKey("L1"), "Todos os canais")
        assertEquals(150_000, l1.size)
        assertTrue(l1.all { it.listId == "L1" })
        assertEquals(snap.all.filter { it.listId == "L1" }.map { it.number }, l1.map { it.number })
        val g = Catalogs.inCategory(snap, Cats.listGroupKey("L2", "Filmes"), "Todos os canais")
        assertEquals(snap.all.filter { it.listId == "L2" && it.group == "Filmes" }.map { it.url }, g.map { it.url })
        val abertos = Catalogs.inCategory(snap, "Abertos", "Todos os canais")
        assertEquals(listOf("Globo", "Globo 2"), abertos.map { it.name })
        assertEquals(snap.all, Catalogs.inCategory(snap, "Todos os canais", "Todos os canais"))

        val hidden = Catalogs.build(pls2, by) { it.id != "publicos" }
        assertEquals(300_000, hidden.all.size)
        assertTrue(hidden.builtinGroups.isEmpty())
    }

    @Test fun playableAllSkipsYouTubeAndSharesObjects() {
        val user = big(300_000)
        val yt = listOf(
            Channel("YT 1", "https://www.youtube.com/@a/live", listId = "youtube"),
            Channel("YT 2", "https://www.youtube.com/@b/live", listId = "youtube"),
        )
        val pls = listOf(Playlist("youtube", "YouTube", "", builtIn = true), Playlist("L1", "Lista Brasil", ""), Playlist("L2", "Açores", ""))
        val by = mapOf("youtube" to yt, "L1" to user.filter { it.listId == "L1" }, "L2" to user.filter { it.listId == "L2" })
        val snap = Catalogs.build(pls, by) { true }
        if (yt[0].isYouTube) {
            assertTrue(snap.hasYouTube)
            assertEquals(snap.all.size - 2, snap.playableAll.size)
            assertTrue(snap.playableAll.none { it.isYouTube })
            val allSet = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Channel, Boolean>())
            allSet.addAll(snap.all)
            assertTrue(snap.playableAll.all { allSet.contains(it) })
        }
        val noYt = Catalogs.build(pls.drop(1), by) { true }
        assertFalse(noYt.hasYouTube)
        assertTrue(noYt.playableAll === noYt.all)
    }

    @Test fun byNumberAndKeyLookup() {
        val all = Cats.flattenLists(listOf(big(300_000)))
        val c = all[123_456]
        assertTrue(Catalogs.byNumberAndKey(all, c.number, c.key) === c)
        assertEquals(null, Catalogs.byNumberAndKey(all, c.number, "other-key"))
        assertEquals(null, Catalogs.byNumberAndKey(all, 0, c.key))
        assertEquals(null, Catalogs.byNumberAndKey(all, 999_999, c.key))
        val t0 = System.nanoTime()
        for (i in 0 until 300_000 step 3) { val x = all[i]; Catalogs.byNumberAndKey(all, x.number, x.key) }
        println("byNumberAndKey 300k catalog, 100k lookups: " + (System.nanoTime() - t0) / 1_000_000 + " ms")
    }
}
