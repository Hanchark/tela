package app.tela.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Xml
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors

object Repo {
    const val STARTER_ID = "publicos"
    const val YT_ID = "youtube"
    private lateinit var app: Context
    private val io = Executors.newFixedThreadPool(3)
    private val main = Handler(Looper.getMainLooper())

    val playlists = ArrayList<Playlist>()
    private val channelsByList = HashMap<String, List<Channel>>()
    private val headerEpg = HashMap<String, List<String>>()
    val favorites = LinkedHashSet<String>()
    val recents = ArrayList<String>()
    private val worldSaved = LinkedHashMap<String, Channel>()
    @Volatile var epg: EpgIndex? = null
    @Volatile var loaded = false

    private val listeners = LinkedHashSet<() -> Unit>()
    fun addListener(l: () -> Unit) { listeners.add(l) }
    fun removeListener(l: () -> Unit) { listeners.remove(l) }
    private fun notifyChanged() = main.post { listeners.toList().forEach { it() } }

    fun init(c: Context) {
        app = c.applicationContext
        io.execute {
            loadState()
            rebuildSnapshot()
            loaded = true
            notifyChanged()
            refreshEpg(false)
        }
    }

    // ---------- persistence ----------
    private fun f(name: String) = File(app.filesDir, name)
    private fun listFile(id: String) = File(File(app.filesDir, "lists").apply { mkdirs() }, "$id.m3u")

    private fun loadState() {
        playlists.clear(); channelsByList.clear(); favorites.clear(); recents.clear(); worldSaved.clear()
        playlists.add(Playlist(STARTER_ID, "Canais abertos gratuitos", "", builtIn = true))
        playlists.add(Playlist(YT_ID, "Canais oficiais no YouTube", "", builtIn = true))
        runCatching {
            val arr = JSONArray(f("lists.json").readText())
            for (i in 0 until arr.length()) playlists.add(playlistFromJson(arr.getJSONObject(i)))
        }
        runCatching {
            val o = JSONObject(f("user.json").readText())
            o.optJSONArray("favorites")?.let { a -> for (i in 0 until a.length()) favorites.add(a.getString(i)) }
            o.optJSONArray("recents")?.let { a -> for (i in 0 until a.length()) recents.add(a.getString(i)) }
        }
        runCatching {
            val arr = JSONArray(f("world_saved.json").readText())
            for (i in 0 until arr.length()) {
                val c = worldChannelFromJson(arr.getJSONObject(i))
                worldSaved[c.key] = c
            }
        }
        for (p in playlists) loadChannels(p)
    }

    private fun loadChannels(p: Playlist) {
        // 1.4.1: stream the file line by line instead of loading the whole playlist as one String.
        val parsed = try {
            if (p.builtIn) app.assets.open(if (p.id == YT_ID) "youtube.m3u" else "starter.m3u").bufferedReader(Charsets.UTF_8).use { M3uParser.parse(it, p.id, p.userAgent, p.referrer) }
            else listFile(p.id).takeIf { it.exists() }?.bufferedReader(Charsets.UTF_8)?.use { M3uParser.parse(it, p.id, p.userAgent, p.referrer) }
                ?: ParsedM3u(emptyList(), emptyList())
        } catch (e: Throwable) {
            if (e is OutOfMemoryError) ParsedM3u(emptyList(), emptyList()) else throw e
        }
        // Dedup only inside this list. The same URL in another list is a separate entry.
        channelsByList[p.id] = Cats.uniqueInList(parsed.channels)
        headerEpg[p.id] = parsed.epgUrls
        p.channelCount = channelsByList[p.id].orEmpty().size
    }

    @Synchronized fun saveLists() {
        val arr = JSONArray()
        playlists.filter { !it.builtIn }.forEach { arr.put(plToJson(it)) }
        f("lists.json").writeText(arr.toString())
    }

    @Synchronized fun saveUser() {
        val o = JSONObject()
        o.put("favorites", JSONArray(favorites.toList()))
        o.put("recents", JSONArray(recents.toList()))
        f("user.json").writeText(o.toString())
        saveWorldChannels()
    }

