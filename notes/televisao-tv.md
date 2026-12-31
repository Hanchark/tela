# televisao.tv list review (21 Nov 2026, America/Sao_Paulo)

Read-only review of <https://televisao.tv/> for Tela. The app was not changed.
Official candidate URLs in `candidatos.m3u` come from each broadcaster's own
live page / official CDN, not from televisao.tv. They were verified the same
day with `tools/verify_streams.py` (master playlist → variant → media segment,
HTTP 200).

The site's `/iframes/` path is disallowed in robots.txt, so the generic HLS and
YouTube wrappers were not fetched. Player type was taken from the allowed
channel API (`/ajax.php?slug=…` and `data-current-iframe` on channel pages).
Custom players under `/iframe/` (singular, not disallowed) were sampled.

## 1. Overall verdict

**televisao.tv is an unofficial aggregator with a clear pirate / unauthorized
mix, not a source Tela should copy.**

It is a Cloudflare-fronted, AdSense-funded catalog of 371 Portuguese-language
"live TV" pages, launched under terms dated May 2026. The legal pages say the
site "organizes pages, categories, descriptions, links and players", is "not a
pay-TV operator, broadcaster, or official representative of all listed
channels", and "does not fully control" third-party streams. There is a DMCA
form (`legal@…` is mentioned; the address is obfuscated on the page). That is
the usual aggregator disclaimer.

What the catalog actually contains:

- Some real public, educational, legislative, religious and official-radio
  channels (a subset of what Tela 1.1 already has, plus a few genuine
  additions documented below).
- Brazilian commercial networks (SBT and many affiliates, Band, RedeTV!,
  Record News, a "TV Globo" entry) and Portuguese commercial / pay spin-offs
  (TVI, TVI Reality, TVI Ficção, TVI Internacional, TVI África, SIC, SIC Alta
  Definição, SIC Replay, CNN Portugal).
- A large **Filmes** category (52) and copyrighted kids brands (Peppa Pig,
  Bluey, Nickelodeon, Tom e Jerry, PJ Masks, Patrulha Canina, Power Rangers,
  My Little Pony, Miraculous, Chaves, etc.).
- FAST-like names (Rakuten TV, Vevo decades, Stingray Classica, Trace,
  The Country Network, MyTime, Grjngo, Sony One). These *might* exist as
  official free FAST services somewhere, but televisao.tv wrapping them is not
  proof of a public official HLS we can ship. Not verified, not added.

Classic Brazilian pay-TV brands such as SporTV, Premiere, Telecine and HBO
were **not** found by name in the 371-channel catalog. That does not make the
site legitimate; it still carries plenty of unofficial commercial and
copyrighted material.

The site must not be used as a built-in list, and its hidden stream URLs must
not be copied into Tela.

## 2. How the player works

Every channel page loads an iframe. Types observed on 21/11/2026:

| Player type | Count | What the page actually uses |
|---|---:|---|
| Site HLS wrapper `/iframes/hls-player.php?ch=<slug>` | 253 | Site-owned HTML5 HLS player. The real media URL is hidden behind this wrapper (`/iframes/` is robots-disallowed). Not inspected in bulk. |
| Site YouTube wrapper `/iframes/youtube_player.php?ch=<slug>` | 68 | Site-owned wrapper, **not** a direct `youtube.com/embed` on the channel page. Video IDs were not read from the disallowed wrapper. |
| Custom `/iframe/<name>.php` or `.html` (singular path) | 50 | Per-channel players. Several returned HTTP 404 when fetched (even with a `Referer` from the site). Two that loaded: **TV Globo** is only a placeholder button to `redeglobo.globo.com` (the placeholder text even says "player oficial da RTP" — a copy-paste error) and does not play a stream; **TVI** wraps a tokenized HLS URL scraped from TVI/IOL's official CDN. That is not a licensed embed — treat as unauthorized (class d). |

There is no public all-channels HTML page (tried `/todos-os-canais`, `/catalogo`, etc. — 404). The full catalog is in the sitemap (371 channel URLs) and in `https://televisao.tv/channels-data.php`. Category pages (`/canais-de-noticias`, `/canais-infantis`, …) match the homepage counts, which use multi-label tags (sum of category sizes is 441 because some channels are in more than one group). Unique channels: **371**.

Homepage category counts (multi-label): Notícias 34, Entretenimento 54, Filmes 52, Música 49, Esporte 6, Infantil 36, Cultura 25, Regionais 76, Católicos 14, Evangélica 48, Portugal 33, Moçambique 7, Angola 7.

## 3. Classification counts

Because the 253 HLS media hosts were not scraped, classes (a)/(b)/(d) for those
rows are based on the channel's identity and on official-site checks, not on
televisao.tv's hidden URL. Counts are therefore **approximate** and conservative.

| Class | Meaning | Approx. count | Notes |
|---|---|---:|---|
| (a) Official broadcaster host | Stream the broadcaster itself publishes on its site/CDN | A small minority of the 371 | Includes channels Tela already has (Canal Gov, TV Cultura, TV Câmara, TV ALMT, TV Evangelizar, RTP3/África, …) plus the 7 new verified candidates in `candidatos.m3u`. televisao.tv may be pointing at the same official URL, a YouTube wrapper, or something else — we did not trust their wrapper. |
| (b) Official free FAST platform | Pluto / Samsung TV Plus / Rakuten / Vevo / Stingray-style, only if the platform itself serves them publicly | Unverified (on the order of 15–25 names) | Rakuten TV Português/Family, Vevo 70s/80s/90s/2k, Stingray Classica, Trace Brasil/Latina/Urban, The Country Network, MyTime, Grjngo, some Sony One names. **Not verified on the official FAST sites. Do not add from this catalog.** |
| (c) YouTube embed of an official (or plausibly official) channel | Site YouTube wrapper around a public live | ~20–30 of the 68 YouTube wrappers | See section 6. Still a wrapper, not a direct official embed. Useful only if Tela later adds a YouTube group that opens the official YouTube player / app. |
| (d) Unofficial re-host / pirate / unknown | Pay or commercial live feeds, scraped tokens, copyrighted kids/movies, or opaque HLS | The majority | See section 7. Includes TVI (scraped official token), Record News, SIC pay spin-offs, almost the entire Filmes category, and most copyrighted kids titles. Many of the 253 opaque HLS wrappers fall here or are unproven. |

Primary-category breakdown of the 371 unique channels (first category only): regional 65, filmes 51, music 44, entertainment 38, kids 35, portugal 33, evangelical 31, news 25, culture 18, catholic 14, mozambique 7, angola 7, sport 3.

## 4. Overlap with Tela 1.1

