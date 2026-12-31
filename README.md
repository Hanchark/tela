# Tela

Player IPTV/M3U leve para celular, TV Box e Android TV.

Baixe a versão mais recente em [Releases](https://github.com/Hanchark/tela/releases/latest).

Ideias: Hanchark · Desenvolvimento: Grok Bot

---

# Tela — reprodutor de listas M3U (celular, TV Box e Smart TV Android)

Native Kotlin + AndroidX Media3 (ExoPlayer). One APK for phone, Android TV / Google TV and TV boxes.
Package `app.tela.player` · minSdk 23 · targetSdk 36 · pure Kotlin/JVM (no native libs → runs on arm64-v8a, armeabi-v7a, x86).

No ads, no analytics, no telemetry, no self-updater, no built-in third-party/pirate sources.

## Build
```
export JAVA_HOME=/home/box/jdk21 ANDROID_HOME=/home/box/android-sdk
./gradlew testReleaseUnitTest assembleRelease
cp app/build/outputs/apk/release/app-release.apk tela.apk
```

## Signing key (KEEP IT — needed for every future update)
- Keystore: `keystore/tela-release.jks` (RSA 4096, valid until 2054)
- Passwords/alias: `keystore/keystore.properties` (alias `tela`)
- Cert SHA-256: `43:FB:1E:3C:86:B4:D4:9E:27:27:81:09:82:60:AB:1E:1E:87:51:11:C0:3D:72:B1:39:50:3A:04:00:D6:2D:D0`
- If this file is lost, installed copies can no longer be updated in place (would require uninstall/reinstall).
- Make a copy of the `keystore/` folder outside this box (phone folder / SD card), never commit it to a public repo.

## Starter list (assets/starter.m3u)
Only free, official public broadcasters, URLs taken from the broadcaster's own live page and verified
with `tools/verify_streams.py` (playlist → variant → media segment, HTTP 200). Re-run before each release:
```
python3 tools/verify_streams.py app/src/main/assets/starter.m3u
```
1.1: 29 channels in groups Públicas, Legislativas, Educativas, Religiosas, Notícias, Internacionais, Rádios.
The official source page of every URL is listed in the header comments of `starter.m3u`; `ParserTest.starterListIsValid`
fails the build if a host outside the allow-list (official broadcaster domains / their contracted CDN) appears.
No logos are bundled (initials only), so there are no logo-license concerns.

## 1.1 features
- **Xtream Codes login** (`Xtream.kt`): server + user + password → `player_api.php` (auth, live categories, live streams),
  EPG from the server's `xmltv.php`. Live TV only. Converted to an internal M3U cache in app-private storage.
  - Password stored encrypted with an Android Keystore AES-GCM key (`Secret.kt`); never written to logs or error messages
    (`Net.friendly` masks URLs). Caveats: the private list cache necessarily contains stream URLs that embed the
    credentials (Xtream URL format), and a user-made backup file stores the password in clear text so it can be restored
    on another device — keep backups private.
- **Bloqueio infantil** (`Lock.kt`): optional 4-digit PIN (salted SHA-256), lock channels (long-press) or whole categories
  (Settings). PIN required to play a locked channel and to change lock settings; locked channels skipped on CH+/−
  until unlocked for the session.
- **Guia** (`GuideActivity.kt`): grid EPG, time horizontal / channels vertical, now-line, D-pad + touch, select → tune.
  Opened from the "▦ Guia" button, the remote's GUIDE key, or the player options.
- **Auto-skip**: while zapping with CH+/−, a channel that fails is marked off-air for the session and skipped.

## Structure
- `M3uParser.kt` — M3U/M3U8 parser (group-title, tvg-*, url-tvg/x-tvg-url, #EXTVLCOPT, Kodi `|User-Agent=`)
- `Xmltv.kt` — streaming XMLTV parser (gz ok) + now/next index
- `Repo.kt` — lists, favorites, recents, EPG, backup/restore (JSON, local file only)
- `MainActivity` (channel browser) · `PlayerActivity` (Media3 player) · `ListsActivity` · `SettingsActivity`
- `Xtream.kt` · `Secret.kt` · `Lock.kt` · `GuideActivity.kt` (1.1)
- `Yt.kt` · `YouTubeActivity.kt` · `Wvc.kt` (1.2) · `Cast.kt` (1.2.4)
- `Ui.kt` — theme palette (normal / high-contrast), focus rings, big dialogs, app-wide text scaling

## 1.2 features
- **+7 official HLS channels** (TVE RS, Canal Educação, Canal Rural, TV Novo Tempo, RTP1, RTP Açores, RTP Madeira) → 36 in
  `starter.m3u`, all re-verified with `tools/verify_streams.py` on 22/11/2026.
- **Official YouTube channels** (`assets/youtube.m3u`, 66 handles, groups YouTube / Esportes Brasil / Federações / Esportes Mundo).
  Handles were checked against the channel page and, where possible, the owner's official site (sources in the file header
  and `notes/youtube-esportes.md`). Can be hidden in Ajustes or Listas.
  - Playback never extracts streams. Ajustes › YouTube: **Abrir no app do YouTube** (default; ACTION_VIEW to the watch
    URL of the current live, `/@handle/live`, or `/@handle/streams` for channels with simultaneous lives; YouTube TV app
    on TV, phone app otherwise, browser fallback) or **Tocar no Tela** (official IFrame Player API in a WebView; on error
    101/150/152/153 or a 25 s timeout it offers the app hand-off). No ad blocking.
  - **● Ao vivo agora**: reads the public `https://www.youtube.com/@handle/live` page (no API key, cookie-consent
    answered "reject all"), detects `liveBroadcastDetails.isLiveNow` / watch-page `isLive`, keeps title + video id.
    6 parallel requests, stops reading each page as soon as it can decide, cache 5 min (memory + `yt_live.json`),
    "⟳ Atualizar" button, friendly message when offline. Parser unit-tested with trimmed real pages
    (`src/test/resources/yt`). Manual network check: `TELA_NET=1 ./gradlew testReleaseUnitTest --tests '*YtNetCheck'`
    (writes `/tmp/tela_live.txt`).
- **Enviar para Web Video Caster** (phone only; hidden on TV): long-press menu and player options. Documented WVC intent
  API (webvideocaster.com/integrations): ACTION_VIEW + `setPackage(com.instantbits.cast.webvideo)`, MIME
  `application/x-mpegURL` / `application/dash+xml` / `audio/*` / `video/*`, extras `title`,
  `android.media.intent.extra.HTTP_HEADERS` (User-Agent/Referer from the list), `secure_uri=true` for Xtream URLs.
  Not installed → Play Store page or "Abrir com outro app…" chooser. YouTube entries are not sent (cast from the YouTube app).

## 1.3.0 — repaginada visual (celular e TV)
- **Logos reais**: `youtube.m3u` now carries `tvg-logo` for all **90** YouTube entries (89 handles): the channel's own avatar on `yt3.googleusercontent.com`, fetched and verified (image HTTP 200) with `tools/fetch_logos.py` on 12/12/2026. Re-run it when adding channels (it only fills missing logos).
  `ImageLoader` rewritten: memory LRU + persistent disk cache (`cacheDir/logos`, SHA-1 file names, temp file + rename, 40 MB cap trimmed oldest-first), safe downsampling, smooth circular crop, de-duplicated downloads, request-key tagging so recycled RecyclerView cards never show another channel's logo, failed URLs retried after 15 min. Bitmaps are never recycled by hand. Channels without a logo get a new **monogram** (soft gradient, thin translucent ring, medium-weight initials).
- **Phone header**: brand **Tela** + **Guia / Listas / Ajustes** on a clean first row (falls back to icons only when they would not fit, e.g. Aa Grande/Enorme), full-width **Buscar canal** bar below with a magnifier and a **✕** clear button. TV/landscape keep one row.
- **Compact YouTube strip** (Ao vivo agora): one line ("Verificando YouTube · 36/68 · 13 ao vivo" / "12 ao vivo · verificado às 14:02") with a thin progress line and a compact ⟳ button (labeled "Atualizar" on TV/landscape). TalkBack still reads the full sentence.
- **Channel cards**: 16dp corners, raised graphite surface, 1dp border, orange focus ring + lift on TV. Top row: number (+ ★) and a pill **● AO VIVO** (red) or **CATÁLOGO** (steel-teal, `/videos` on-demand channels). Round logo with a thin ring; name in medium weight (2 lines); subtitle without the redundant "YouTube · " prefix (`Cats.shortLabel`: "Esportes · Mundo", "Filmes · Português"); live title shown cleanly in up to 2 lines.
- **Categories**: the selected one is a filled orange pill with dark text; others are dark pills with a thin border; counts smaller/dimmed. Phone chips are slimmer (44dp) and the selected chip scrolls into view; the TV/landscape sidebar has the same clear selection and D-pad focus ring. Labels shortened (keys unchanged, so `lastGroup` and filters keep working).
- **Cinema dark palette**: bg `#0A0E15`, cards `#151C29`, borders `#243045`, accent `#F58220`/`#FF9436`, steel-teal `#38A3A5`, text `#F4F7FB`/`#9AA8BD`; applied to Listas, Ajustes and Guia (thin borders, teal section titles) without changing their flows. **Alto contraste** preserved: black background, white text and borders, yellow `#FFD600` focus with thick rings; monograms become black/white.
- Android 15+ edge-to-edge: app screens (not the player) now pad for the status/navigation bars.
- Tests: `CatsTest.shortLabelsDropYouTubePrefix`, `CatsTest.monogramInitials`. Screenshots: `/workspace/tela-shots/v130-*.png`.

## 1.2.8
- A pedido do Jairo, + 4 canais de filmes do YouTube (liberados pelo YouTube; sem titular oficial confirmado): **Canal Eba! (filmes dublados e legendados)** (@CanalEba/videos), **Film Plus (filmes dublados)** (@filmplusbr/videos) e **Alta Tensão (ação, aventura e terror)** (channel/UC8L4Qu7R0S1MHpVWjO6xx9A/videos, pelo ID para evitar o handle com acento) em **YouTube · Filmes (Português)**; **Cult Cinema Classics (mudos e clássicos)** (@CultCinemaClassics/videos) em **YouTube · Filmes Clássicos**. A seção Filmes passa a ter 17 entradas (10 em Português + 7 em Clássicos). Comportamento igual ao das demais entradas /videos.

## 1.2.7
- **Filmes** (13 canais oficiais do YouTube, conferidos em 12/12/2026): grupo **YouTube · Filmes (Português)** (NetMovies ao vivo 24h e catálogo, Filmelier TV BR, Europa Filmes, O2 Play, Swen Filmes, Museu Mazzaropi) e **YouTube · Filmes Clássicos** (SF Studios Classics, Eye Filmmuseum, Mosfilm, Library of Congress, BFI, Korean Film Archive).
- Canais sob demanda: URL terminada em `/videos`. O Tela não os checa em "Ao vivo agora" (sem requisições extras nem falso offline), não mostra o aviso "não está ao vivo agora" e abre direto a aba Vídeos do canal no app do YouTube (TV: app YouTube TV; navegador como alternativa). NetMovies tem `/live` e `/videos` independentes (o cache de lives é por handle e só é lido por entradas `/live` e `/streams`). Aceita `/@handle/videos` e `/channel/UC…/videos`.
- Não incluídos por falta de titular oficial confirmado: Canal Eba!, Film Plus, Alta Tensão, Cult Cinema Classics.

## 1.2.6
- Themed-icon monochrome layer added: TV bezel, mirroring arcs, source dot and legs, fitted to the 66% safe circle so MIUI themed tiles keep the silhouette readable.

## 1.2.5
- Launcher icon variant C: the TV and mirroring symbol, larger, on a medium steel-teal field `#D2E0E6` that fills the whole square (no dark leftover that MIUI shows as a black tile). Round mipmaps added.

## 1.2.4
- **📡 Transmitir** (phone only, hidden on TV): a small watermark-style Material Cast icon sits on the video in the
  top-right corner (48dp tap target, ~45% opacity, dark disc so it stays visible on light or dark pictures). It stays
  on screen while you watch and brightens when the info overlay appears. Tapping it opens a menu with **Enviar para Web
  Video Caster** (pauses the player, same `Wvc.send` as before) and **Espelhar a tela do celular**, which tries
  `Settings.ACTION_CAST_SETTINGS`, then vendor screens (Samsung Smart View, Xiaomi/MIUI wireless display, Huawei
  projection), then `ACTION_WIRELESS_SETTINGS` / `ACTION_DISPLAY_SETTINGS`. If none of those screens open, a short tip
  appears: *Puxe a barra de notificações e toque em Transmitir tela / Smart View*. YouTube channels still open in the
  YouTube app to cast from there. The player options list (MENU key) also has Transmitir. Unit-tested in `CastTest`.

## 1.2.3
- Five official YouTube channels, verified against the owner’s page and (where possible) the official site: **German Football (DFB)** (`@germanfootball/live`, Esportes Mundo), **Metrópoles Esportes** (`@metropolesesportes/streams`, Esportes Brasil), **NicaSports (Nicarágua)** (`@NicaSportsTV/live`), **TVMAX Panamá (TVN)** (`@TVMAXPANAMAYT/live`) and **IVC Networks (Venezuela)** (`@IVCNetworks/live`), the last three in Esportes Mundo. `youtube.m3u` now has **73** handles (9 YouTube + 19 Esportes Brasil + 18 Federações + 27 Esportes Mundo). Built-in starter list is still 36 official HLS channels. Do not use typo-squat handles `@metropoles`, `@TVMAX` (Norwegian MAX), `@ivc` or `@ivcnetwork`.

## 1.2.2
- **Independent user lists**: each list keeps its own fetch, parse, cache file and channel set. A stream URL that also appears in an earlier list is no longer dropped from later lists (Um / Dois / Três all stay populated even when they share addresses). “Todos os canais” keeps every copy and still shows the list name on the card. Duplicates are removed only inside a single list.
- Favorites, recents and parental locks are now keyed by list + URL (older entries stored as a bare URL still match).
- An empty or failed list shows **Não foi possível carregar: motivo** (or “Esta lista não tem canais.”) and **↻ Tentar de novo**. A populated list has **↻ Atualizar “Nome”** to reload just that list.
- Unit tests in `ListIndependenceTest` (overlapping and identical lists, M3U+Xtream-shaped mix, large lists, 1.1 `lists.json` without `type`).

## 1.2.1
- Home navigation: built-in groups stay top-level. Each **user-added list** is its own section titled with the name the user gave it (e.g. Um, Dois, Três), with that list’s groups nested under it — same group titles in two lists are no longer merged. Search results (and Todos/Favoritos/Recentes cards) show the list name. Verificar listas reports failures by those names. Existing `lists.json` is unchanged (no data loss on upgrade).
- Built-in YouTube list: LNF shown as **LNFTV (Liga Nacional de Futsal)** (`@LNFoficial`). Added official **Paolo Zerbi** (`@paolozerbi1121`) and **Be.Pi TV** (`@bepitv_/streams`; `@BEPITV` without the underscore is a different channel and is not used). Liga FUTVE was already in *Esportes Mundo*.
- **Verificar listas** (Listas screen, user-added M3U and Xtream only; built-in lists are never checked or deleted): fetch+parse (M3U) or `player_api.php` auth (Xtream), then sample up to 3 stream URLs. Status: `OK`, `Sem canais`, `Erro: …`, `X de 3 canais respondendo`. Checkboxes, **Excluir listas com erro** and **Excluir selecionadas**, always with a confirmation that lists the names. D-pad and large-text friendly. Classification is unit-tested in `ListCheckTest`.
