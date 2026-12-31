package app.tela.player

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.Collator
import java.text.Normalizer
import java.util.Locale
import java.util.Random
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

data class WorldCountry(
    val code: String,          // uppercase 2-letter catalog code (e.g. "BR", "TR", "UK")
    val namePt: String,        // localized Portuguese name ("Brasil", "Turquia", "Reino Unido")
    val nameEn: String,        // English name from catalog ("Brazil", "Turkey", "United Kingdom")
    val flag: String,          // emoji flag ("🇧🇷", "🇹🇷", "🇬🇧")
    val channelCount: Int,     // approximate count from metadata (-1 if unknown)
)

/**
 * World open-TV catalog by country (Famelack / TV Garden public dataset, with iptv-org logo enrichment & fallback).
 * Zero manual IPTV list setup, 12h disk cache, automatic NSFW & geo-block filtering.
 */
object World {
    const val LIST_PREFIX = "world:"
    private const val CACHE_TTL_MS = 12L * 60 * 60 * 1000
    private const val FAMELACK_BASE = "https://raw.githubusercontent.com/OwnerPlugins/famelack-data/main/tv/raw"
    private const val IPTV_ORG_COUNTRIES = "https://iptv-org.github.io/api/countries.json"
    private const val IPTV_ORG_M3U_BASE = "https://iptv-org.github.io/iptv/countries"

    /** Popular countries shown in the "Destaques" strip. */
    val POPULAR_CODES = listOf("BR", "PT", "US", "TR", "AR", "ES", "IT", "FR", "DE", "UK", "JP", "MX", "KR")

    private lateinit var cacheDir: File
    private val io = Executors.newFixedThreadPool(3)
    private val main by lazy { Handler(Looper.getMainLooper()) }
    private val rng = Random()

    @Volatile var countries: List<WorldCountry> = emptyList()
        private set
    private val memChannels = ConcurrentHashMap<String, List<Channel>>()

    fun init(c: Context) {
        cacheDir = File(c.applicationContext.cacheDir, "world").apply { mkdirs() }
    }

    fun listIdFor(code: String) = LIST_PREFIX + code.lowercase(Locale.ROOT)
    fun codeFromListId(listId: String) = listId.removePrefix(LIST_PREFIX).uppercase(Locale.ROOT)

    fun cachedChannels(code: String): List<Channel> = memChannels[code.uppercase(Locale.ROOT)].orEmpty()

    fun findChannelByKey(key: String): Channel? {
        for (list in memChannels.values) {
            list.firstOrNull { it.key == key || it.url == key }?.let { return it }
        }
        return null
    }

    // ---------------- public async API ----------------

    fun loadCountries(force: Boolean = false, done: (List<WorldCountry>, String?) -> Unit) {
        if (!force && countries.isNotEmpty()) {
            main.post { done(countries, null) }
            return
        }
        io.execute {
            val res = fetchCountriesSync(force)
            if (res.first.isNotEmpty()) countries = res.first
            main.post { done(res.first, res.second) }
        }
    }

    fun loadCountryChannels(country: WorldCountry, force: Boolean = false, done: (List<Channel>, String?) -> Unit) {
        val cc = country.code.uppercase(Locale.ROOT)
        if (!force) {
            memChannels[cc]?.takeIf { it.isNotEmpty() }?.let {
                main.post { done(it, null) }
                return
            }
        }
        io.execute {
            val res = fetchCountryChannelsSync(country, force)
            if (res.first.isNotEmpty()) memChannels[cc] = res.first
            main.post { done(res.first, res.second) }
        }
    }