    @Synchronized private fun saveWorldChannels() {
        val keep = HashSet<String>(favorites.size + recents.size)
        keep.addAll(favorites); keep.addAll(recents)
        worldSaved.keys.retainAll { it in keep }
        val arr = JSONArray()
        worldSaved.values.forEach { c ->
            arr.put(JSONObject().apply {
                put("name", c.name); put("url", c.url); put("group", c.group)
                put("logo", c.logo); put("listId", c.listId); put("lang", c.lang)
                if (c.fallbackUrls.isNotEmpty()) put("fallbackUrls", JSONArray(c.fallbackUrls))
            })
        }
        f("world_saved.json").writeText(arr.toString())
    }

    private fun worldChannelFromJson(o: JSONObject): Channel {
        val fb = ArrayList<String>()
        o.optJSONArray("fallbackUrls")?.let { a -> for (i in 0 until a.length()) fb.add(a.getString(i)) }
        return Channel(
            name = o.getString("name"), url = o.getString("url"),
            group = o.optString("group"), logo = o.optString("logo"),
            listId = o.optString("listId"), lang = o.optString("lang"),
            fallbackUrls = fb,
        )
    }

    private fun plToJson(p: Playlist) = JSONObject().apply {
        put("id", p.id); put("name", p.name); put("url", p.url); put("isLocal", p.isLocal)
        put("epgUrl", p.epgUrl); put("userAgent", p.userAgent); put("referrer", p.referrer)
        put("updatedAt", p.updatedAt); put("lastError", p.lastError)
        put("type", p.type); put("xtUser", p.xtUser); put("note", p.note)
        if (p.xtPass.isNotEmpty()) put("xtPassEnc", Secret.encrypt(p.xtPass))
    }

    /** Channels that failed this session (auto-skipped when zapping). */
    val dead = HashSet<String>()

    // ---------- channels ----------
    /**
     * 1.4.3: immutable catalog built on the io thread whenever lists, channels or visibility change.
     * The UI thread only reads these fields: no scans, copies or locks on the main thread.
     */
    @Volatile private var snapshot = Catalogs.empty()
    private val snapshotLock = Any()

    /** Builds the catalog snapshot. Call on the io thread, before notifyChanged(). */
    fun rebuildSnapshot() = synchronized(snapshotLock) {
        val (pls, by) = synchronized(this) { playlists.toList() to HashMap(channelsByList) }
        snapshot = Catalogs.build(pls, by) { isVisible(it) }
    }

    /** Rebuilds the snapshot on the io thread, then notifies the UI. */
    private fun publishCatalogChanged() {
        io.execute { rebuildSnapshot(); notifyChanged() }
    }

    /** All visible channels, numbered 1..N in list order. The same URL in two lists appears twice (with each list's label). */
    fun allChannels(): List<Channel> = snapshot.all

    /** This list's own channels, independent of every other list. */
    fun channelsOf(listId: String): List<Channel> = synchronized(this) { channelsByList[listId].orEmpty() }

    /** Channels of one list as shown in the catalog (catalog numbers), without scanning the whole catalog. */
    fun catalogChannelsOf(listId: String): List<Channel> = snapshot.byList[listId] ?: emptyList()

    /**
     * Channels of a category key, without scanning the 300k catalog:
     * list:<id> -> that list; list:<id>+group -> filter that list only; built-in group -> filter built-in lists only.
     */
    fun channelsInCategory(cat: String): List<Channel> = Catalogs.inCategory(snapshot, cat, MainActivity.CAT_ALL)

    fun groups(): List<String> {
        val g = LinkedHashSet<String>()
        allChannels().forEach { g.add(it.group.ifBlank { "Sem categoria" }) }
        return g.toList()
    }

    fun listName(id: String) = snapshot.listNames[id].orEmpty()

    fun builtinGroupCounts(): List<Pair<String, Int>> = snapshot.builtinGroups

    fun userSections(): List<Cats.UserSection> = snapshot.userSections

    fun byKey(key: String) = allChannels().firstOrNull { it.key == key || it.url == key }
        ?: synchronized(this) { worldSaved[key] ?: worldSaved.values.firstOrNull { it.url == key } }
        ?: World.findChannelByKey(key)

    /** Catalog numbers are 1..N in list order, so this is O(1) with no extra memory. */
    fun byNumber(n: Int): Channel? = Catalogs.byNumber(allChannels(), n)

    /** List id -> list name, resolved once (for search). */
    fun listNames(): Map<String, String> = snapshot.listNames

