package app.tela.player

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListIndependenceTest {

    private fun ch(name: String, url: String, group: String, listId: String) =
        Channel(name, url, group, listId = listId)

    private val shared = "https://cdn.example.test/live/1.m3u8"
    private val um = listOf(
        ch("Jogo A", shared, "Esportes", "um"),
        ch("Filme 1", "https://um.example.test/f1.m3u8", "Filmes", "um"),
        ch("Filme 1 again", "https://um.example.test/f1.m3u8", "Filmes", "um"), // intra-list dup
    )
    private val dois = listOf(
        ch("Jogo A", shared, "Esportes", "dois"),
        ch("Filme 2", "https://dois.example.test/f2.m3u8", "Filmes", "dois"),
    )
    private val tres = listOf(
        ch("Jogo A", shared, "Esportes", "tres"),
        ch("Filme 3", "https://tres.example.test/f3.m3u8", "Filmes", "tres"),
    )

    @Test fun overlappingUrlsStayInEveryListSection() {
        val metas = listOf(
            Cats.ListMeta("um", "Um"),
            Cats.ListMeta("dois", "Dois"),
            Cats.ListMeta("tres", "Três"),
        )
        val by = mapOf("um" to um, "dois" to dois, "tres" to tres)
        val sections = Cats.userSections(metas, by)
        assertEquals(listOf(2, 2, 2), sections.map { it.total })
        assertEquals("Um", sections[0].name)
        assertTrue(sections[0].groups.any { it.first == "Esportes" && it.second == 1 })
        assertTrue(sections[1].groups.any { it.first == "Filmes" && it.second == 1 })
        val all = Cats.flattenLists(listOf(um, dois, tres))
        // shared URL appears three times; intra-list dup collapsed
        assertEquals(6, all.size)
        assertEquals(3, all.count { it.url == shared })
        assertEquals(listOf("um", "dois", "tres"), all.filter { it.url == shared }.map { it.listId })
        // Todos / per-list filters keep all three copies
        assertEquals(2, Cats.inCategory(all, Cats.listKey("dois")).size)
        assertEquals(2, Cats.inCategory(all, Cats.listKey("tres")).size)
        assertEquals(2, Cats.inCategory(all, Cats.listKey("um")).size)
    }

    @Test fun identicalListsAreEachFullyPopulated() {
        val copy = um.map { it.copy(listId = "dois", name = it.name) }
        val sections = Cats.userSections(
            listOf(Cats.ListMeta("um", "Um"), Cats.ListMeta("dois", "Dois")),
            mapOf("um" to um, "dois" to copy),
        )
        assertEquals(2, sections[0].total)
        assertEquals(2, sections[1].total)
        val all = Cats.flattenLists(listOf(um, copy))
        assertEquals(4, all.size)
    }

    @Test fun m3uAndXtreamShapedListsWithTheSameStreamStayIndependent() {
        val m3u = listOf(ch("CNN", shared, "Notícias", "m3u_um"))
        val xt = listOf(ch("CNN", shared, "Notícias", "xt_dois"))
        val sections = Cats.userSections(
            listOf(Cats.ListMeta("m3u_um", "Um"), Cats.ListMeta("xt_dois", "Dois")),
            mapOf("m3u_um" to m3u, "xt_dois" to xt),
        )
        assertEquals(1, sections[0].total)
        assertEquals(1, sections[1].total)
        val all = Cats.flattenLists(listOf(m3u, xt))
        assertEquals(2, all.size)
        assertNotEquals(all[0].key, all[1].key)
    }

    @Test fun largeOverlappingListsDoNotDropLaterLists() {
        fun pack(id: String, n: Int) = (1..n).map { i ->
            ch("C$i", "https://pack.example.test/$i.ts", if (i % 2 == 0) "Filmes" else "Séries", id)
        }
        val n = 2500
        val a = pack("um", n)
        val b = pack("dois", n)
        val c = pack("tres", n)
        val sections = Cats.userSections(
            listOf(Cats.ListMeta("um", "Um"), Cats.ListMeta("dois", "Dois"), Cats.ListMeta("tres", "Três")),
            mapOf("um" to a, "dois" to b, "tres" to c),
        )
        assertEquals(listOf(n, n, n), sections.map { it.total })
        val all = Cats.flattenLists(listOf(a, b, c))
        assertEquals(n * 3, all.size)
        assertEquals(n * 3, all.last().number)
    }

    @Test fun listsJsonFrom11WithoutTypeStillLoadsAsM3u() {
        val o = JSONObject("""{"id":"l_old","name":"Um","url":"https://old.example.test/lista.m3u","isLocal":false}""")
        val p = playlistFromJson(o)
        assertEquals("l_old", p.id)
        assertEquals("Um", p.name)
        assertEquals("m3u", p.type)
        assertFalse(p.isXtream)
        assertEquals("", p.lastError)
        assertEquals("", p.xtUser)
    }

    @Test fun channelKeyIsScopedToListAndOldBareUrlStillMatches() {
        val a = ch("A", shared, "Esportes", "um")
        val b = ch("A", shared, "Esportes", "dois")
        val builtin = ch("A", shared, "Públicas", "")
        assertEquals("um\t$shared", a.key)
        assertEquals("dois\t$shared", b.key)
        assertEquals(shared, builtin.key)
        assertNotEquals(a.key, b.key)
        // favorites/recents saved by 1.2.1 as the bare URL still match both copies
        assertTrue(a.url == shared && b.url == shared)
    }

    @Test fun uniqueInListDropsOnlySameListDuplicates() {
        assertEquals(2, Cats.uniqueInList(um).size)
        assertEquals(1, Cats.uniqueInList(um).count { it.url == "https://um.example.test/f1.m3u8" })
    }

    @Test fun emptyOrFailedListGetsAClearMessage() {
        assertEquals("Não foi possível carregar: Falha de conexão", Cats.listLoadMessage("Dois", "Falha de conexão", 0))
        assertEquals("Esta lista não tem canais.", Cats.listLoadMessage("Três", "", 0))
        assertNull(Cats.listLoadMessage("Um", "", 12))
        assertEquals("⚠ Falha de conexão", Cats.listLoadMessage("Um", "Falha de conexão", 4))
        val nav = Cats.nav(emptyList(), listOf(Cats.UserSection("d", "Dois", 0, emptyList(), "Falha de conexão")))
        assertEquals("Dois  ⚠", nav[0].title)
        assertEquals(0, nav[0].count)
    }
}