    /**
     * Picks a random playable channel — either inside [country] or across the whole world.
     * Prefers direct HLS streams so playback starts immediately inside ExoPlayer, falling back to YouTube if needed.
     */
    fun pickRandomChannel(country: WorldCountry? = null, done: (Channel?, WorldCountry?, String?) -> Unit) {
        io.execute {
            if (country != null) {
                val (chs, err) = fetchCountryChannelsSync(country, force = false)
                if (chs.isNotEmpty()) memChannels[country.code.uppercase(Locale.ROOT)] = chs
                val picked = pickFromList(chs)
                main.post { done(picked, country, if (picked == null) (err ?: "Nenhum canal disponível em ${country.namePt}.") else null) }
                return@execute
            }
            val list = countries.ifEmpty { fetchCountriesSync(false).first.also { if (it.isNotEmpty()) countries = it } }
            if (list.isEmpty()) {
                main.post { done(null, null, "Não consegui carregar a lista de países. Verifique sua internet.") }
                return@execute
            }
            val pool = list.filter { it.channelCount >= 10 }.ifEmpty { list }.toMutableList()
            var lastErr: String? = null
            repeat(minOf(4, pool.size)) {
                val pickedCountry = pool.removeAt(rng.nextInt(pool.size))
                val (chs, err) = fetchCountryChannelsSync(pickedCountry, force = false)
                if (chs.isNotEmpty()) {
                    memChannels[pickedCountry.code.uppercase(Locale.ROOT)] = chs
                    val picked = pickFromList(chs)
                    if (picked != null) {
                        main.post { done(picked, pickedCountry, null) }
                        return@execute
                    }
                }
                lastErr = err
            }
            main.post { done(null, null, lastErr ?: "Não encontrei um canal aleatório agora. Tente de novo.") }
        }
    }

    private fun pickFromList(chs: List<Channel>): Channel? {
        if (chs.isEmpty()) return null
        val direct = chs.filter { !it.isYouTube && it.key !in Repo.dead }
        val pool = direct.ifEmpty { chs.filter { it.key !in Repo.dead } }.ifEmpty { chs }
        return pool[rng.nextInt(pool.size)]
    }

    // ---------------- sync fetch + disk cache ----------------

    private fun readCache(name: String, maxAgeMs: Long): String? {
        if (!::cacheDir.isInitialized) return null
        val f = File(cacheDir, name)
        if (!f.exists() || f.length() == 0L) return null
        if (maxAgeMs > 0 && System.currentTimeMillis() - f.lastModified() > maxAgeMs) return null
        return runCatching { f.readText(Charsets.UTF_8) }.getOrNull()
    }

    private fun writeCache(name: String, text: String) {
        if (!::cacheDir.isInitialized) return
        runCatching {
            val tmp = File(cacheDir, "$name.part")
            tmp.writeText(text, Charsets.UTF_8)
            tmp.renameTo(File(cacheDir, name))
        }
    }

    private fun fetchCountriesSync(force: Boolean): Pair<List<WorldCountry>, String?> {
        val cacheName = "countries_metadata.json"
        if (!force) {
            readCache(cacheName, CACHE_TTL_MS)?.let { cached ->
                val parsed = parseCountriesJson(cached)
                if (parsed.isNotEmpty()) return parsed to null
            }
        }
        // Primary: Famelack / TV Garden metadata
        val famelackErr = try {
            val text = Net.fetchText("$FAMELACK_BASE/countries_metadata.json")
            val parsed = parseCountriesJson(text)
            if (parsed.isNotEmpty()) {
                writeCache(cacheName, text)
                return parsed to null
            }
            "Catálogo de países vazio."
        } catch (e: Exception) {
            Net.friendly(e)
        }
        // Fallback: iptv-org countries list
        try {
            val text = Net.fetchText(IPTV_ORG_COUNTRIES)
            val parsed = parseIptvOrgCountriesJson(text)
            if (parsed.isNotEmpty()) return parsed to null
        } catch (_: Exception) {}
        // Offline fallback: stale cache
        readCache(cacheName, 0)?.let { stale ->
            val parsed = parseCountriesJson(stale)
            if (parsed.isNotEmpty()) return parsed to null
        }
        return emptyList<WorldCountry>() to famelackErr
    }