    fun playlist(id: String) = synchronized(this) { playlists.firstOrNull { it.id == id } }

    fun isFav(c: Channel) = c.key in favorites || c.url in favorites
    fun toggleFav(c: Channel): Boolean {
        val had = c.key in favorites || c.url in favorites
        if (had) { favorites.remove(c.key); favorites.remove(c.url) } else {
            favorites.add(c.key)
            if (c.isWorld) synchronized(this) { worldSaved[c.key] = c }
        }
        io.execute { saveUser() }; notifyChanged(); return !had
    }

    fun addRecent(c: Channel) {
        if (c.isWorld) synchronized(this) { worldSaved[c.key] = c }
        recents.remove(c.key); recents.remove(c.url); recents.add(0, c.key)
        while (recents.size > 30) recents.removeAt(recents.size - 1)
        Prefs.lastChannel = c.key
        io.execute { saveUser() }
    }

    fun favoriteChannels() = favorites.mapNotNull { byKey(it) }
    fun recentChannels() = recents.mapNotNull { byKey(it) }

    fun refreshVisibility() { publishCatalogChanged() }
    fun isVisible(p: Playlist) = !p.builtIn || (if (p.id == YT_ID) Prefs.showYouTube else Prefs.showStarter)
    fun youTubeChannels() = allChannels().filter { it.isYouTube }
    fun hasYouTubeChannels() = snapshot.hasYouTube

    /** 1.4.4: visible channels that the player can play (no YouTube entries), precomputed; no copy. */
    fun playableChannels(): List<Channel> = snapshot.playableAll

    /** 1.4.4: O(1) when [num] is the channel's catalog number; otherwise the linear byKey scan. */
    fun byNumberAndKey(num: Int, key: String): Channel? =
        Catalogs.byNumberAndKey(allChannels(), num, key) ?: byKey(key)

    // ---------- playlist management ----------
    fun newId() = "l" + System.currentTimeMillis().toString(36)

    fun addOrUpdate(p: Playlist, localText: String?, done: (String?) -> Unit) = addOrUpdate(p, localText, null, done)

    /** 1.4.1: saves a local list from a temp file (streamed import), without a giant String. */
    fun addOrUpdateFile(p: Playlist, localFile: File, done: (String?) -> Unit) = addOrUpdate(p, null, localFile, done)

    private fun addOrUpdate(p: Playlist, localText: String?, localFile: File?, done: (String?) -> Unit) {
        io.execute {
            // A list opened at app start must not be added before the saved lists are loaded (loadState would drop it).
            while (!loaded) Thread.sleep(40)
            synchronized(this) { if (playlists.none { it.id == p.id }) playlists.add(p) }
            if (localFile != null) {
                val dest = listFile(p.id)
                val moved = localFile.renameTo(dest) || runCatching { localFile.copyTo(dest, overwrite = true); localFile.delete(); true }.getOrDefault(false)
                if (!moved) { main.post { done("Não consegui salvar o arquivo da lista.") }; return@execute }
                p.isLocal = true; p.url = ""; p.updatedAt = System.currentTimeMillis()
                p.lastError = ""
            } else if (localText != null) {
                listFile(p.id).writeText(localText); p.isLocal = true; p.updatedAt = System.currentTimeMillis()
                p.lastError = ""
            }
            saveLists()
            val err = if (localText == null && p.url.isNotBlank()) download(p) else null
            synchronized(this) { loadChannels(p) }
            if (err == null && p.channelCount == 0) p.lastError = "A lista foi lida, mas nenhum canal foi encontrado."
            saveLists()
            rebuildSnapshot()
            notifyChanged()
            refreshEpg(true)
            main.post { done(err ?: p.lastError.ifBlank { null }) }
        }
    }

    private fun download(p: Playlist): String? = if (p.isXtream) downloadXtream(p) else try {
        val text = Net.fetchText(p.url, p.userAgent, p.referrer)
        if (!M3uParser.looksLikeM3u(text)) throw Exception("O endereço não devolveu uma lista M3U.")
        listFile(p.id).writeText(text)
        p.updatedAt = System.currentTimeMillis(); p.lastError = ""
        null
    } catch (e: Exception) {
        p.lastError = Net.friendly(e); p.lastError
    }

