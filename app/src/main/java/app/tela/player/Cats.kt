package app.tela.player

/**
 * Home navigation: built-in groups stay top-level; each user-added list is a section
 * named by the user, with that list's own groups nested under it (not merged).
 * Keys are stable; [Playlist.name] is only a label (renames don't break lastGroup).
 */
data class NavItem(
    val key: String,
    val title: String,
    val indent: Boolean = false,
    val count: Int = -1,
    val lockGroup: String = "",
)

object Cats {
    const val PREFIX = "list:"

    fun listKey(id: String) = PREFIX + id
    fun listGroupKey(id: String, group: String) = PREFIX + id + "\t" + group
    fun isUserKey(cat: String) = cat.startsWith(PREFIX)
    fun listIdOf(cat: String): String? = if (!isUserKey(cat)) null else cat.removePrefix(PREFIX).substringBefore('\t')
    fun groupOf(cat: String): String? {
        if (!isUserKey(cat)) return null
        val rest = cat.removePrefix(PREFIX)
        val i = rest.indexOf('\t')
        return if (i < 0) null else rest.substring(i + 1)
    }

    data class UserSection(val id: String, val name: String, val total: Int, val groups: List<Pair<String, Int>>, val error: String = "")

    fun nav(builtinGroups: List<Pair<String, Int>>, userLists: List<UserSection>): List<NavItem> {
        val out = ArrayList<NavItem>(builtinGroups.size + userLists.sumOf { it.groups.size + 1 })
        for ((g, n) in builtinGroups) out.add(NavItem(g, g, false, n, g))
        for (u in userLists) {
            val title = if (u.error.isNotBlank() && u.total == 0) u.name + "  ⚠" else u.name
            out.add(NavItem(listKey(u.id), title, false, u.total))
            for ((g, n) in u.groups) out.add(NavItem(listGroupKey(u.id, g), "${u.name} · $g", true, n, g))
        }
        return out
    }

    /** Channels in [cat], which is a built-in group name or a list:/list+group key. */
    fun inCategory(all: List<Channel>, cat: String): List<Channel> {
        val id = listIdOf(cat) ?: return all.filter { it.group.ifBlank { "Sem categoria" } == cat }
        val g = groupOf(cat)
        return all.filter { it.listId == id && (g == null || it.group.ifBlank { "Sem categoria" } == g) }
    }

    /**
     * Short, clean label for a group (1.3.0): drops the redundant "YouTube · " prefix and tidies the built-in
     * YouTube groups ("YouTube · Esportes Brasil" → "Esportes · Brasil", "YouTube · Filmes (Português)" → "Filmes · Português").
     * Only the label changes; keys/filters still use the real group name.
     */
    fun shortLabel(group: String): String {
        val g = group.trim()
        if (!g.startsWith("YouTube · ")) return g
        val rest = g.removePrefix("YouTube · ").trim()
        Regex("^(.+?) \\((.+)\\)$").find(rest)?.let { return "${it.groupValues[1]} · ${it.groupValues[2]}" }
        Regex("^(Esportes|Filmes|Notícias) (Brasil|Mundo)$").find(rest)?.let { return "${it.groupValues[1]} · ${it.groupValues[2]}" }
        return rest
    }

    fun sourceLabel(listName: String, group: String): String {
        val g = group.ifBlank { "Sem categoria" }
        return if (listName.isBlank()) g else "$listName · $g"
    }

    fun matchesQuery(name: String, group: String, listName: String, number: Int, query: String): Boolean {
        val q = ChannelSearch.fold(query.trim())
        if (q.isEmpty()) return true
        return ChannelSearch.containsFolded(name, q) || ChannelSearch.containsFolded(group, q) ||
            ChannelSearch.containsFolded(listName, q) || number.toString() == q
    }

    /** Drop repeated URLs inside one list, keep order. Never used across lists. */
    fun uniqueInList(channels: List<Channel>): List<Channel> {
        val seen = HashSet<String>()
        return channels.filter { it.url.isNotEmpty() && seen.add(it.url) }
    }

    /** Flatten many lists into one numbered catalog without dropping a URL that appears in more than one list. */
    fun flattenLists(lists: List<List<Channel>>): List<Channel> {
        val out = ArrayList<Channel>()
        for (raw in lists) for (c in uniqueInList(raw)) out.add(c.copy())
        out.forEachIndexed { i, c -> c.number = i + 1 }
        return out
    }

    data class ListMeta(val id: String, val name: String, val error: String = "")

    /** Per-list sections from each list's own channel set (not from a de-duplicated combined catalog). */
    fun userSections(metas: List<ListMeta>, byList: Map<String, List<Channel>>): List<UserSection> =
        metas.map { m ->
            val ch = uniqueInList(byList[m.id].orEmpty())
            val order = LinkedHashSet<String>(); val n = LinkedHashMap<String, Int>()
            ch.forEach { c -> val g = c.group.ifBlank { "Sem categoria" }; order.add(g); n[g] = (n[g] ?: 0) + 1 }
            UserSection(m.id, m.name, ch.size, order.map { it to (n[it] ?: 0) }, m.error)
        }

    fun listLoadMessage(name: String, error: String, count: Int): String? = when {
        count > 0 && error.isBlank() -> null
        count > 0 -> "⚠ $error"
        error.isNotBlank() -> "Não foi possível carregar: $error"
        else -> "Esta lista não tem canais."
    }
}