    private fun fetchCountryChannelsSync(country: WorldCountry, force: Boolean): Pair<List<Channel>, String?> {
        val cc = country.code.lowercase(Locale.ROOT)
        val jsonCache = "country_$cc.json"
        val m3uCache = "logos_$cc.m3u"

        // 1. Best-effort logos from iptv-org (cached 12h)
        val m3uText = if (!force) readCache(m3uCache, CACHE_TTL_MS) else null
        val freshM3u = m3uText ?: runCatching {
            val t = Net.fetchText("$IPTV_ORG_M3U_BASE/$cc.m3u")
            if (M3uParser.looksLikeM3u(t)) { writeCache(m3uCache, t); t } else null
        }.getOrNull() ?: readCache(m3uCache, 0)
        val logoMap = if (freshM3u != null) extractLogoMap(freshM3u) else emptyMap()

        // 2. Primary: Famelack country JSON
        if (!force) {
            readCache(jsonCache, CACHE_TTL_MS)?.let { cached ->
                val parsed = parseFamelackCountryJson(cached, country, logoMap)
                if (parsed.isNotEmpty()) return parsed to null
            }
        }
        var primaryErr: String? = null
        try {
            val text = Net.fetchText("$FAMELACK_BASE/countries/$cc.json")
            val parsed = parseFamelackCountryJson(text, country, logoMap)
            if (parsed.isNotEmpty()) {
                writeCache(jsonCache, text)
                return parsed to null
            }
        } catch (e: Exception) {
            primaryErr = Net.friendly(e)
        }

        // 3. Fallback: iptv-org country M3U directly
        if (freshM3u != null) {
            val parsed = parseIptvOrgM3u(freshM3u, country)
            if (parsed.isNotEmpty()) return parsed to null
        }

        // 4. Offline fallback: stale Famelack cache
        readCache(jsonCache, 0)?.let { stale ->
            val parsed = parseFamelackCountryJson(stale, country, logoMap)
            if (parsed.isNotEmpty()) return parsed to null
        }
        return emptyList<Channel>() to (primaryErr ?: "Nenhum canal aberto disponível para ${country.namePt}.")
    }

    // ---------------- pure parsers & helpers (unit-tested) ----------------

    private val nsfwWords = listOf(
        "xxx", "porn", "porno", "adult", "adulto", "erotic", "erotico", "hentai",
        "playboy", "brazzers", "redlight", "dorcel", "hustler", "penthouse",
        "venus tv", "sextreme", "vivid", "babes", "18+", "+18", "nsfw"
    )

    fun isNsfw(name: String, group: String = ""): Boolean {
        val hay = " ${fold(name)} ${fold(group)} "
        if (hay.contains(" xxx ") || hay.contains(";xxx") || hay.contains("xxx;")) return true
        return nsfwWords.any { w ->
            if (w.length <= 3) Regex("(^|[^a-z0-9])${Regex.escape(w)}([^a-z0-9]|$)").containsMatchIn(hay)
            else hay.contains(w)
        }
    }

    fun fold(s: String): String =
        Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

    /** Maps catalog code (e.g. "UK") to standard ISO 3166-1 alpha-2 code ("GB") for Locale & flag emojis. */
    fun isoCode(code: String): String = when (val u = code.trim().uppercase(Locale.ROOT)) {
        "UK" -> "GB"
        else -> u
    }

    fun flagForCode(code: String): String {
        val iso = isoCode(code)
        if (iso.length != 2 || !iso[0].isLetter() || !iso[1].isLetter()) return "🌍"
        val first = 0x1F1E6 + (iso[0] - 'A')
        val second = 0x1F1E6 + (iso[1] - 'A')
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    fun portugueseName(code: String, fallbackEn: String): String {
        val iso = isoCode(code)
        val pt = Locale("", iso).getDisplayCountry(Locale("pt", "BR")).trim()
        return if (pt.isNotBlank() && !pt.equals(iso, ignoreCase = true)) pt else fallbackEn
    }

    fun normalizeYouTubeUrl(raw: String): String {
        val u = raw.trim()
        val vid = Yt.directVideoId(u)
        return if (vid != null) "https://www.youtube.com/watch?v=$vid" else u
    }

    fun parseCountriesJson(json: String): List<WorldCountry> {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
        val out = ArrayList<WorldCountry>()
        val keys = root.keys()
        while (keys.hasNext()) {
            val code = keys.next().uppercase(Locale.ROOT)
            val o = root.optJSONObject(code) ?: continue
            val count = o.optInt("channelCount", 0)
            if (!o.optBoolean("hasChannels", count > 0) || count <= 0) continue
            val en = o.optString("country", code).ifBlank { code }
            out.add(WorldCountry(code, portugueseName(code, en), en, flagForCode(code), count))
        }
        val coll = Collator.getInstance(Locale("pt", "BR"))
        out.sortWith { a, b -> coll.compare(a.namePt, b.namePt) }
        return out
    }

    fun parseIptvOrgCountriesJson(json: String): List<WorldCountry> {
        val arr = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        val out = ArrayList<WorldCountry>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val rawCode = o.optString("code").uppercase(Locale.ROOT)
            if (rawCode.length != 2) continue
            val code = if (rawCode == "GB") "UK" else rawCode
            val en = o.optString("name", code).ifBlank { code }
            val flag = o.optString("flag").ifBlank { flagForCode(code) }
            out.add(WorldCountry(code, portugueseName(code, en), en, flag, -1))
        }
        val coll = Collator.getInstance(Locale("pt", "BR"))
        out.sortWith { a, b -> coll.compare(a.namePt, b.namePt) }
        return out
    }