    private fun downloadXtream(p: Playlist): String? = try {
        val ua = p.userAgent; val ref = p.referrer
        val auth = Xtream.parseAuth(Net.fetchText(Xtream.apiUrl(p.url, p.xtUser, p.xtPass), ua, ref))
        p.note = auth.message
        if (!auth.ok) throw Exception(auth.message)
        val cats = Xtream.parseCategories(Net.fetchText(Xtream.apiUrl(p.url, p.xtUser, p.xtPass, "get_live_categories"), ua, ref))
        val live = Xtream.parseLive(Net.fetchText(Xtream.apiUrl(p.url, p.xtUser, p.xtPass, "get_live_streams"), ua, ref),
            p.url, p.xtUser, p.xtPass, cats, Xtream.chooseFormat(auth.formats), p.id)
        if (live.isEmpty()) throw Exception("Login certo, mas o servidor não mandou nenhum canal ao vivo.")
        listFile(p.id).writeText(Xtream.toM3u(live))
        p.updatedAt = System.currentTimeMillis(); p.lastError = ""
        null
    } catch (e: Exception) {
        // Never include the request URL (it contains the password) in messages.
        p.lastError = if (e is Net.HttpError || e is java.io.IOException) Net.friendly(e) else (e.message ?: "Falha no login Xtream")
        p.lastError
    }

    fun refresh(p: Playlist, done: (String?) -> Unit) {
        if (p.builtIn || (p.isLocal && !p.isXtream)) { main.post { done(null) }; return }
        addOrUpdate(p, null, done)
    }

    fun refreshAll(done: () -> Unit) {
        io.execute {
            playlists.filter { !it.builtIn && (!it.isLocal || it.isXtream) && it.url.isNotBlank() }.forEach { p ->
                download(p); synchronized(this) { loadChannels(p) }
            }
            saveLists(); rebuildSnapshot(); notifyChanged(); refreshEpg(true)
            main.post(done)
        }
    }

    fun remove(p: Playlist) {
        if (p.builtIn) return
        synchronized(this) { playlists.remove(p); channelsByList.remove(p.id); headerEpg.remove(p.id) }
        listFile(p.id).delete()
        io.execute { saveLists(); rebuildSnapshot(); notifyChanged() }
    }

    /** Deletes only user-added lists (built-in are ignored). */
    fun removeAll(ids: Collection<String>) {
        val doomed = ListCheck.deletable(playlists.toList(), ids)
        doomed.forEach { remove(it) }
    }

    /** Cached M3U text for a user list (for verifying a local file without re-fetching). */
    fun cachedListText(p: Playlist): String? = listFile(p.id).takeIf { it.exists() }?.readText()

    fun readUri(uri: Uri): String =
        app.contentResolver.openInputStream(uri)!!.use { Net.maybeGunzip(it).readBytes().toString(Charsets.UTF_8) }

    // ---------- EPG ----------
    fun epgUrls(): List<String> {
        val s = LinkedHashSet<String>()
        synchronized(this) {
            playlists.forEach { p ->
                if (!isVisible(p) || p.id == YT_ID) return@forEach
                if (p.epgUrl.isNotBlank()) s.add(p.epgUrl.trim())
                else if (p.isXtream && p.xtUser.isNotBlank()) s.add(Xtream.epgUrl(p.url, p.xtUser, p.xtPass))
                else headerEpg[p.id]?.let { s.addAll(it) }
            }
        }
        return s.filter { it.startsWith("http") }
    }