Present on televisao.tv and already in Tela's starter list (player type on the site may differ from Tela's official HLS):

- TV Brasil (site: YouTube wrapper; Tela already has official EBC HLS)
- Canal Gov (HLS wrapper)
- TV Cultura (HLS wrapper)
- TV Câmara (HLS wrapper)
- TV Assembléia MT (HLS wrapper)
- TV Evangelizar (HLS wrapper)
- TV Pai Eterno (site: YouTube wrapper; Tela already has official HLS)
- RTP Notícias / RTP3 (HLS wrapper)
- RTP África (HLS wrapper)
- BandNews FM (custom iframe; Tela already has official StreamTheWorld HLS)

TV Aldeia, TV Alese, the EBC radios, Rádio Câmara, Rádio Senado, Cultura FM,
Antena 1/2, DW English and RTP Internacional were **not** seen as distinct
entries in this catalog (some radios may be missing; RTP Internacional is not
listed under that name).

## 5. Previously unreachable official channels

| Channel | On televisao.tv? | Official check on 21/11/2026 | Result for Tela |
|---|---|---|---|
| **TVE RS** | Yes, HLS wrapper | Official site `tve.com.br` publishes the PROCERGS player `https://streaming.procergs.com.br/tve/`, which uses `https://streaming.procergs.com.br/tve/stve/playlist.m3u8` (HTTPS port 443). The homepage also mentions `:8443`, which still TLS-fails from this box, as did the old `:1935` URL. **Port 443 verified to a media segment.** | **Add candidate** |
| **TV Novo Tempo** | Yes, YouTube wrapper (plus "Novo Tempo Portugal", also YouTube) | Official NTPlay page `https://ntplay.com/pt/aovivo` publishes `https://streamtv.novotempo.com/CDN-TV-PT/smil:tvnovotempo.smil/playlist.m3u8`. **Verified to a media segment.** The same official site also lists many Rádio Novo Tempo city streams on `stream.live.novotempo.com`; that host TLS-failed from this box, so radios were not added. Official YouTube live also exists (`hobWN6a9_J0` on the broadcaster's YouTube). | **Add TV candidate** |
| **TV Senado** | Yes, YouTube wrapper | Official page `https://www12.senado.leg.br/tv` embeds YouTube (`TVSenadoOficial`, embed id `rmxbTYoopV8`). A previously circulated `videos.senado.leg.br` HLS URL TLS-failed from this box. No verified official HLS. | YouTube group only, for now |
| **TV Justiça** | Yes, YouTube wrapper | `tvjustica.jus.br` returned HTTP 403 from this box (same class of geo/WAF issue as before). No official HLS confirmed. | Still blocked from here; YouTube group possible |
| **Rádio USP** | **Not in the catalog** | Not re-tested as a new official URL this pass. | Still not a candidate from this site |

## 6. Notable YouTube-only (or YouTube-on-the-official-site) channels

These are the names worth considering **if** Jairo later wants a Tela "Ao vivo no YouTube" group that opens the official YouTube player/app — not as scraped video IDs inside Tela.

**Strong / previously discussed official lives:**

- Rede Vida, TV Aparecida, TV Pai Eterno (Tela already has official HLS for Pai Eterno)
- TV Canção Nova — listed with a custom `/iframe/` (that file 404'd from here); historically official YouTube
- Jovem Pan News
- TV Senado, TV Justiça
- TV Novo Tempo and Novo Tempo Portugal (TV now also has a verified official HLS, above)
- Rede Minas — official `redeminas.tv/aovivo` itself embeds YouTube channel `UCXV8LznurdAhfXk660O27uA` (and MinasPlay)
- TV Brasil and TV Brasil Internacional (Tela already has official EBC HLS for TV Brasil)
- Euronews Português
- Super Rádio Tupi, Rádio Gaúcha (site uses YouTube wrappers; confirm official channel before adding)

**Brazilian commercial networks with known official YouTube 24h lives** (policy call, not a Tela built-in HLS): SBT, SBT News, several SBT affiliates, Band, RedeTV!.

**Opinion / digital news YouTube** (usually official channels, not linear TV): Folha Política, Revista Oeste TV, TV Fórum, TV 247, Instituto Conhecimento Liberta (custom iframe), NC News, CNN Brasil Money.

**Do not use for a YouTube group:** the copyrighted kids/cartoon titles (Peppa Pig, Bluey, Tom e Jerry, PJ Masks, Patrulha Canina, Power Rangers, My Little Pony, Miraculous, Nickelodeon, Pica-Pau, Mr. Bean, Numberblocks, and similar), A Fazenda if it is not the rights holder's official live, and music/kids compilation channels of unclear rights (LooLoo Kids, Wolfoo, etc.).

## 7. Pirate / should be avoided (examples only, no URLs)

Do not copy these into Tela, even if a wrapper happens to work:

- **Brazilian commercial TV:** TV Globo (entry exists; current iframe is a dead placeholder), SBT and affiliates (SBT Rio, SBT RP, SBT Brasília, SCC SBT, Difusora SBT, TV Aratu SBT, TV Ponta Verde SBT, TH+ SBT Vale, …), Band, RedeTV!, Record News and Record News Maranhão.
- **Portuguese commercial / pay spin-offs:** TVI and TVI Reality / Ficção / Internacional / África (TVI's player used a scraped official auth token), SIC, SIC Alta Definição, SIC Replay, CNN Portugal.
- **Copyrighted kids / animation:** Peppa Pig, Bluey, Nickelodeon, Tom e Jerry, PJ Masks, Patrulha Canina, Power Rangers, My Little Pony, Miraculous, Pica-Pau, Polly Pocket, Mr. Bean, Chaves, Numberblocks, and most of the rest of the 36-title Infantil list that is not an official Brazilian educational/religious kids channel (e.g. 3 Palavrinhas may be official YT, still a policy call).
- **Movie / series packs:** almost all of Filmes (Sony One Cinema, Z Nation, Miami Vice, "Filmes Online", Classique, R Ação/Cinema/Comédia/Crime/Romance, Rede Novelas, Doramas TV, etc.).
- **Other likely unofficial:** "All Sports", "Michael Jackson: The Station", "Pablo", and similar artist or generic sports/movie brands.

## 8. Official candidates verified for Tela (not already in 1.1)

See `candidatos.m3u`. All seven passed `verify_streams.py` down to a media segment on 21/11/2026:

| Name | Tela group | Stream host | Official page |
|---|---|---|---|
| TVE RS | Públicas | `streaming.procergs.com.br` | https://tve.com.br/inicial (player: https://streaming.procergs.com.br/tve/) |
| Canal Educação | Educativas | `canaleducacao-stream.ebc.com.br` | https://canaleducacao.ebc.com.br/ao-vivo |
| Canal Rural | Notícias | `isaocorp.cloudecast.com` (URL published on the official live page) | https://www.canalrural.com.br/ao-vivo/ |
| TV Novo Tempo | Religiosas | `streamtv.novotempo.com` | https://ntplay.com/pt/aovivo |
| RTP1 | Internacionais | `streaming-live.rtp.pt` | https://www.rtp.pt/play/direto/rtp1 |
| RTP Açores | Internacionais | `streaming-live.rtp.pt` | https://www.rtp.pt/play/direto/rtpacores |
| RTP Madeira | Internacionais | `streaming-live.rtp.pt` | https://www.rtp.pt/play/direto/rtpmadeira |

Investigated but **not** added: RTP2 and RTP Memória (official pages exist; CDN returned HTTP 204 / empty from this box — likely Portugal geo-block); Rádio Novo Tempo (official URL, TLS fail here); Sesc TV (official Spalla web player only, no standalone HLS); Canal Futura (Globoplay only); Canal Saúde (official WebTV on `canalsaude.fiocruz.br` / EiTV Cloud, no public m3u8 found); ARTV Canal Parlamento (official site `canal.parlamento.pt` had an expired TLS cert and no stream URL in the HTML); Rede Minas (YouTube / MinasPlay, no confirmed public HLS); TV Cultura do Pará and Rio TV Câmara (official sites TLS-failed from this box).

## 9. Recommendation

Do not import the televisao.tv list. If Jairo wants more built-in channels, add only the seven verified official URLs in `candidatos.m3u` (after a phone/TV check). The YouTube group can wait for his decision; if it happens, use official YouTube channels/app handoff, never extracted YouTube media.

## 10. Inventory (name, slug, categories, player type)

Player type is what televisao.tv uses, not the official source. Iframe paths are the site's wrapper path only (no media URLs).

| Name | Slug | Categories | Player | Site iframe path |
|---|---|---|---|---|
| Fé TV | fe-tv | angola,evangelical | custom_iframe | `/iframe/fe-tv.html` |
| KKTV Angola | kktv-angola | angola,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=kktv-angola` |
| MIF Angola | mif-angola | angola,evangelical | custom_iframe | `/iframe/mif-angola.php` |
| Muzangala TV | muzangala-tv | angola,music | hls_wrapper | `/iframes/hls-player.php?ch=muzangala-tv` |
| TPA 1 | tpa-1 | angola,entertainment | custom_iframe | `/iframe/tpa-1.php` |
| TPA Notícias | tpa-noticias | angola,news | custom_iframe | `/iframe/tpa-noticias.php` |
| TV Zimbo | tv-zimbo | angola,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tv-zimbo` |
| CATÓLICA TV | catolica-tv | catholic | hls_wrapper | `/iframes/hls-player.php?ch=catolica-tv` |
| Paróquia São João Batista | paroquia-sao-joao-batista | catholic | hls_wrapper | `/iframes/hls-player.php?ch=paroquia-sao-joao-batista` |
| REDEVIDA | redevida | catholic | youtube_wrapper | `/iframes/youtube_player.php?ch=redevida` |
| REDEVIDA Mais | redevida-mais | catholic | custom_iframe | `/iframe/redevida-mais.html` |
| REDEVIDA de Educação | redevida-de-educacao | catholic,culture | custom_iframe | `/iframe/redevida-de-educacao.html` |
| Rede Século 21 | rede-seculo-21 | catholic | hls_wrapper | `/iframes/hls-player.php?ch=rede-seculo-21` |
| Santa Cruz Web TV | santa-cruz-web-tv | catholic | hls_wrapper | `/iframes/hls-player.php?ch=santa-cruz-web-tv` |
| TV Aparecida | tv-aparecida | catholic | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-aparecida` |
| TV Canção Nova | tv-cancao-nova | catholic | custom_iframe | `/iframe/tv-cancao-nova.php` |
| TV Evangelizar | tv-evangelizar | catholic | hls_wrapper | `/iframes/hls-player.php?ch=tv-evangelizar` |
| TV Horizonte | tv-horizonte | catholic | hls_wrapper | `/iframes/hls-player.php?ch=tv-horizonte` |
| TV Novo Milênio | tv-novo-milenio | catholic | hls_wrapper | `/iframes/hls-player.php?ch=tv-novo-milenio` |
| TV Pai Eterno | tv-pai-eterno | catholic | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-pai-eterno` |
| TV Vianney | tv-vianney | catholic | hls_wrapper | `/iframes/hls-player.php?ch=tv-vianney` |
| 40 Graus TV | 40-graus-tv | culture | hls_wrapper | `/iframes/hls-player.php?ch=40-graus-tv` |
| Agrobrasil | agrobrasil | culture | custom_iframe | `/iframe/agrobrasil.html` |
| Boa Vontade TV | boa-vontade-tv | culture | youtube_wrapper | `/iframes/youtube_player.php?ch=boa-vontade-tv` |
| COM Brasil | com-brasil | culture | hls_wrapper | `/iframes/hls-player.php?ch=com-brasil` |
| Canal Educação | canal-educacao | culture | hls_wrapper | `/iframes/hls-player.php?ch=canal-educacao` |
| Canal Futura | canal-futura | culture | hls_wrapper | `/iframes/hls-player.php?ch=canal-futura` |
| Canal Saúde | canal-saude | culture | hls_wrapper | `/iframes/hls-player.php?ch=canal-saude` |
| Instituto Conhecimento Liberta | instituto-conhecimento-liberta | culture | custom_iframe | `/iframe/instituto-conhecimento-liberta.php` |
| Nature Time Brasil | nature-time-brasil | culture | hls_wrapper | `/iframes/hls-player.php?ch=nature-time-brasil` |
| PVL | pvl | culture | youtube_wrapper | `/iframes/youtube_player.php?ch=pvl` |
| Rede Minas | rede-minas | culture | hls_wrapper | `/iframes/hls-player.php?ch=rede-minas` |
| Sesc TV | secs-tv | culture | custom_iframe | `/iframe/secs-tv.html` |
| Sophia TV | sophia-tv | culture | hls_wrapper | `/iframes/hls-player.php?ch=sophia-tv` |
| TV Brasil | tv-brasil | culture | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-brasil` |
| TV Brasil Internacional | tv-brasil-internacional | culture | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-brasil-internacional` |
| TV Central do Brasil | tv-central-do-brasil | culture | hls_wrapper | `/iframes/hls-player.php?ch=tv-central-do-brasil` |
| TV Cultura | tv-cultura | culture | hls_wrapper | `/iframes/hls-player.php?ch=tv-cultura` |
| TVE RS | tve-rs | culture | hls_wrapper | `/iframes/hls-player.php?ch=tve-rs` |
| +MaisUm | maisum | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=maisum` |
| 1001 Noites | 1001-noites | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=1001-noites` |
| A Fazenda | a-fazenda | entertainment | youtube_wrapper | `/iframes/youtube_player.php?ch=a-fazenda` |
| Anime TV | anime-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=anime-tv` |
| Band | band | entertainment | youtube_wrapper | `/iframes/youtube_player.php?ch=band` |
| Brazi TV | brazi-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=brazi-tv` |
| Chaves | chaves | entertainment | custom_iframe | `/iframe/chaves.html` |
| Clouding TV | clouding-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=clouding-tv` |
| Demais TV | demais-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=demais-tv` |
| DiaTV | diatv | entertainment | custom_iframe | `/iframe/diatv.html` |
| Esquece Isso! | esquece-isso | entertainment | youtube_wrapper | `/iframes/youtube_player.php?ch=esquece-isso` |
| Geekdot | geekdot | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=geekdot` |
| Hardcore Pawn | hardcore-pawn | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=hardcore-pawn` |
| Loading | loading | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=loading` |
| MBC | mbc | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=mbc` |
| Master TV | master-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=master-tv` |
| Nacional Mais | nacional-mais | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=nacional-mais` |
| Otaku Sign TV | otaku-sign-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=otaku-sign-tv` |
| Rede Brasil | rede-brasil | entertainment | youtube_wrapper | `/iframes/youtube_player.php?ch=rede-brasil` |
| Rede CNT | rede-cnt | entertainment | custom_iframe | `/iframe/rede-cnt.html` |
| Rede NGT | rede-ngt | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=rede-ngt` |
| Rede Premium TV | rede-premium-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=rede-premium-tv` |
| RedeTV! | redetv | entertainment | youtube_wrapper | `/iframes/youtube_player.php?ch=redetv` |
| SBT | sbt | entertainment | youtube_wrapper | `/iframes/youtube_player.php?ch=sbt` |
| Seven TV | seven-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=seven-tv` |
| Sony One Shark Tank Brasil | sony-one-shark-tank-brasil | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=sony-one-shark-tank-brasil` |
| TV CAR | tv-car | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tv-car` |
| TV Clic Brasil | tv-clic-brasil | entertainment | custom_iframe | `/iframe/tv-clic-brasil.php` |
| TV DO CARRO | tv-do-carro | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tv-do-carro` |
| TV Gazeta | tv-gazeta | entertainment | custom_iframe | `/iframe/tv-gazeta.php` |
| TV Globo | tv-globo | entertainment | custom_iframe | `/iframe/tv-globo.html` |
| TV MAX | tv-max | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tv-max` |
| TV Mais Brasil | tv-mais-brasil | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tv-mais-brasil` |
| TV Recordações Web CE | tv-recordacoes-web-ce | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tv-recordacoes-web-ce` |
| TVBC | tvbc | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tvbc` |
| UMA TV | uma-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=uma-tv` |
| VRT Channel | vrt-channel | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=vrt-channel` |
| Wording TV | wording-tv | entertainment | hls_wrapper | `/iframes/hls-player.php?ch=wording-tv` |
| Boas Novas | boas-novas | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=boas-novas` |
| Fonte TV | fonte-tv | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=fonte-tv` |
| Gospel Music | gospel-music | evangelical,music | hls_wrapper | `/iframes/hls-player.php?ch=gospel-music` |
| IPP TV | ipp-tv | evangelical | custom_iframe | `/iframe/ipp-tv.html` |
| IURDTV | iurdtv | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=iurdtv` |
| Igreja Mundial do Poder de Deus | igreja-mundial-do-poder-de-deus | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=igreja-mundial-do-poder-de-deus` |
| Plenitude TV | plenitude-tv | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=plenitude-tv` |
| RIT TV | rit-tv | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=rit-tv` |
| Rede Alfa | rede-alfa | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=rede-alfa` |
| Rede Brasil de Comunicação | rede-brasil-de-comunicacao | evangelical | custom_iframe | `/iframe/rede-brasil-de-comunicacao.html` |
| Rede Mais Família | rede-mais-familia | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=rede-mais-familia` |
| Rede Super | rede-super | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=rede-super` |
| Rede Universo TV | rede-universo-tv | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=rede-universo-tv` |
| Rádio Fonte Viva Gospel | radio-fonte-viva-gospel | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=radio-fonte-viva-gospel` |
| Rádio Rede Brasil | radio-rede-brasil | evangelical | youtube_wrapper | `/iframes/youtube_player.php?ch=radio-rede-brasil` |
| Semear TV | semear-tv | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=semear-tv` |
| Show da Fé | show-da-fe | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=show-da-fe` |
| Som Que Alimenta | som-que-alimenta | evangelical,music | youtube_wrapper | `/iframes/youtube_player.php?ch=som-que-alimenta` |
| TV Adorador Gospel | tv-adorador-gospel | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-adorador-gospel` |
| TV Adorando Jesus | tv-adorando-jesus | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-adorando-jesus` |
| TV Feliz | tv-feliz | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-feliz` |
| TV Maanaim | tv-maanaim | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-maanaim` |
| TV Maná Brasil | tv-mana-brasil | evangelical | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-mana-brasil` |
| TV Novo Tempo | tv-novo-tempo | evangelical | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-novo-tempo` |
| TV Reconcavo | tv-reconcavo | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-reconcavo` |
| TV Rede Gospel | tv-rede-gospel | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-rede-gospel` |
| TV Sepiol | tv-sepiol | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-sepiol` |
| TV Sonora | tv-sonora | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-sonora` |
| TV Templo | tv-templo | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-templo` |
| TV Universal | tv-universal | evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-universal` |
| UMADECOP | umadecop | evangelical | custom_iframe | `/iframe/umadecop.html` |
| AWTV | awtv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=awtv` |
| CHANNEL 1 | channel-1 | filmes | hls_wrapper | `/iframes/hls-player.php?ch=channel-1` |
| CINE CATÁSTROFE | cine-catastrofe | filmes | hls_wrapper | `/iframes/hls-player.php?ch=cine-catastrofe` |
| Caravana Play | caravana-play | filmes | hls_wrapper | `/iframes/hls-player.php?ch=caravana-play` |
| Christmas TV | christmas-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=christmas-tv` |
| Cindie TV | cindie-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=cindie-tv` |
| Cine Brasil | cine-brasil | filmes | hls_wrapper | `/iframes/hls-player.php?ch=cine-brasil` |
| CinePIX TV | cinepix-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=cinepix-tv` |
| Classique TV | classique-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=classique-tv` |
| Classique Western | classique-western | filmes | hls_wrapper | `/iframes/hls-player.php?ch=classique-western` |
| Comedy Club | comedy-club | filmes | hls_wrapper | `/iframes/hls-player.php?ch=comedy-club` |
| Crime e Investigação | crime-e-investigacao | filmes | hls_wrapper | `/iframes/hls-player.php?ch=crime-e-investigacao` |
| Doramas TV | doramas-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=doramas-tv` |
| Filmelier TV | filmelier-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=filmelier-tv` |
| Filmes Online | filmes-online | filmes | hls_wrapper | `/iframes/hls-player.php?ch=filmes-online` |
| GLN TV | gln-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=gln-tv` |
| Gospel Movie TV | gospel-movie-tv | filmes,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=gospel-movie-tv` |
| Grjngo | grjngo | filmes | hls_wrapper | `/iframes/hls-player.php?ch=grjngo` |
| Lucas TV | lucas-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=lucas-tv` |
| MEGA ONE TV | mega-one-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=mega-one-tv` |
| MIAMI VICE | miami-vice | filmes | hls_wrapper | `/iframes/hls-player.php?ch=miami-vice` |
| MyTime | mytime | filmes | hls_wrapper | `/iframes/hls-player.php?ch=mytime` |
| OS DETETIVES | os-detetives | filmes | hls_wrapper | `/iframes/hls-player.php?ch=os-detetives` |
| R Ação | r-acao | filmes | hls_wrapper | `/iframes/hls-player.php?ch=r-acao` |
| R Cinema | r-cinema | filmes | hls_wrapper | `/iframes/hls-player.php?ch=r-cinema` |
| R Comédia | r-comedia | filmes | hls_wrapper | `/iframes/hls-player.php?ch=r-comedia` |
| R Crime | r-crime | filmes | hls_wrapper | `/iframes/hls-player.php?ch=r-crime` |
| R Família | r-familia | filmes | hls_wrapper | `/iframes/hls-player.php?ch=r-familia` |
| R Romance | r-romance | filmes | hls_wrapper | `/iframes/hls-player.php?ch=r-romance` |
| Rakuten TV Family | rakuten-tv-family | filmes | hls_wrapper | `/iframes/hls-player.php?ch=rakuten-tv-family` |
| Rakuten TV Português | rakuten-tv-portugues | filmes | hls_wrapper | `/iframes/hls-player.php?ch=rakuten-tv-portugues` |
| Rede Novelas | rede-novelas | filmes | hls_wrapper | `/iframes/hls-player.php?ch=rede-novelas` |
| Reviva TV | reviva-tv | filmes | hls_wrapper | `/iframes/hls-player.php?ch=reviva-tv` |
| SBC | sbc | filmes | hls_wrapper | `/iframes/hls-player.php?ch=sbc` |
| SBC Pipoca | sbc-pipoca | filmes | hls_wrapper | `/iframes/hls-player.php?ch=sbc-pipoca` |
| SBC Studios | sbc-studios | filmes | hls_wrapper | `/iframes/hls-player.php?ch=sbc-studios` |
| Sessão Trash | sessao-trash | filmes | hls_wrapper | `/iframes/hls-player.php?ch=sessao-trash` |
| Sony One Cinema | sony-one-cinema | filmes | hls_wrapper | `/iframes/hls-player.php?ch=sony-one-cinema` |
| Sony One Emoções | sony-one-emocoes | filmes | hls_wrapper | `/iframes/hls-player.php?ch=sony-one-emocoes` |
| Séries Classic | series-classic | filmes | hls_wrapper | `/iframes/hls-player.php?ch=series-classic` |
| TV Channel Network | tv-channel-network | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tv-channel-network` |
| TV Clássicos do Cinema | tv-classicos-do-cinema | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tv-classicos-do-cinema` |
| TV DIFUSÃO | tv-difusao | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tv-difusao` |
| TV ExpllosãoFM | tv-expllosaofm | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tv-expllosaofm` |
| TV MZ | tv-mz | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tv-mz` |
| TV Miura | tv-miura | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tv-miura` |
| TV Sonata | tv-sonata | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tv-sonata` |
| TVCEI | tvcei | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tvcei` |
| TVNA Filmes | tvna-filmes | filmes | hls_wrapper | `/iframes/hls-player.php?ch=tvna-filmes` |
| Web TV Cine | web-tv-cine | filmes | hls_wrapper | `/iframes/hls-player.php?ch=web-tv-cine` |
| Z Nation | z-nation | filmes | hls_wrapper | `/iframes/hls-player.php?ch=z-nation` |
| 3 Palavrinhas | 3-palavrinhas | kids,evangelical | youtube_wrapper | `/iframes/youtube_player.php?ch=3-palavrinhas` |
| A Bruxinha Tatty | a-bruxinha-tatty | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=a-bruxinha-tatty` |
| Bluey | bluey | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=bluey` |
| Booba | booba | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=booba` |
| Desenhos de Carros | desenhos-animados-de-carros | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=desenhos-animados-de-carros` |
| Detetive Labrador | detetive-labrador | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=detetive-labrador` |
| Família de Gatos | familia-dos-gatos | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=familia-dos-gatos` |
| Giramille | giramille | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=giramille` |
| Gospel Cartoon | gospel-cartoon | kids,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=gospel-cartoon` |
| Hophop a coruja | hophop-a-coruja | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=hophop-a-coruja` |
| Jetsons TV | jetsons-tv | kids | hls_wrapper | `/iframes/hls-player.php?ch=jetsons-tv` |
| LooLoo Kids | looloo-kids | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=looloo-kids` |
| Léo o caminhão | leo-o-caminhao | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=leo-o-caminhao` |
| MI TV | mi-tv | kids,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=mi-tv` |
| Miraculous | miraculous | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=miraculous` |
| Mr. Bean | mr-bean | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=mr-bean` |
| My Little Pony em Português | my-little-pony-em-portugues | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=my-little-pony-em-portugues` |
| Nickelodeon | nickelodeon | kids | custom_iframe | `/iframe/nickelodeon.html` |
| Numberblocks | numberblocks | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=numberblocks` |
| Om Nom | om-nom | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=om-nom` |
| PJ Masks | pj-masks | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=pj-masks` |
| Patrulha Canina | patrulha-canina | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=patrulha-canina` |
| Peppa Pig | peppa-pig | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=peppa-pig` |
| Pica Pau | pica-pau | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=pica-pau` |
| Pocoyo | pocoyo | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=pocoyo` |
| Polly Pocket | polly-pocket | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=polly-pocket` |
| Power Rangers | power-rangers | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=power-rangers` |
| Retro Cartoon | retro-cartoon | kids | hls_wrapper | `/iframes/hls-player.php?ch=retro-cartoon` |
| SBC Kids | sbc-kids | kids | hls_wrapper | `/iframes/hls-player.php?ch=sbc-kids` |
| Simon Super Coelho | simon-super-coelho | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=simon-super-coelho` |
| TaDaBoom | tadaboom | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=tadaboom` |
| Tom e Jerry | tom-e-jerry | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=tom-e-jerry` |
| Toon Goggles | toon-goggles | kids | hls_wrapper | `/iframes/hls-player.php?ch=toon-goggles` |
| Wolfoo | wolfoo | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=wolfoo` |
| YoNeo | yoneo | kids | youtube_wrapper | `/iframes/youtube_player.php?ch=yoneo` |
| ANSTV Moçambique | anstv-mazambique | mozambique,culture | custom_iframe | `/iframe/anstv-mazambique.html` |
| MBC TV MOZAMBIQUE | mbc-tv-mazambique | mozambique,news | custom_iframe | `/iframe/mbc-tv-mazambique.php` |
| MIRAMAR | miramar | mozambique,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=miramar` |
| TV Maná Moçambique | tv-mana-mocambique | mozambique,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-mana-mocambique` |
| TV Sucesso | tv-sucesso | mozambique,entertainment | custom_iframe | `/iframe/tv-sucesso.html` |
| TVM | tvm | mozambique,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tvm` |
| TVM Internacional | tvm-internacional | mozambique,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=tvm-internacional` |
| 89 A Rádio Rock | 89-a-radio-rock | music | custom_iframe | `/iframe/89-a-radio-rock.php` |
| AGITOMAX | agitomax | music | hls_wrapper | `/iframes/hls-player.php?ch=agitomax` |
| ALL THE K-POP | all-the-kpop | music | youtube_wrapper | `/iframes/youtube_player.php?ch=all-the-kpop` |
| Afrobeats TV | afrobeats-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=afrobeats-tv` |
| Alpha FM | alpha-fm | music | custom_iframe | `/iframe/alpha-fm.php` |
| Brit Asia TV | brit-asia-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=brit-asia-tv` |
| DBM TV | dbm-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=dbm-tv` |
| Deluxe Music | deluxe-music | music | hls_wrapper | `/iframes/hls-player.php?ch=deluxe-music` |
| Kiss TV | kiss-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=kiss-tv` |
| Kpop TV Play | kpop-tv-play | music | hls_wrapper | `/iframes/hls-player.php?ch=kpop-tv-play` |
| KroneHit TV | kronehit-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=kronehit-tv` |
| Michael Jackson: The Station | michael-jackson-the-station | music | custom_iframe | `/iframe/michael-jackson-the-station.html` |
| Music TOP | music-top | music | hls_wrapper | `/iframes/hls-player.php?ch=music-top` |
| Pablo | pablo | music | custom_iframe | `/iframe/pablo.html` |
| Planeta TV | planeta-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=planeta-tv` |
| ROCK TV | rock-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=rock-tv` |
| RadioU TV | radiou-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=radiou-tv` |
| Rede Blitz | rede-blitz | music | hls_wrapper | `/iframes/hls-player.php?ch=rede-blitz` |
| Retro Music Television | retro-music-television | music | hls_wrapper | `/iframes/hls-player.php?ch=retro-music-television` |
| Retro Plus TV | retro-plus-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=retro-plus-tv` |
| Rádio Liberal | radio-liberal | music | hls_wrapper | `/iframes/hls-player.php?ch=radio-liberal` |
| Stingray Classica | stingray-classica | music | hls_wrapper | `/iframes/hls-player.php?ch=stingray-classica` |
| THE K-POP | the-k-pop | music | youtube_wrapper | `/iframes/youtube_player.php?ch=the-k-pop` |
| TV 100% CAIPIRA | tv-100-caipira | music | hls_wrapper | `/iframes/hls-player.php?ch=tv-100-caipira` |
| TV 538 | tv-538 | music | hls_wrapper | `/iframes/hls-player.php?ch=tv-538` |
| TV Café Viola | tv-cafe | music | hls_wrapper | `/iframes/hls-player.php?ch=tv-cafe` |
| TV Litoral Leste | tv-litoral-leste | music,regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-litoral-leste` |
| TV Rock Brasil | tv-rock-brasil | music | hls_wrapper | `/iframes/hls-player.php?ch=tv-rock-brasil` |
| That's 70s | thats-70s | music | hls_wrapper | `/iframes/hls-player.php?ch=thats-70s` |
| That's 80s | thats-80s | music | hls_wrapper | `/iframes/hls-player.php?ch=thats-80s` |
| That's 90s00s | thats-90s00s | music | hls_wrapper | `/iframes/hls-player.php?ch=thats-90s00s` |
| That's Rock | thats-rock | music | hls_wrapper | `/iframes/hls-player.php?ch=thats-rock` |
| The Country Network | the-country-network | music | hls_wrapper | `/iframes/hls-player.php?ch=the-country-network` |
| Toca Tudo TV | toca-tudo-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=toca-tudo-tv` |
| Top Latino TV | top-latino-tv | music | custom_iframe | `/iframe/top-latino-tv.php` |
| Top TV | top-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=top-tv` |
| Trace Brasil | trace-brasil | music | hls_wrapper | `/iframes/hls-player.php?ch=trace-brasil` |
| Trace Latina | trace-latina | music | hls_wrapper | `/iframes/hls-player.php?ch=trace-latina` |
| Trace Urban | trace-urban | music | hls_wrapper | `/iframes/hls-player.php?ch=trace-urban` |
| Vevo '70s | vevo-70s | music | hls_wrapper | `/iframes/hls-player.php?ch=vevo-70s` |
| Vevo '80s | vevo-80s | music | hls_wrapper | `/iframes/hls-player.php?ch=vevo-80s` |
| Vevo '90s | vevo-90s | music | hls_wrapper | `/iframes/hls-player.php?ch=vevo-90s` |
| Vevo 2K | vevo-2k | music | hls_wrapper | `/iframes/hls-player.php?ch=vevo-2k` |
| m2o TV | m2o-tv | music | hls_wrapper | `/iframes/hls-player.php?ch=m2o-tv` |
| BM&C NEWS | bmcnews | news | custom_iframe | `/iframe/bmcnews.html` |
| BandNews FM | band-news-fm | news | custom_iframe | `/iframe/band-news-fm.html` |
| CNN BRASIL | cnn-brasil | news | custom_iframe | `/iframe/cnn-brasil.php` |
| CNN Brasil Money | cnn-brasil-money | news | youtube_wrapper | `/iframes/youtube_player.php?ch=cnn-brasil-money` |
| CNT Multi | cnt-multi | news | custom_iframe | `/iframe/cnt-multi.html` |
| Canal Gov | canal-gov | news | hls_wrapper | `/iframes/hls-player.php?ch=canal-gov` |
| Canal Rural | canal-rural | news | hls_wrapper | `/iframes/hls-player.php?ch=canal-rural` |
| Euronews Português | euronews-portugues | news | youtube_wrapper | `/iframes/youtube_player.php?ch=euronews-portugues` |
| Folha Política | folha-politica | news | youtube_wrapper | `/iframes/youtube_player.php?ch=folha-politica` |
| Jovem Pan News | jovem-pan-news | news | youtube_wrapper | `/iframes/youtube_player.php?ch=jovem-pan-news` |
| NC News | nc-news | news | youtube_wrapper | `/iframes/youtube_player.php?ch=nc-news` |
| Record News | record-news | news | hls_wrapper | `/iframes/hls-player.php?ch=record-news` |
| Record News Maranhão | record-news-maranhao | news,regional | hls_wrapper | `/iframes/hls-player.php?ch=record-news-maranhao` |
| Revista Oeste TV | revista-oeste-tv | news | youtube_wrapper | `/iframes/youtube_player.php?ch=revista-oeste-tv` |
| Rádio Gaúcha | radio-gaucha | news,regional,sport | youtube_wrapper | `/iframes/youtube_player.php?ch=radio-gaucha` |
| SBT News | sbt-news | news | youtube_wrapper | `/iframes/youtube_player.php?ch=sbt-news` |
| Super Rádio Tupi | super-radio-tupi | news,regional,sport | youtube_wrapper | `/iframes/youtube_player.php?ch=super-radio-tupi` |
| TV 247 | tv-247 | news | custom_iframe | `/iframe/tv-247.php` |
| TV Câmara | tv-camara | news | hls_wrapper | `/iframes/hls-player.php?ch=tv-camara` |
| TV Fórum | tv-forum | news | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-forum` |
| TV Justiça | tv-justica | news | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-justica` |
| TV O POVO | tv-o-povo | news,regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-o-povo` |
| TV Senado | tv-senado | news | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-senado` |
| Terraviva | terraviva | news | custom_iframe | `/iframe/terraviva.php` |
| Times Brasil | times-brasil | news | custom_iframe | `/iframe/times-brasil.php` |
| ADB TV | adb-tv | portugal,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=adb-tv` |
| ARTV Canal Parlamento | artv-canal-parlamento | portugal,news | hls_wrapper | `/iframes/hls-player.php?ch=artv-canal-parlamento` |
| CNN Portugal | cnn-portugal | portugal,news | custom_iframe | `/iframe/cnn-portugal.php` |
| Conta Lá | conta-la | portugal,regional,news | youtube_wrapper | `/iframes/youtube_player.php?ch=conta-la` |
| Fama TV | fama-tv | portugal,regional | hls_wrapper | `/iframes/hls-player.php?ch=fama-tv` |
| Igreja Online | igreja-online | portugal,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=igreja-online` |
| Kuriakos Cine | kuriakos-cine | portugal,filmes,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=kuriakos-cine` |
| Kuriakos Kids | kuriakos-kids | portugal,kids,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=kuriakos-kids` |
| Kuriakos TV | kuriakos-tv | portugal,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=kuriakos-tv` |
| NPC TV | npc-tv | portugal,music | hls_wrapper | `/iframes/hls-player.php?ch=npc-tv` |
| Novo Tempo Portugal | novo-tempo-portugal | portugal,evangelical | youtube_wrapper | `/iframes/youtube_player.php?ch=novo-tempo-portugal` |
| ON FM | on-fm-portugal | portugal,music,regional | hls_wrapper | `/iframes/hls-player.php?ch=on-fm-portugal` |
| Porto Canal | porto-canal | portugal,regional | hls_wrapper | `/iframes/hls-player.php?ch=porto-canal` |
| RFPtv | rfptv | portugal,culture | hls_wrapper | `/iframes/hls-player.php?ch=rfptv` |
| RJ Motorsport | rj-motosport | portugal,sport | youtube_wrapper | `/iframes/youtube_player.php?ch=rj-motosport` |
| RTP Açores | rtp-acores | portugal,regional,news | hls_wrapper | `/iframes/hls-player.php?ch=rtp-acores` |
| RTP Madeira | rtp-madeira | portugal,regional,news | hls_wrapper | `/iframes/hls-player.php?ch=rtp-madeira` |
| RTP Memória | rtp-memoria | portugal,culture,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=rtp-memoria` |
| RTP Notícias | rtp-noticias | portugal,news | hls_wrapper | `/iframes/hls-player.php?ch=rtp-noticias` |
| RTP África | rtp-africa | portugal,news,culture | hls_wrapper | `/iframes/hls-player.php?ch=rtp-africa` |
| RTP1 | rtp1 | portugal,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=rtp1` |
| RTP2 | rtp2 | portugal,culture | hls_wrapper | `/iframes/hls-player.php?ch=rtp2` |
| SIC | sic | portugal,entertainment | custom_iframe | `/iframe/sic.php` |
| SIC Alta Definição | sic-alta-definicao | portugal,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=sic-alta-definicao` |
| SIC Replay | sic-replay | portugal,entertainment | hls_wrapper | `/iframes/hls-player.php?ch=sic-replay` |
| TV Maná 1 | tv-mana-1 | portugal,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-mana-1` |
| TV Maná 2 | tv-mana-2 | portugal,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=tv-mana-2` |
| TVI | tvi | portugal,entertainment | custom_iframe | `/iframe/tvi.php` |
| TVI Ficção | tvi-ficcao | portugal,entertainment | custom_iframe | `/iframe/tvi-ficcao.php` |
| TVI Internacional | tvi-internacional | portugal,entertainment | custom_iframe | `/iframe/tvi-internacional.php` |
| TVI Reality | tvi-reality | portugal,entertainment | custom_iframe | `/iframe/tvi-reality.php` |
| TVI África | tvi-africa | portugal,entertainment | custom_iframe | `/iframe/tvi-africa.php` |
| Way TV | way-tv | portugal,evangelical | hls_wrapper | `/iframes/hls-player.php?ch=way-tv` |
| ABC Brasil | abc-brasil | regional | hls_wrapper | `/iframes/hls-player.php?ch=abc-brasil` |
| Adesso TV | adesso-tv | regional | hls_wrapper | `/iframes/hls-player.php?ch=adesso-tv` |
| Araruna TV | araruna-tv | regional | hls_wrapper | `/iframes/hls-player.php?ch=araruna-tv` |
| Canal 25 | canal-25 | regional | hls_wrapper | `/iframes/hls-player.php?ch=canal-25` |
| Canal TV Rio | canal-tv-rio | regional | hls_wrapper | `/iframes/hls-player.php?ch=canal-tv-rio` |
| Cariri TV | cariri-tv | regional | hls_wrapper | `/iframes/hls-player.php?ch=cariri-tv` |
| Difusora SBT | difusora-sbt | regional | custom_iframe | `/iframe/difusora-sbt.html` |
| Extremo Oriental TV | extremo-oriental-tv | regional | hls_wrapper | `/iframes/hls-player.php?ch=extremo-oriental-tv` |
| ISTV | istv | regional | hls_wrapper | `/iframes/hls-player.php?ch=istv` |
| Nova Era TV | nova-era-tv | regional | hls_wrapper | `/iframes/hls-player.php?ch=nova-era-tv` |
| REDE TV ES | rede-tv-es | regional | hls_wrapper | `/iframes/hls-player.php?ch=rede-tv-es` |
| RFTV | rede-familia | regional | custom_iframe | `/iframe/rede-familia.html` |
| RIO TV Câmara | rio-tv-camara | regional | custom_iframe | `/iframe/rio-tv-camara.php` |
| RTN TV | rtn-tv | regional | hls_wrapper | `/iframes/hls-player.php?ch=rtn-tv` |
| Rede Metrópole | rede-metropole | regional | hls_wrapper | `/iframes/hls-player.php?ch=rede-metropole` |
| Rede QDM | rede-qdm | regional | hls_wrapper | `/iframes/hls-player.php?ch=rede-qdm` |
| Rede Smart | rede-smart | regional | youtube_wrapper | `/iframes/youtube_player.php?ch=rede-smart` |
| Rede UTV | rede-utv | regional | hls_wrapper | `/iframes/hls-player.php?ch=rede-utv` |
| SBT Brasília | sbt-brasilia | regional | custom_iframe | `/iframe/sbt-brasilia.html` |
| SBT RP | sbt-rp | regional | youtube_wrapper | `/iframes/youtube_player.php?ch=sbt-rp` |
| SBT Rio | sbt-rio | regional | youtube_wrapper | `/iframes/youtube_player.php?ch=sbt-rio` |
| SCC SBT | scc-sbt | regional | custom_iframe | `/iframe/scc-sbt.html` |
| Super Marajoara | super-marajoara | regional | hls_wrapper | `/iframes/hls-player.php?ch=super-marajoara` |
| TCM 10 | tcm-10 | regional | hls_wrapper | `/iframes/hls-player.php?ch=tcm-10` |
| TH+ SBT Vale | th-sbt-vale | regional | youtube_wrapper | `/iframes/youtube_player.php?ch=th-sbt-vale` |
| TNJ | tnj | regional | hls_wrapper | `/iframes/hls-player.php?ch=tnj` |
| TV A Folha | tv-a-folha | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-a-folha` |
| TV Aberta | tv-aberta | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-aberta` |
| TV Aracati | tv-aracati | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-aracati` |
| TV Arapuan | tv-arapuan | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-arapuan` |
| TV Aratu | tv-aratu-sbt-bahia | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-aratu-sbt-bahia` |
| TV Assembléia MT | tv-assembleia-mt | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-assembleia-mt` |
| TV Brusque | tv-brusque | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-brusque` |
| TV CNB | tv-cnb | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-cnb` |
| TV Canal Dez | tv-canal-dez | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-canal-dez` |
| TV Capital | tv-capital | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-capital` |
| TV Carioca | tv-carioca | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-carioca` |
| TV Cidade Brasil | tv-cidade-brasil | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-cidade-brasil` |
| TV Cultura do Pará | tv-cultura-do-para | regional,culture | hls_wrapper | `/iframes/hls-player.php?ch=tv-cultura-do-para` |
| TV Diário do Sertão | tv-diario-do-sertao | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-diario-do-sertao` |
| TV Educadora Batatais | tv-educadora-batatais | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-educadora-batatais` |
| TV Futuro | tv-futuro | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-futuro` |
| TV Galega | tv-galega | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-galega` |
| TV Gazeta de Alagoas | tv-gazeta-de-alagoas | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-gazeta-de-alagoas` |
| TV Grande Natal | tv-grande-natal | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-grande-natal` |
| TV Guararapes | tv-guararapes | regional | custom_iframe | `/iframe/tv-guararapes.html` |
| TV Guarulhos | tv-guarulhos | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-guarulhos` |
| TV Jornal | tv-jornal | regional | custom_iframe | `/iframe/tv-jornal.html` |
| TV Liberdade Bagé | tv-liberdade-bage | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-liberdade-bage` |
| TV Mega Brasil | tv-mega-brasil | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-mega-brasil` |
| TV Meio Norte | tv-meio-norte | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-meio-norte` |
| TV Metropolitana Rio | tv-metropolitana-rio | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-metropolitana-rio` |
| TV Mon HD | tv-mon-hd | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-mon-hd` |
| TV Pampa | tv-pampa | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-pampa` |
| TV Planalto Norte | tv-planalto-norte | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-planalto-norte` |
| TV Ponta Verde SBT | tv-ponta-verde-sbt | regional | youtube_wrapper | `/iframes/youtube_player.php?ch=tv-ponta-verde-sbt` |
| TV Portal Web | tv-portal-web | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-portal-web` |
| TV Poços | tv-pocos | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-pocos` |
| TV Sol | tv-sol | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-sol` |
| TV Tropical | tv-tropical | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-tropical` |
| TV Vargem | tv-vargem | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-vargem` |
| TV WTJMINAS | tv-wtjminas | regional | hls_wrapper | `/iframes/hls-player.php?ch=tv-wtjminas` |
| TVC Panorama | tvc-panorama | regional | hls_wrapper | `/iframes/hls-player.php?ch=tvc-panorama` |
| TVCI | tvci | regional | hls_wrapper | `/iframes/hls-player.php?ch=tvci` |
| TVitapê | tvitape | regional | hls_wrapper | `/iframes/hls-player.php?ch=tvitape` |
| All Sports | all-sports | sport | custom_iframe | `/iframe/all-sports.html` |
| Bellator MMA | bellator-mma | sport | youtube_wrapper | `/iframes/youtube_player.php?ch=bellator-mma` |
| Drive Channel TV | drive-channel-tv | sport | hls_wrapper | `/iframes/hls-player.php?ch=drive-channel-tv` |
