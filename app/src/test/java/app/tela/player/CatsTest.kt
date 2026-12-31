package app.tela.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatsTest {
    private fun ch(name: String, group: String, listId: String, n: Int = 0) =
        Channel(name, "https://ex/$listId/$n", group, listId = listId, number = n)

    @Test fun keysRoundTrip() {
        val k = Cats.listGroupKey("abc", "Filmes")
        assertEquals("abc", Cats.listIdOf(k))
        assertEquals("Filmes", Cats.groupOf(k))
        assertEquals("abc", Cats.listIdOf(Cats.listKey("abc")))
        assertEquals(null, Cats.groupOf(Cats.listKey("abc")))
        assertFalse(Cats.isUserKey("Públicas"))
        assertEquals(null, Cats.listIdOf("Públicas"))
    }

    @Test fun navNestsGroupsPerListAndKeepsBuiltinTopLevel() {
        val items = Cats.nav(
            listOf("Públicas" to 4, "YouTube" to 9),
            listOf(
                Cats.UserSection("u1", "Um", 10, listOf("Filmes" to 6, "Esportes" to 4)),
                Cats.UserSection("u2", "Dois", 3, listOf("Filmes" to 3)),
                Cats.UserSection("u3", "Três", 0, emptyList()),
            )
        )
        assertEquals(listOf("Públicas", "YouTube", "Um", "Um · Filmes", "Um · Esportes", "Dois", "Dois · Filmes", "Três"), items.map { it.title })
        assertFalse(items[0].indent); assertTrue(items.first { it.title == "Um · Filmes" }.indent)
        assertEquals(6, items.first { it.title == "Um · Filmes" }.count)
        // two "Filmes" groups stay in their own list — they are not merged
        assertEquals(2, items.count { it.lockGroup == "Filmes" })
        assertEquals("u1", Cats.listIdOf(items.first { it.title == "Um · Filmes" }.key))
        assertEquals("u2", Cats.listIdOf(items.first { it.title == "Dois · Filmes" }.key))
    }

    @Test fun filtersByListAndByNestedGroup() {
        val all = listOf(
            ch("TV Brasil", "Públicas", "publicos", 1),
            ch("A", "Filmes", "u1", 2),
            ch("B", "Esportes", "u1", 3),
            ch("C", "Filmes", "u2", 4),
        )
        assertEquals(listOf("TV Brasil"), Cats.inCategory(all, "Públicas").map { it.name })
        assertEquals(listOf("A", "B"), Cats.inCategory(all, Cats.listKey("u1")).map { it.name })
        assertEquals(listOf("A"), Cats.inCategory(all, Cats.listGroupKey("u1", "Filmes")).map { it.name })
        assertEquals(listOf("C"), Cats.inCategory(all, Cats.listGroupKey("u2", "Filmes")).map { it.name })
    }

    @Test fun searchUsesListNameAndSourceLabel() {
        assertEquals("Um · Filmes", Cats.sourceLabel("Um", "Filmes"))
        assertEquals("Sem categoria", Cats.sourceLabel("", ""))
        assertTrue(Cats.matchesQuery("CNN", "Notícias", "Dois", 12, "doi"))
        assertTrue(Cats.matchesQuery("CNN", "Notícias", "Dois", 12, "notic"))
        assertTrue(Cats.matchesQuery("CNN", "Notícias", "Dois", 12, "12"))
        assertFalse(Cats.matchesQuery("CNN", "Notícias", "Dois", 12, "Um"))
    }

    @Test fun shortLabelsDropYouTubePrefix() {
        assertEquals("Esportes · Brasil", Cats.shortLabel("YouTube · Esportes Brasil"))
        assertEquals("Esportes · Mundo", Cats.shortLabel("YouTube · Esportes Mundo"))
        assertEquals("Filmes · Português", Cats.shortLabel("YouTube · Filmes (Português)"))
        assertEquals("Filmes Clássicos", Cats.shortLabel("YouTube · Filmes Clássicos"))
        assertEquals("Federações", Cats.shortLabel("YouTube · Federações"))
        assertEquals("YouTube", Cats.shortLabel("YouTube"))
        assertEquals("Filmes (HD)", Cats.shortLabel("Filmes (HD)"))   // user groups untouched
    }

    @Test fun monogramInitials() {
        assertEquals("TB", LetterDrawable.initials("TV Brasil"))
        assertEquals("NE", LetterDrawable.initials("NetMovies"))
        assertEquals("?", LetterDrawable.initials("★"))
    }
}