    @Volatile private var epgRunning = false
    fun refreshEpg(force: Boolean) {
        if (epgRunning) return
        io.execute {
            epgRunning = true
            try {
                val urls = epgUrls()
                if (urls.isEmpty()) { epg = null; notifyChanged(); return@execute }
                val wanted = HashSet<String>()
                allChannels().forEach { c -> listOf(c.tvgId, c.tvgName, c.name).forEach { v -> XmltvParser.norm(v).takeIf { it.isNotEmpty() }?.let(wanted::add) } }
                val now = System.currentTimeMillis()
                val progs = HashMap<String, MutableList<Programme>>()
                val names = HashMap<String, String>()
                for (u in urls) {
                    val cache = File(File(app.cacheDir, "epg").apply { mkdirs() }, "e" + u.hashCode().toString(16) + ".xml")
                    try {
                        if (force || !cache.exists() || now - cache.lastModified() > 12 * 3600_000L) {
                            val tmp = File(cache.path + ".tmp")
                            Net.open(u).use { inp -> tmp.outputStream().use { inp.copyTo(it) } }
                            tmp.renameTo(cache)
                        }
                        Net.maybeGunzip(cache.inputStream()).use { inp ->
                            val xp = Xml.newPullParser(); xp.setInput(inp, null)
                            val r = XmltvParser.parse(xp, now - 6 * 3600_000L, now + 36 * 3600_000L, wanted)
                            r.programmes.forEach { (k, v) -> progs.getOrPut(k) { ArrayList() }.addAll(v) }
                            r.names.forEach { (k, v) -> names.putIfAbsent(k, v) }
                        }
                    } catch (_: Exception) { }
                }
                progs.values.forEach { l -> l.sortBy { it.start } }
                epg = EpgIndex(XmltvParser.Result(progs, names))
                notifyChanged()
            } finally { epgRunning = false }
        }
    }

    // ---------- backup ----------
    fun backupJson(): String {
        val o = JSONObject()
        o.put("app", "Tela"); o.put("version", 1); o.put("createdAt", System.currentTimeMillis())
        val arr = JSONArray()
        synchronized(this) {
            playlists.filter { !it.builtIn }.forEach { p ->
                val j = plToJson(p)
                if (p.isLocal) runCatching { j.put("content", listFile(p.id).readText()) }
                // The Keystore key cannot move to another device, so the backup carries the password in clear text.
                j.remove("xtPassEnc"); if (p.xtPass.isNotEmpty()) j.put("xtPassPlain", p.xtPass)
                arr.put(j)
            }
        }
        o.put("lists", arr)
        o.put("favorites", JSONArray(favorites.toList()))
        o.put("recents", JSONArray(recents.toList()))
        o.put("settings", JSONObject(Prefs.exportMap()).also { Lock.exportTo(it) })
        return o.toString(2)
    }

    /** Returns number of lists restored. */
    fun restoreJson(text: String, done: (Int?, String?) -> Unit) {
        io.execute {
            try {
                val o = JSONObject(text)
                if (o.optString("app") != "Tela") throw Exception("Este arquivo não é um backup do Tela.")
                val arr = o.getJSONArray("lists")
                val restored = ArrayList<Playlist>()
                for (i in 0 until arr.length()) {
                    val j = arr.getJSONObject(i)
                    val p = playlistFromJson(j)
                    if (j.has("content")) listFile(p.id).writeText(j.getString("content"))
                    restored.add(p)
                }
                synchronized(this) {
                    playlists.removeAll { !it.builtIn }
                    playlists.addAll(restored)
                    favorites.clear(); o.optJSONArray("favorites")?.let { a -> for (i in 0 until a.length()) favorites.add(a.getString(i)) }
                    recents.clear(); o.optJSONArray("recents")?.let { a -> for (i in 0 until a.length()) recents.add(a.getString(i)) }
                }
                o.optJSONObject("settings")?.let { s ->
                    if (s.has("textSize")) Prefs.textSize = s.getInt("textSize")
                    if (s.has("highContrast")) Prefs.highContrast = s.getBoolean("highContrast")
                    if (s.has("subtitleSize")) Prefs.subtitleSize = s.getInt("subtitleSize")
                    if (s.has("openLast")) Prefs.openLastOnStart = s.getBoolean("openLast")
                    if (s.has("showStarter")) Prefs.showStarter = s.getBoolean("showStarter")
                    if (s.has("showYouTube")) Prefs.showYouTube = s.getBoolean("showYouTube")
                    if (s.has("ytMode")) Prefs.ytMode = s.getInt("ytMode")
                    if (s.has("aspect")) Prefs.aspectMode = s.getInt("aspect")
                    Lock.importFrom(s)
                }
                saveLists(); saveUser()
                restored.forEach { p -> if (!p.isLocal && p.url.isNotBlank()) download(p); synchronized(this) { loadChannels(p) } }
                saveLists(); rebuildSnapshot(); notifyChanged(); refreshEpg(true)
                main.post { done(restored.size, null) }
            } catch (e: Exception) {
                main.post { done(null, e.message ?: "Arquivo inválido") }
            }
        }
    }
}