    fun extractLogoMap(m3uText: String): Map<String, String> {
        val parsed = M3uParser.parse(m3uText)
        val map = HashMap<String, String>(parsed.channels.size)
        for (c in parsed.channels) {
            if (c.logo.isBlank()) continue
            val norm = normChannelName(c.name)
            if (norm.isNotBlank() && norm !in map) map[norm] = c.logo
        }
        return map
    }

    private fun normChannelName(name: String): String =
        fold(name)
            .replace(Regex("\\([^)]*\\)|\\[[^\\]]*\\]"), " ")
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

    fun parseFamelackCountryJson(
        json: String,
        country: WorldCountry,
        logoMap: Map<String, String> = emptyMap(),
    ): List<Channel> {
        val arr = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        val listId = listIdFor(country.code)
        val groupLabel = "${country.flag} ${country.namePt}"
        val out = ArrayList<Channel>(arr.length())
        val seen = HashSet<String>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optBoolean("isGeoBlocked", false)) continue
            val name = o.optString("name").trim()
            if (name.isBlank() || isNsfw(name)) continue
            val sources = o.optJSONObject("sources") ?: continue
            val streams = jsonStringList(sources.optJSONArray("streams"))
                .filter { it.startsWith("http://", true) || it.startsWith("https://", true) }
            val ytUrls = jsonStringList(sources.optJSONArray("youtube"))
                .map { normalizeYouTubeUrl(it) }
                .filter { it.startsWith("http", true) }

            val primaryUrl: String
            val fallbacks: List<String>
            if (streams.isNotEmpty()) {
                primaryUrl = streams.first()
                fallbacks = streams.drop(1)
            } else if (ytUrls.isNotEmpty()) {
                primaryUrl = ytUrls.first()
                fallbacks = emptyList()
            } else {
                continue
            }
            if (!seen.add(primaryUrl)) continue

            val langs = jsonStringList(o.optJSONArray("languages"))
            val langCode = langs.firstOrNull()?.uppercase(Locale.ROOT)?.take(3).orEmpty()
            val logo = logoMap[normChannelName(name)].orEmpty()
            out.add(
                Channel(
                    name = name,
                    url = primaryUrl,
                    group = groupLabel,
                    logo = logo,
                    listId = listId,
                    number = out.size + 1,
                    fallbackUrls = fallbacks,
                    lang = langCode,
                )
            )
        }
        return out
    }

    fun parseIptvOrgM3u(m3uText: String, country: WorldCountry): List<Channel> {
        val listId = listIdFor(country.code)
        val groupLabel = "${country.flag} ${country.namePt}"
        val parsed = M3uParser.parse(m3uText, listId = listId)
        val out = ArrayList<Channel>(parsed.channels.size)
        val seen = HashSet<String>()
        for (c in parsed.channels) {
            if (c.name.contains("[Geo-blocked]", ignoreCase = true)) continue
            if (c.name.contains("[Not 24/7]", ignoreCase = true)) continue
            if (isNsfw(c.name, c.group)) continue
            if (!seen.add(c.url)) continue
            val cleanName = c.name.replace(Regex("\\s*\\((?:\\d+p|SD|HD|FHD|4K)\\)\\s*", RegexOption.IGNORE_CASE), " ").trim()
            out.add(
                c.copy(
                    name = cleanName.ifBlank { c.name },
                    group = groupLabel,
                    listId = listId,
                    number = out.size + 1,
                )
            )
        }
        return out
    }

    private fun jsonStringList(a: JSONArray?): List<String> {
        if (a == null) return emptyList()
        val out = ArrayList<String>(a.length())
        for (i in 0 until a.length()) {
            val s = a.optString(i).trim()
            if (s.isNotBlank()) out.add(s)
        }
        return out
    }
}
