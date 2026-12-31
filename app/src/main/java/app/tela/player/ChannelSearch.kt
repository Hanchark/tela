package app.tela.player

import java.text.Normalizer
import java.util.Locale

/**
 * 1.4.2: fast, cancellable channel search for very large lists (300,000+ channels).
 * Same matching rules as [Cats.matchesQuery]: accent- and case-insensitive "contains" on the
 * channel name, group or list name, or exact channel number. Pure Kotlin (no Android), so it is unit tested.
 */
object ChannelSearch {
    const val LIMIT = 500

    class Result(val items: List<Channel>, val total: Int, val cancelled: Boolean) {
        val hasMore: Boolean get() = total > items.size
    }

    private fun isAscii(s: String): Boolean {
        for (i in s.indices) if (s[i].code >= 128) return false
        return true
    }

    /** Lowercase + strip accents. ASCII text (most channel names) skips Normalizer entirely. */
    fun fold(s: String): String {
        if (isAscii(s)) {
            for (i in s.indices) if (s[i] in 'A'..'Z') return s.lowercase(Locale.ROOT)
            return s
        }
        val n = Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        val sb = StringBuilder(n.length)
        for (i in n.indices) {
            val c = n[i]
            val t = Character.getType(c)
            if (t == Character.NON_SPACING_MARK.toInt() || t == Character.COMBINING_SPACING_MARK.toInt() || t == Character.ENCLOSING_MARK.toInt()) continue
            sb.append(c)
        }
        return sb.toString()
    }

    /** Accent- and case-insensitive contains, without allocating for ASCII text. [q] must already be folded. */
    fun containsFolded(text: String, q: String): Boolean {
        if (q.isEmpty()) return true
        if (isAscii(text)) {
            if (!isAscii(q)) return false
            val last = text.length - q.length
            var i = 0
            while (i <= last) {
                var j = 0
                while (j < q.length && lower(text[i + j]) == lower(q[j])) j++
                if (j == q.length) return true
                i++
            }
            return false
        }
        return fold(text).contains(q)
    }

    private fun lower(c: Char): Char = if (c in 'A'..'Z') c + 32 else c

    /**
     * Searches [channels] for [query]. [listNames] maps listId to the list name (resolved once per search).
     * Keeps at most [limit] results but counts every match in [Result.total].
     * [isCancelled] is checked every 1,024 channels; a cancelled search returns cancelled = true.
     */
    fun search(
        channels: List<Channel>,
        query: String,
        listNames: Map<String, String>,
        limit: Int = LIMIT,
        isCancelled: () -> Boolean = { false },
    ): Result {
        val q = fold(query.trim())
        if (q.isEmpty()) return Result(channels, channels.size, false)
        val foldedListNames = HashMap<String, String>(listNames.size * 2)
        for ((id, n) in listNames) foldedListNames[id] = if (isAscii(n)) n else fold(n)
        val out = ArrayList<Channel>(minOf(limit, 64))
        var total = 0
        var i = 0
        val n = channels.size
        while (i < n) {
            if (i and 1023 == 0 && isCancelled()) return Result(emptyList(), 0, true)
            val c = channels[i]
            val listName = foldedListNames[c.listId] ?: listNames[c.listId] ?: ""
            if (containsFolded(c.name, q) || containsFolded(c.group, q) || containsFolded(listName, q) || c.number.toString() == q) {
                total++
                if (out.size < limit) out.add(c)
            }
            i++
        }
        return Result(out, total, false)
    }
}

/**
 * 1.4.3: immutable view of the visible catalog, built once on a background thread.
 * Holds the numbered catalog plus per-list slices (references, not copies) so category
 * screens never scan all channels.
 */
class CatalogSnapshot(
    val all: List<Channel>,
    val builtinGroups: List<Pair<String, Int>>,
    val userSections: List<Cats.UserSection>,
    val listNames: Map<String, String>,
    val builtinChannels: List<Channel>,
    val byList: Map<String, List<Channel>>,
    val hasYouTube: Boolean,
    /** 1.4.4: visible channels without YouTube entries (same objects as [all]; [all] itself when there are none). */
    val playableAll: List<Channel> = all,
)

object Catalogs {
    fun empty() = CatalogSnapshot(emptyList(), emptyList(), emptyList(), emptyMap(), emptyList(), emptyMap(), false)

    fun build(playlists: List<Playlist>, channelsByList: Map<String, List<Channel>>, isVisible: (Playlist) -> Boolean): CatalogSnapshot {
        val visible = playlists.filter { isVisible(it) }
        val all = Cats.flattenLists(visible.map { channelsByList[it.id].orEmpty() })
        val builtinIds = visible.filter { it.builtIn }.map { it.id }.toHashSet()
        val builtinChannels = ArrayList<Channel>()
        val byList = HashMap<String, MutableList<Channel>>()
        val order = LinkedHashSet<String>()
        val n = LinkedHashMap<String, Int>()
        var hasYt = false
        val playable = ArrayList<Channel>()
        for (c in all) {
            if (!c.isYouTube) playable.add(c)
            byList.getOrPut(c.listId) { ArrayList() }.add(c)
            if (c.isYouTube) hasYt = true
            if (c.listId in builtinIds) {
                builtinChannels.add(c)
                val g = c.group.ifBlank { "Sem categoria" }
                order.add(g); n[g] = (n[g] ?: 0) + 1
            }
        }
        val sections = Cats.userSections(
            playlists.filter { !it.builtIn }.map { Cats.ListMeta(it.id, it.name, it.lastError) },
            channelsByList,
        )
        return CatalogSnapshot(
            all = all,
            builtinGroups = order.map { it to (n[it] ?: 0) },
            userSections = sections,
            listNames = playlists.associate { it.id to it.name },
            builtinChannels = builtinChannels,
            byList = byList,
            hasYouTube = hasYt,
            playableAll = if (hasYt) playable else all,
        )
    }

    /** O(1) lookup by catalog number, confirmed by key/url; null if the number points elsewhere. */
    fun byNumberAndKey(all: List<Channel>, n: Int, key: String): Channel? {
        if (n <= 0) return null
        val c = byNumber(all, n) ?: return null
        return if (c.key == key || c.url == key) c else null
    }

    /** Catalog numbers are 1..N in list order: O(1), no extra memory. */
    fun byNumber(all: List<Channel>, n: Int): Channel? {
        all.getOrNull(n - 1)?.takeIf { it.number == n }?.let { return it }
        return all.firstOrNull { it.number == n }
    }

    fun inCategory(s: CatalogSnapshot, cat: String, catAll: String): List<Channel> {
        val id = Cats.listIdOf(cat)
        if (id == null) {
            if (cat == catAll || cat.isEmpty()) return s.all
            return s.builtinChannels.filter { it.group.ifBlank { "Sem categoria" } == cat }
        }
        val list = s.byList[id].orEmpty()
        val g = Cats.groupOf(cat) ?: return list
        return list.filter { it.group.ifBlank { "Sem categoria" } == g }
    }
}
