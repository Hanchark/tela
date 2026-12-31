# Canais oficiais de esporte ao vivo no YouTube

Pesquisa de 22/11/2026 (America/Sao_Paulo), para o Tela. **O app não foi alterado.** Nenhum stream foi extraído: só handles, páginas `/live` e o endpoint público de oEmbed (se a transmissão permite embed).

Jairo pediu os canais oficiais que transmitem esporte ao vivo no YouTube, no Brasil e no exterior. Esta lista **não é exaustiva** (há milhares de canais de clubes no mundo). Entram só **titulares de direitos**: emissoras, ligas, federações e canais oficiais de clubes que de fato fazem live. Re-uploaders, “ao vivo” pirata e react de jogo que o canal não possui foram excluídos.

## Como ler esta lista

- **Frequência:** quase nenhum desses canais é um canal linear 24 horas no YouTube. A grande maioria é **só no dia do evento**. Entre um jogo e outro a aba Ao vivo fica vazia / “offline”. Alguns têm programa de estúdio com alguma regularidade (ex.: *Show do Esporte* na Band, *Canelada* na Jovem Pan).
- **Geo:** direitos mudam por país. O que abre no Brasil pode ser bloqueado fora, e o contrário também (ex.: Libertadores no Canal GOAT). O oEmbed ter respondido 200 neste computador **não garante** que o vídeo toque no celular/TV do Jairo, nem que o embed funcione sempre no Tela.
- **Checagem:** handles confirmados com HTTP 200 na página oficial do canal. Onde deu, foi aberto `/live` por volta das 10:52–11:00 (America/Sao_Paulo) de 22/11/2026. Lives ativas tiveram oEmbed testado.
- **Handles falsos evitados:** `@F1` apontou para um canal “F1111” (não é a Fórmula 1). `@FIVB` e `@IJF` também não eram as federações. O canal antigo `youtube.com/user/TVCBF` hoje se chama “A P” e **não** é a CBF. A F1 oficial é `@Formula1`; o vôlei mundial oficial é `@volleyballworld`.

## O que estava ao vivo na hora da checagem

22/11/2026, manhã em America/Sao_Paulo. oEmbed HTTP 200 com iframe, salvo onde indicado:

| Canal | O que estava no ar | oEmbed |
|---|---|---|
| CazéTV | Ligue 1: Paris FC x Angers | Sim (embed ok) |
| ge tv | NFL semana 11: Colts x Texans (jogo completo) | Sim |
| N Sports | Liga holandesa feminina: De Graafschap x Ajax | Sim |
| NBB CAIXA | São José Basketball x Corinthians | Sim |
| TNT Sports Brasil | Paulistão Sub-20, final ida: Corinthians x Palmeiras | Sim |
| Esporte na Band | *Show do Esporte* (estúdio, não era jogo) | Sim |
| Canal GOAT | Bundesliga 2: Kaiserslautern x Dynamo Dresden | Sim |
| SportyNet | Campeonato Grego: Panathinaikos x OFI | Sim |
| NBA Brasil | *CrunchTime* com imagens (vários jogos) | Sim |
| Piacenza Calcio | Serie D Girone B, 13ª rodada: Piacenza x Villa Valle (jogo em casa) | Sim |
| LND | Serie C Femminile: Salernitana x S. Antonio Abate (não era a Serie D do dia) | Sim |
| ATP Tour | Treino ao vivo do Nitto ATP Finals (treino, não a partida) | Sim |
| Flamengo TV | NBB: Basquete Cearense x Flamengo | oEmbed incompleto (título/autor vazios) |
| FIBA | EuroCup Women: Ostrava x Keltern (título “LIVE”) | oEmbed incompleto |
| World Surf League | Finals day, Pacifico Surf Open Cerritos (título “WATCH LIVE”) | oEmbed incompleto |

Segunda passagem, **11:26–11:34 (America/Sao_Paulo)** do mesmo 22/11/2026 (13ª jornada da Serie D na Itália; pedido do Jairo de “todos os clubes que estão transmitindo agora” + Armênia/Tailândia/Indonésia). Detalhe da varredura no final deste arquivo.

| Canal | O que estava no ar | oEmbed |
|---|---|---|
| LND (`@legadilettanti`, usar `/streams`) | Serie D 13ª: **Teramo x Ancona** (`watch?v=podFjuWjgYg`) | Sim |
| LND (segunda live simultânea) | Serie C Femminile 6ª: Salernitana x S. Antonio Abate (`watch?v=zoIU3k7W92I`) | Sim |
| Piacenza Calcio | Serie D Gir. B 13ª: **Piacenza x Villa Valle** (`watch?v=jUA8FHnec1w`) | Sim |
| Gela Calcio | Serie D Gir. I 13ª: Gela x Nuova Igea Virtus — **ainda não ao vivo**, agendado para 12:00 (America/Sao_Paulo) / 16:00 CET (`watch?v=zyHdvOXeYMc`) | 200, título/autor vazios (upcoming) |
| Armenian Premier League | Premier League armênia, 14ª: **Pyunik x Sardarapat** (`watch?v=SB38S93EuAc`) | Sim |
| FFA TV Official | Futsal da Armênia: Logikon x Van (`watch?v=M1nsVpveRYs`) — **não** é a liga de campo | Sim |


---

# 1. Nacionais

Canais cuja operação principal é brasileira, ou braço oficial da liga/federação no Brasil.

## Futebol

### CazéTV
- **URL:** https://www.youtube.com/@CazeTV (também `@cazetv`; mesmo canal `UCZiYbVptd3PVPf4f6eR6UaQ`)
- **Titular:** CazéTV / LiveMode (emissora digital)
- **Ao vivo:** principal canal brasileiro de esporte no YouTube. Em 2026 transmitiu **todos os 104 jogos da Copa do Mundo FIFA**, geo-bloqueados para o Brasil. Grade citada em 2026/27 (páginas oficiais / imprensa / descrição do próprio canal): 1 jogo por rodada do Brasileirão (acordo com a Liga Forte União, 2025–2027), Paulistão (incluindo o feminino), La Liga (direitos no Brasil até 2032, jogos de graça no YouTube), 1 jogo de Premier League por rodada (sublicença), Bundesliga, Serie A italiana e Ligue 1. Também já cobriu Club World Cup, Copa Sub-17 e outros eventos FIFA.
- **Frequência:** vários eventos por semana; **não é 24h**. Offline entre as transmissões.
- **Geo:** Copa de 2026 foi só no Brasil. Outras competições também costumam ser territoriais.

### ge tv (Globo)
- **URL:** https://www.youtube.com/@getv (`UCgCKagVhzGnZcuP9bSMgMCg`)
- **Titular:** Grupo Globo / ge
- **Ao vivo:** Superliga de vôlei (vários jogos por rodada na temporada 2026/27), jogos selecionados de Brasileirão, Copa do Brasil, Libertadores e Seleção, Brasileirão Feminino; no dia da checagem transmitia um **jogo completo da NFL**. Também existe no Globoplay.
- **Frequência:** só no evento.
- **Geo:** voltado ao Brasil; esperado bloqueio fora.

### N Sports
- **URL:** https://www.youtube.com/@NSports (`UCf9WJPpsh5BHDY-OeISgIqA`)
- **Titular:** N Sports / Ola Sports (sócia), com Galvão Bueno
- **Ao vivo:** multi-esporte no YouTube e Twitch. Imprensa 2026 cita Brasileirão Feminino A1 (jogos no YouTube). No dia da checagem: liga feminina da Holanda, com imagens. Histórico também inclui basquete paulista, futsal, automobilismo e eventos do COB. O handle antigo `@NSPORTS_OFICIAL` **não existe** (404).
- **Frequência:** só no evento (várias modalidades).
- **Geo:** operação brasileira; conferir jogo a jogo.

### TNT Sports Brasil
- **URL:** https://www.youtube.com/@TNTSportsBR (`UCs-6sCz2LJm1PrWQN4ErsPw`)
- **Titular:** Warner Bros. Discovery / TNT Sports
- **Ao vivo:** 31 jogos da Champions League 2026/27 de graça no YouTube (anúncio oficial WBD / imprensa, jul/2026); o pacote completo segue no HBO Max. No dia da checagem também transmitia a **final do Paulistão Sub-20**.
- **Frequência:** só no evento (rodadas de Champions + outros direitos pontuais).
- **Geo:** Brasil.

### SportyNet
- **URL:** https://www.youtube.com/@SportyNetBrasil (`UCMcc9elPZGpg6eU4i3YaCpA`)
- **Titular:** SportyNet (emissora digital brasileira)
- **Ao vivo:** a descrição do canal fala em transmissões com imagens, exclusivas e gratuitas. Imprensa 2026 cita Série C (vários jogos por rodada), Copa do Nordeste, Copa Verde, e jogos da Serie A italiana, Liga MX e Copa da França. No dia da checagem: Campeonato Grego (Panathinaikos x OFI), oEmbed ok.
- **Frequência:** volume alto em fins de semana, ainda assim só no evento.
- **Geo:** operação brasileira.

### Jovem Pan Esportes
- **URL:** https://www.youtube.com/@jovempanesportes (`UCv-Nx8pSfG_LxbViMz14RWQ`)
- **Titular:** Jovem Pan
- **Ao vivo:** direitos oficiais da Bundesliga e Bundesliga 2 por três temporadas a partir de 2026/27 (anúncio da própria JP e da Bundesliga): 3 jogos por rodada (1 da I + 2 da II), no YouTube e na TV aberta. Também tem programas de estúdio ao vivo (*Canelada* estava na aba `/live` no dia da checagem).
- **Frequência:** jogos nos fins de semana da temporada alemã + estúdio com alguma regularidade. Não é 24h de futebol.
- **Geo:** Brasil.

### Canal GOAT
- **URL:** https://www.youtube.com/@canalgoatbr (`UC_oToDrJ6uca7d1dFVBmLtg`)
- **Titular:** Canal GOAT (emissora digital)
- **Ao vivo:** estaduais brasileiros (incluindo Carioca) e algumas ligas europeias (no dia da checagem: Bundesliga 2, oEmbed ok). Acordo **oficial com a CONMEBOL** para Libertadores, Sul-Americana e Recopa **em português, mas para fora do Brasil** (lista de países no comunicado da CONMEBOL, fev/2026). No Brasil esses torneios ficam com Globo / ge tv, ESPN-Disney+ e Paramount+.
- **Frequência:** só no evento.
- **Geo:** **Atenção.** Libertadores/Sula/Recopa no GOAT **não são para quem está no Brasil**. Estaduais e outras ligas: conferir no próprio player.

### Paulistão (FPF)
- **URL:** https://www.youtube.com/@paulistao
- **Titular:** Federação Paulista de Futebol
- **Ao vivo:** canal oficial do estadual. O Paulistão A1 2026 teve jogos na CazéTV (não necessariamente neste canal). Imprensa da FPF: o **Paulistão A4** teve todas as partidas no canal do Paulistão no YouTube. Vale olhar a programação do canal no começo de cada estadual / Copinha / feminino.
- **Frequência:** só no evento (temporada estadual).
- **Geo:** Brasil.

### Federações estaduais (27 Unidades da Federação)

Varredura de 22/11/2026, ~11:56–12:02 (America/Sao_Paulo). Pedido do Jairo: os estaduais “passam nos canais das federações”. Canais preferencialmente ligados no site oficial; handles conferidos no YouTube; `/live` e `/streams` 2025–2026. Os estaduais da elite rodam sobretudo jan–abr, então em novembro o que aparece é acesso, base, feminino, copas e finais atrasadas. **Titulares oficiais apenas.** oEmbed das lives do dia funcionou neste computador (não é teste residencial).

A afirmação não vale para todos os 27 da mesma forma: em vários estados a **divisão principal** está em outro titular (CazéTV, Canal GOAT, ge tv, N Sports, SportyNet, TVs abertas) e a federação cobre o que sobra (acesso, base, feminino) ou os jogos que a TV não pegou.

| UF | Federação | Canal oficial | O que transmite ao vivo (evidência 2025–26) | Ao vivo agora? | Ressalvas / outros titulares da elite |
|---|---|---|---|---|---|
| SP | FPF | https://www.youtube.com/@paulistao (site/imprensa da FPF). Institucional: https://www.youtube.com/@FPF_Oficial | A4 (todas, segundo a FPF), base, feminino, Copinha/Copinha F. `/streams` recente: Copinha F e Paulista F Sub-17 | **Sim** — Ferroviária x São Paulo, Paulista F Sub-17 2026 (`watch?v=CFmrekm5nZw`, oEmbed ok) | **A1 2026:** CazéTV + Record (e simulcast R7/Desimpedidos). `@FPF_Oficial` é institucional (sorteios/arbitragem), não o canal de jogo |
| RJ | FERJ | https://www.youtube.com/@cariocao e https://www.youtube.com/@TV_FERJ (ambos no ecossistema da federação; `fferj.com.br` aponta `@cariocao`; `@fferjoficial` deu 404) | Cariocão TV: Cariocão B1/B2, Taça Rio Sub-20. TV FERJ: Copa Rio de base, amador | **Sim** — Bangu x Madureira, final da Taça Rio Sub-20 (`watch?v=ux46DBtsy1Y`); e Flamengo x Vasco, Copa Rio Sub-14 (`watch?v=m4LppItAuFA`). oEmbed ok | **Cariocão A 2026:** Canal GOAT, Globo/ge tv, SporTV |
| MG | FMF | https://www.youtube.com/@canalfmf (ligado em fmf.com.br) | Feminino e Segunda Divisão (hexagonal 2026 no `/streams`) | **Sim** — final do Mineiro Feminino: Cruzeiro x Atlético (`watch?v=vrZafC7CQQE`, oEmbed ok) | **Módulo I:** Globo, SporTV, Premiere; alguns jogos no ge tv |
| RS | FGF | https://www.youtube.com/@FGFTV (ligado em fgf.com.br). **Não confundir** com o FGF TV de Goiás | Gauchão Feminino 2026 e Série A2 2026 (jogos completos no `/streams`). `/live` tinha Grêmio x Brasil-FAR **agendado**, não no ar às 12:01 | Não (agendado feminino) | **Gauchão A1:** RBS/Globo, ge/rs, GZH no YouTube, SporTV, N Sports |
| PR | FPF-PR | https://www.youtube.com/@federacaopr (ligado em federacaopr.com.br) — FPF TV | Copa Paraná e feminino com imagens (finais 2026). Segundona e alguns Série D, segundo o site (abr/2026). Também **narração sem imagens** de jogos de Série A de clubes paranaenses | Não. `/live` era Athletico x Remo, Série A, **narração sem imagens** (não é o sinal oficial do Brasileirão) | **Paranaense A1 2026:** 100% no Canal GOAT; RIC/Record e TV Paraná Turismo em alguns jogos |
| SC | FCF | https://www.youtube.com/@fcf_futebol (ligado em fcf.com.br) — Super FCF TV by CIMED | Recopa Catarinense, Série D de clubes catarinenses, Copa do Brasil de times do estado. Site da FCF (2025): também Série B, Copa SC e feminino | Não (`/live` era evento institucional da FCF Academy) | **Catarinense A1:** NSC/Globo, N Sports e SportyNet |
| BA | FBF | **Canal da federação não verificado** (fbf.com.br não apontava YouTube; `@FBFoficial` existe, mas o conteúdo é inconsistente — não usar como titular confirmado) | — | Não | **Baiano A1 2026:** TVE Bahia (TV + YouTube oficial da emissora pública), TV Green; retransmissão TV Brasil |
| PE | FPF-PE | https://www.youtube.com/@TVFPFPE (fpf-pe.com.br aponta tvfpfpe) — TV FPF | Jogos do Pernambucano **sem** os três grandes (ex.: quadrangular do 1º turno com Íbis, América, Central, Petrolina) + base (Sub-17, Sub-13) | Não. `/live` tinha semifinal Sub-17 Sport x RS **agendada** | **Pernambucano A1** com Sport/Santa/Náutico: Globo + Canal GOAT |
| CE | FCF-CE | https://www.youtube.com/@FCFfutebol (ligado em futebolcearense.com.br) — Super FCFTV by CIMED. Handle distinto de `@fcf_futebol` (SC) | Cearense Série C, Copa Cariri Sub-17, Cearense Sub-15 (finais 2026). Jogos da Série A **sem** Ceará e Fortaleza, segundo a imprensa 2026 | Não | **Cearense A1:** Canal GOAT + TV Verdes Mares/ge.ce |
| GO | FGF-GO | https://www.youtube.com/@fgftvgo — Super FGF TV by CIMED (“o SUPER canal do futebol goiano”). O antigo `/c/FGFTV` hoje cai no canal **gaúcho** `@FGFTV` — não usar | Feminino, 3ª divisão, Divisão de Acesso 2026; programa *FGF em Campo*. Há VOD do Goianão 2026 (1ª rodada). Site atual (fgf.esp.br/pt/fgftv/) não linkava o handle | Não | **Goianão A1 2026:** TBC, Record Goiás, TV Alego, Canal GOAT + FGF TV no que a TV não pega |
| DF | FFDF | https://www.youtube.com/@TvFFDF (FFDF Tv). Site tinha só embed, sem handle; canal conferido pelo nome oficial | Candangão Sub-17 e Candango Feminino 2026 (incluindo Sub-17). Elite jan–abr: Ludopédio cita FFDFTV para cobertura ampla do Candangão | Não | Conferir jogos da elite 2026 também em TV local, se houver |
| AM | FAF-AM | https://www.youtube.com/@TVFAFAM (ligado em fafamazonas.com.br) — TV FAF-AM | Barezão Série B 2026 (final e semis), Barezinho Sub-20, Copa da Floresta | Não | **Barezão A 2026:** N Sports (TV paga e YouTube) e TV A Crítica |
| PA | FPF-PA | https://www.youtube.com/@FPFTVPA (fpfpara.com.br aponta `/c/fpftvpa`) — Super Federação TV by CIMED | Sorteios do Parazão/A3; algumas Copas do Brasil de clubes paraenses. **Pouca evidência recente** de rodada completa do Parazão A no `/streams` | Não | **Parazão A:** TV Cultura no YouTube (titular local, não é a federação) |
| AC | FFAC | https://www.youtube.com/@ffactvacre (ligado em ffac.com.br) — FFACTV | Acreano feminino 2026 (várias rodadas, às vezes duas partidas no mesmo stream), Sub-20 feminino, final da 2ª divisão | Não. `/live` tinha Acreano feminino **agendado** (`watch?v=4TCZBQENQPA`) | **Acreano A:** TV Gazeta (Record) + FFAC TV nos demais, segundo a imprensa 2026 |
| MA | FMF-MA | https://www.youtube.com/@TVFMF (ligado em futebolmaranhense.com.br como youtube.com/tvfmf) | Base 2026 (finais Sub-13, Sub-15, Sub-17). Sorteios de arbitragem. Ludopédio: no Maranhense A 2026 a maior parte foi nos **YouTube dos clubes**; final também no Lance!TV. Sem TV aberta | Não | Canal oficial existe, mas a elite 2026 **não** esteve principalmente nele |
| MT | FMF-MT | https://www.youtube.com/@FMFTVOFICIAL (FMF TV) e canal paralelo https://www.youtube.com/@fmftvmt (FMF TV 1, jogos simultâneos). O handle `@fmftv2900` citado em fmfmt.com.br deu **404** | FMF TV: feminino 2026 (final agendada) e Copa FMF. FMF TV 1: 1ª divisão Mato-grossense 2026 (várias rodadas). Site: TVCA pega uma parte; o resto vai para a FMF TV (cobertura total anunciada) | Não. Final feminina Operário-VG x Paulistano estava **agendada** | **Mato-grossense A:** TVCA (Globo) nos jogos escolhidos; restante na FMF TV / FMF TV 1 |
| MS | FFMS | https://www.youtube.com/@FederacaoMS (descrição: oficial da FFMS) | Copa MS 2026 (várias partidas no `/streams`) | **Sim** — Pantanal x Naviraiense, Copa MS (`watch?v=A4d_BVrmLr8`, oEmbed ok) | Estadual principal 2026: confirmar partilha com TV local (Trivela não tinha confirmado no início do ano) |
| RN | FNF | https://www.youtube.com/@TVFNF (ligado em fnf.org.br) — TV FNF OFICIAL | Potiguar 2ª divisão 2026 e Potiguar feminino 2026. A FNF (jul e nov/2026) diz que o canal também transmite a **1ª e a 2ª** profissionais, base e feminino | Não. `/live` tinha Alecrim x Baraúnas, 2ª divisão, **agendado** | **Potiguar A 2026:** Canal GOAT (2 jogos/rodada) + TV Tropical (Record). A federação complementa |
| RO | FFER | https://www.youtube.com/@FTVFFER — FTV FFER (títulos oficiais do Rondoniense 2026, incl. final) | Rondoniense feminino 2026 (e Sub-20 feminino); final do Rondoniense Sicredi 2026 no histórico | Não. `/live` tinha Rolim de Moura x Itapuense, feminino 22/11, **agendado** (`watch?v=AJkKpuJ08Mg`) | Ludopédio inclui FTV FFER entre as 13 federações que cobrem o estadual no YouTube |
| TO | FTF | **Handle atual não confirmado.** Ludopédio cita “FTF TV” entre as 13. `@FTFTV` e afins eram typo-squats | — | Não | Sem TV aberta no Tocantinense 2026, segundo o Ludopédio. Canal a confirmar |
| AL | FAF-AL | **Canal da federação não encontrado** nesta passagem (`@futeboldealagoas` é arquivo antigo, não serve como titular 2026) | — | Não | **Alagoano 2026:** TV Pajuçara (Record), NN Play e SportyNet |
| AP | FAF-AP | **Não encontrado** | — | Não | **Amapaense 2026:** TV Equinócio (Record) no YouTube |
| PB | FPF-PB | **Não encontrado** | — | Não | **Paraibano 2026:** Canal GOAT + TH+ Tambaú (SBT, simulcast no YT) |
| PI | FFP | https://www.youtube.com/@FFPOficial — FFP Oficial (nome bate com a federação; site ffp-pi.com.br não linkava YT) | `/streams` com partidas (River, Flamengo-PI, Picos, etc.). `/live` era sessão do TJD/PI, não jogo | Não | **Piauiense 2026:** TV Cidade Verde (SBT) também no YouTube. Uso da FFP para o A1 2026: **não totalmente verificado** |
| SE | FSF | https://www.youtube.com/@FSFSergipe existia, com Sergipe x Amadense **agendado**. **Não verificado** como canal oficial (site da FSF não abriu / não linkava) | Indício de jogo, titular **não confirmado** | Não | **Sergipano 2026:** TV Atalaia (Record) no YouTube |
| ES | FES | **Não encontrado** no YouTube da federação | — | Não | **Capixaba 2026:** TVE ES (YouTube da emissora pública) e Arquibancada Digital. Recorde citado pela TVE no YT |
| RR | FRF | **Não encontrado** (`@frfofficial` etc. eram typo-squats). Ludopédio cita um canal “FRF” | — | Não | **Roraimense 2026:** TV Imperial (Record) |

Fontes desta tabela: sites das federações (quando abriram), `/live` e `/streams` em 22/11/2026, oEmbed das lives, imprensa/sites oficiais (FPF-PR, FMF-MT, FGF-GO, FNF, FCF-SC, FPF-PE), Trivela (jan/2026) e Ludopédio/OTF (ago/2026, balanço dos estaduais masculinos).

### CBF
- **URL:** https://www.youtube.com/CBF (handle atual `@brasil`, `UCdQuDaRww5NkKpQQ1BJBWww`). A página `@CBF` retornou 404 nesta checagem.
- **Titular:** Confederação Brasileira de Futebol
- **Ao vivo:** canal oficial (bastidores, melhores momentos, coletivas). Os jogos da Seleção e das competições da CBF no YouTube, quando existem, costumam estar nos **parceiros de transmissão** (Globo/ge tv, CazéTV, N Sports etc.), não neste canal. Não tratar como canal de “jogo da Seleção toda semana”.
- **Frequência:** coletivas e lives pontuais (evento).
- **Geo:** oficial global da CBF; jogos dependem de direito local.

## Basquete

### NBB CAIXA
- **URL:** https://www.youtube.com/@NBBoficial (`UChEKXfUm_mYBmzeJHI8kMYg`)
- **Titular:** Liga Nacional de Basquete
- **Ao vivo:** transmissões oficiais do NBB. Na temporada 2026/27 a LNB anunciou 100% dos jogos com transmissão (SporTV, ESPN, Xsports, YouTube do NBB e canais dos clubes). No dia da checagem: São José x Corinthians, oEmbed ok.
- **Frequência:** várias noites na temporada (out–maio, aprox.); offline no intervalo e no verão.
- **Geo:** Brasil; conferir se algum jogo fica só na TV paga.

### FPB (Federação Paulista de Basketball)
- **URL:** https://www.youtube.com/fpbtv (handle `@fp_basquetebol`)
- **Titular:** FPB
- **Ao vivo:** a federação afirma que todos os jogos do Paulista adulto (M e F) vão ao vivo na FPB TV no YouTube (e em plataformas dos clubes mandantes). Parte do masculino A1 também sai na N Sports / Zapping.
- **Frequência:** só no evento (estadual).
- **Geo:** Brasil.

### NBA Brasil
- **URL:** https://www.youtube.com/@NBABrasil (`UCsiCOcr5SZAWlJMfcw9P__w`)
- **Titular:** NBA (canal oficial no Brasil)
- **Ao vivo:** na temporada 2025/26 a NBA anunciou **um jogo de graça às segundas** neste canal, além do *CrunchTime* (cortes ao vivo com imagens). Play-in/playoffs ficam principalmente em ESPN/Disney+ e Prime Video. No dia da checagem o `/live` abria o CrunchTime, oEmbed ok.
- **Frequência:** semanal na temporada (evento), não 24h.
- **Geo:** feito para o Brasil.

### Flamengo TV (basquete e clube)
- **URL:** https://www.youtube.com/@flamengo
- **Titular:** Clube de Regatas do Flamengo
- **Ao vivo:** canal oficial. No dia da checagem havia live de **NBB** (Basquete Cearense x Flamengo), alinhado à política da LNB de ceder jogos aos canais dos clubes. No futebol: transmissões confirmadas de Libertadores Sub-20 (gratuita) e, em 2026, o clube anunciou transmissões gratuitas no YouTube **para o público fora do Brasil** (Carioca e jogos em casa do Brasileirão) — ou seja, **geo inverso**: pode não abrir no Brasil quando o direito doméstico é de outra emissora.
- **Frequência:** só no evento.
- **Geo:** depende da competição. Jogo do NBB no canal do clube costuma ser para o Brasil; futebol masculino principal pode ser só no exterior.

## Vôlei

### Canal Vôlei Brasil (CBV)
- **URL:** https://www.youtube.com/@VoleiBrasil1 (`UCas3I6sh_-cf6O2fI1FO9vQ`)
- **Titular:** Confederação Brasileira de Voleibol
- **Ao vivo:** a CBV divulga o canal como casa das transmissões de vôlei de praia e de quadra (competições que ela própria coloca no YouTube). A Superliga 2026/27, porém, tem pacote grande na **ge tv / sportv / Globoplay** — não assumir que *todos* os jogos da Superliga estão neste canal.
- **Frequência:** só no evento.
- **Geo:** Brasil / conferir prova a prova.

## Futebol americano

### NFL Brasil
- **URL:** https://www.youtube.com/@nflbrasil
- **Titular:** NFL (canal oficial no Brasil)
- **Ao vivo:** canal oficial de melhores momentos, prévias e programas. **Jogo completo** no dia da checagem estava na **ge tv**, não neste canal. Não tratar `@nflbrasil` como a casa regular dos jogos.
- **Frequência:** conteúdo diário; jogos ao vivo, quando houver, são eventuais.
- **Geo:** Brasil.

## Automobilismo

### Stock Car Pro Series
- **URL:** https://www.youtube.com/@stockcarchannel (Bradesco Stock Car Pro Series, `UCrkRKvn30Y7tzuyOBduzKXA`)
- **Titular:** categoria / Vicar
- **Ao vivo:** canal oficial; a descrição fala em transmissões. Imprensa 2026: etapas (classificação e corridas) no YouTube oficial e no Esporte na Band, além de Band / BandSports / Bandplay. Não estava ao vivo no momento da checagem (domingo de manhã, fora de janela típica de etapa).
- **Frequência:** fins de semana de etapa (evento).
- **Geo:** Brasil.

### Esporte na Band
- **URL:** https://www.youtube.com/@EsportenaBand
- **Titular:** Band
- **Ao vivo:** canal de esporte da Band no YouTube. No dia da checagem: *Show do Esporte* (programa de estúdio), oEmbed ok. Também é citado para etapas da Stock Car. A Fórmula 1 da Band, em regra, é na TV/Bandplay — **não confirmamos** corrida de F1 neste canal.
- **Frequência:** estúdio com alguma regularidade + eventos. Não é 24h de corrida.
- **Geo:** Brasil.

## Olímpico / institucional

### Time Brasil TV (COB)
- **URL:** https://www.youtube.com/@TimeBrasil
- **Titular:** Comitê Olímpico do Brasil
- **Ao vivo:** canal oficial do Time Brasil (bastidores, programas, algumas transmissões de competições do ciclo olímpico quando o COB é titular). Os Jogos Olímpicos em si, no Brasil, costumam ficar com a emissora dona dos direitos (não é este canal que substitui a cobertura da Globo/Band etc.).
- **Frequência:** evento / programação institucional. Offline entre ciclos e lives.
- **Geo:** Brasil.

## MMA

### UFC Brasil
- **URL:** https://www.youtube.com/@UFCBR (o antigo `youtube.com/user/UFCnoBrasil` redireciona para cá)
- **Titular:** UFC
- **Ao vivo:** canal oficial no Brasil. A descrição do próprio canal manda os **eventos completos para o Paramount+**. No YouTube costumam ficar preliminares pontuais, contagens, coletivas — não o PPV principal.
- **Frequência:** em cima de card (evento).
- **Geo:** Brasil; card principal é pago.

## Clubes (além do Flamengo)

### TV Palmeiras
- **URL:** https://www.youtube.com/@Palmeiras
- **Titular:** SE Palmeiras
- **Ao vivo:** canal oficial. O clube anunciou transmissão de todos os jogos das Palestrinas na Libertadores Feminina. No dia da checagem o `/live` era **pré-jogo e narração** de Chapecoense x Palmeiras — ou seja, live oficial, mas **não necessariamente o sinal de TV do jogo masculino**. Não confundir narração com o right holder da imagem.
- **Frequência:** evento.
- **Geo:** depende da competição.

Outros clubes de NBB (Sesi Franca, Minas, etc.) também podem transmitir jogos no YouTube oficial, como a LNB descreveu. Não foi feita uma varredura de todos os clubes.

---

## Futsal

### LNFTV (Liga Nacional de Futsal)
- **URL:** https://www.youtube.com/@LNFoficial (nome do canal: **LNFTV**). Ligado em lnfoficial.com.br. O handle `@LNFTV` **não** é este canal — é um canal alheio de treinos (“Chata! Training Video!”). Não usar.
- **Titular:** Liga Nacional de Futsal (Brasil)
- **Ao vivo:** jogos completos da LNF Cresol (elite), LNF Silver e Talentos LNF, com imagens. Em 22/11/2026, ~12:00 (America/Sao_Paulo), estava **ao vivo** o playout da LNF Cresol: São Lourenço x Marreco (`watch?v=F6_dsK1l9RI`, “7,6 mil assistindo”, oEmbed ok). O `/streams` tem finais e jogos completos de 2026. A liga também já dividiu sinal com Canal GOAT, BandSports e, em 2026, Xsports. Há Clube de Membros (alguns jogos/digital exclusivos citados em 2026); o discurso oficial de 2025 era manter 100% grátis no canal — confirmar partida a partida se algum jogo ficou só para membros.
- **Frequência:** várias noites na temporada (evento, não 24h).
- **Geo:** oEmbed ok neste computador. Testar no player no Brasil.
- **Outros sentidos de “LNFTV”:** no contexto do Jairo, é este canal. Não confundir com ligas homônimas no exterior (Ligue / Liga Nacional de Fútbol de outros países).


### CBFSTV (Confederação Brasileira de Futsal)
- **URL:** https://www.youtube.com/@CBFSTV (cbfstv.com.br / oficialcbfs). Não confundir com `@CBFS` (typo-squat).
- **Titular:** CBFS (competições de federação: Taças Brasil, Brasileiro, Supercopa etc. — distinto da **LNF**, que é a liga profissional)
- **Ao vivo:** jogos completos das competições da CBFS. `/streams` 2026: semifinais do Brasileiro de Futsal e várias rodadas da Taça Brasil Sub-12. Em 22/11/2026, ~12:05 (America/Sao_Paulo), `/live` tinha **agendado** Fazenda x Traipu, semifinal do Brasileiro (`watch?v=qSJz42Zrh6w`; oEmbed 200 com título vazio, típico de upcoming). A Supercopa 2026 também foi no canal (VOD de finais com ~3h).
- **Frequência:** eventos/fases de copa (não 24h).
- **Geo:** oEmbed do agendado neste computador; testar no player.

### CBSB TV (beach soccer)
- **URL:** https://www.youtube.com/@CBSBTV (ligado em cbsb.com.br; mesmo channel ID `UCVFW5M_XNTVvrrYau3rem-A`)
- **Titular:** Confederação de Beach Soccer do Brasil
- **Ao vivo:** jogos completos de seleções e copas (Copa das Nações no `/streams`: Brasil, El Salvador, Peru, Colômbia, seleções estaduais). Não estava ao vivo no momento da checagem.
- **Frequência:** eventos.
- **Geo:** não testado em live neste turno.


# 2. Internacionais

Canais de ligas, federações e emissoras de fora (ou globais), úteis para quem assiste do Brasil — com aviso de geo.

## Futebol

### FIFA
- **URL:** https://www.youtube.com/@FIFA
- **Titular:** FIFA
- **Ao vivo:** highlights, conteúdos da Copa Sub-17 etc. A **Copa do Mundo principal** no YouTube vai para os parceiros locais (no Brasil: CazéTV, além de Globo/SBT/N Sports conforme o jogo). O serviço FIFA+ passou a ficar **no DAZN** (app/site), não neste canal.
- **Frequência:** evento / highlights. Não é o lugar para ver a Copa inteira no Brasil.
- **Geo:** conteúdo institucional global; jogos dependem do território.

### CONMEBOL
- **URL:** https://www.youtube.com/@CONMEBOL
- **Titular:** Confederação Sul-Americana de Futebol
- **Ao vivo:** canal oficial (melhores momentos, institucionais). As lives de Libertadores/Sula em português no YouTube, quando existem, estão no **Canal GOAT e só fora do Brasil**. No Brasil, ver ge tv / TV paga.
- **Frequência:** evento pontual / highlights.
- **Geo:** varia.

### Canal 11 (Portugal) — Liga 3 e competições da FPF
- **URL:** https://www.youtube.com/@Canal11Oficial
- **Titular:** Federação Portuguesa de Futebol
- **Ao vivo:** emissora oficial da FPF. Imprensa 2026: Liga 3 (“Puro Futebol”) com jogos no Canal 11 e no YouTube; também Taça (fases iniciais), Liga BPI (feminino), futsal, sub-23. O canal linear e o app cobrem bem mais jogos do que o YouTube. Não estava ao vivo no momento da checagem.
- **Frequência:** fins de semana de Liga 3 e outras provas da FPF (evento). Não é 24h no YouTube (o canal de TV em Portugal é linear).
- **Geo:** em Portugal o app/TV é a via principal e é grátis; no exterior o Canal 11 Internacional é pago (€4,99/mês citado em 2026). **Não está garantido** que as lives do YouTube abram no Brasil — testar no player.

### Itália — Serie D (2026/27)

A Serie D tem **162 clubes em nove gironi** e **não tem um pacote único de TV**. A regra da LND (renovada para 2026/27, em vigor desde 2023/24): o clube **pode transmitir a partida em casa** no canal social oficial (YouTube incluso), de graça ou pago, **exceto** se aquela partida já foi vendida a uma TV local credenciada ou escolhida para a Vivo Azzurro TV. Em geral é **só jogo em casa**, e a lista muda de rodada em rodada. Não existe um diretório oficial completo de todos os clubes que estão no ar nesta temporada; abaixo só o que foi verificado.

#### Lega Nazionale Dilettanti (oficial da liga)
- **URL:** https://www.youtube.com/@legadilettanti
- **Titular:** LND / FIGC
- **Ao vivo:** na temporada 2026/27, **34 jogos de Serie D** na Vivo Azzurro TV **e no YouTube da LND**: um por semana, em rotação pelos nove gironi, mais finais de Coppa Italia Serie D, poule scudetto e algumas finais de base. O mesmo canal também transmite **outras competições da LND**. **Importante:** a LND coloca **várias lives ao mesmo tempo**; a aba `/live` mostra só uma. Usar https://www.youtube.com/@legadilettanti/streams. Na varredura das 11:26–11:34 (America/Sao_Paulo) de 22/11/2026 havia duas lives simultâneas: Serie D Teramo x Ancona (`watch?v=podFjuWjgYg`, oEmbed ok) e Serie C Femminile Salernitana x S. Antonio Abate (`watch?v=zoIU3k7W92I`, oEmbed ok).
- **Frequência:** ~1 jogo de Serie D por semana + finais (evento). Offline no meio da semana, salvo outras categorias.
- **Geo:** transmissões institucionais italianas; não foi publicado um geo-block específico. oEmbed da live do dia funcionou neste computador. Confirmar no Brasil no player.

#### Clubes da Serie D com canal oficial verificado
**Não é a lista de todos os 162.** Só canais cuja página oficial existiu nesta checagem e para os quais há indício de direta de jogo.

| Clube (girone 2026/27) | URL verificada | O que se sabe da live | Casa/fora | Geo |
|---|---|---|---|---|
| **Piacenza Calcio** (Gir. B) | https://www.youtube.com/@PiacenzaCalcio | Ainda **ao vivo** às 11:34 (America/Sao_Paulo) de 22/11: Piacenza x Villa Valle (13ª rodada, casa). `watch?v=jUA8FHnec1w`. oEmbed ok. Imprensa local já tinha confirmado este canal (ex.: Coppa vs Lucchese). | Em regra jogos em casa, quando não estão na Vivo Azzurro / TV local | Sem geo anunciado; testar no BR |
| **Gela Calcio** (Gir. I) | https://www.youtube.com/@GelaCalcio | Canal oficial. A descrição diz que transmite **as partitas em casa**. Às 11:34 (America/Sao_Paulo) o jogo de hoje **ainda não tinha começado**: Gela x Nuova Igea Virtus (13ª, Gir. I) estava **agendado** para 12:00 (America/Sao_Paulo) / 16:00 CET, `watch?v=zyHdvOXeYMc`. Há várias diretas anteriores de 2026/27 no `/streams`. oEmbed do agendado veio 200 com título/autor vazios (típico de upcoming). | Casa (o próprio canal anuncia) | Idem |
| **Sanremese** (Gir. A) | https://www.youtube.com/@sanremesecalcio933 | O site oficial marca “Diretta su YouTube” para jogos em casa (ex.: Coppa vs Pro Patria em 25/11 e Serie D vs Lascaris em 29/11). Arquivo com partidas completas (placar no título). Em 22/11 era **visitante** em Fezzanese; `/live` não estava ao vivo. | Casa (anúncio do próprio clube) | Idem |
| **Imperia** (Gir. A) | https://www.youtube.com/@ImperiaNerazzurra (atenção à grafia; `@ImperiaNeroAzzurra` deu 404) | Canal oficial de imperianerazzurra.it. `/streams` tem várias “Diretta Live”, na amostra recente sobretudo como **visitante**. Em 22/11 o Imperia **jogava em casa** vs Bra (15:00 CET / 11:00 America/Sao_Paulo) e **não estava ao vivo** por volta das 11:34 — a partida do dia provavelmente foi para TV local ou não subiu neste canal. | Casa e, às vezes, fora; confirmar caso a caso | Idem |
| **Derthona** (Gir. A) | https://www.youtube.com/@DerthonaFbc1908 (o endereço antigo `/c/HSLDerthonaLive` cai neste canal) | Canal oficial (“Derthona Fbc 1908 Official”). `/streams` tem muitas lives de jogo completo (casa e fora, incluindo Coppa). Em 22/11 era **visitante** em Sestri Levante e não estava ao vivo. Não é garantia de *todo* jogo em casa de 2026/27, mas a prática de direta oficial está confirmada. | Casa e fora, quando o clube transmite | Idem |

**Como achar os outros:** no site ou Instagram do clube mandante da rodada, ou na programação semanal da LND (`lnd.it`). Se a partida da semana estiver na Vivo Azzurro / YouTube LND, o clube **não** deve colocar no canal próprio.

### Armênia — Fastex / Armenian Premier League e FFA
- **Armenian Premier League** — https://www.youtube.com/@Armenian_PL (nome no canal: Armenian Premier League; vídeos mais antigos ainda usam o nome Fastex Premier League). **Titular:** canal oficial da liga. **Ao vivo:** transmite **jogos completos** da Premier League armênia (há um arquivo regular de “Matchday N” no `/streams`). Às ~11:33 (America/Sao_Paulo) de 22/11/2026 estava **ao vivo** Pyunik x Sardarapat, 14ª rodada (`watch?v=SB38S93EuAc`, “918 watching”, oEmbed ok neste computador). No mesmo `/streams` também aparecia Alashkert x Noah (22/11/2026), sem badge de “assistindo” na hora da checagem — possivelmente o jogo das 20:00 da Armênia (13:00 America/Sao_Paulo); **não confirmado como live** nesse instante. **Frequência:** dias de rodada (evento), não é 24h. **Geo:** oEmbed com iframe funcionou neste computador; isso **não é um teste residencial no Brasil**. O handle `@FastexPremierLeague` deu 404; o canal atual é `@Armenian_PL`.
- **FFA TV Official** — https://www.youtube.com/@FFArmOfficial. **Titular:** Federação de Futebol da Armênia (ligado em ffa.am). **Ao vivo:** futsal e futebol amador da federação, não o pacote principal da Premier League de 11 (esse está em `@Armenian_PL`). Às 11:34 (America/Sao_Paulo) estava **ao vivo** o futsal Logikon x Van (`watch?v=M1nsVpveRYs`, oEmbed ok). **Não é** a liga profissional de campo. **Geo:** oEmbed ok neste computador; testar no Brasil.
- **FAST TV / Free News TV:** a imprensa e o site da FFA citaram FAST TV e, em ago/2026, Free News TV como vias da liga. **Não foi encontrado nesta passagem um handle YouTube verificado da FAST TV** (`@FastTvOfficial` existia, mas era um canal de carros, “Javier Tirado” — typo-squat, não usar). Free News TV no YouTube também não foi confirmado como titular. Para jogo completo, usar `@Armenian_PL`.

### Tailândia — Thai League e FA Thailand
- **Thai League Official** — https://www.youtube.com/@ThaiLeagueOfficial. **Titular:** a liga. **Ao vivo:** no `/streams` de 2026/27 o que aparece é o programa de estúdio **Thai League Mania**, não partidas completas. **Jogos completos da Thai League 1 2026/27 são pagos** (AIS PLAY / MONOMAX, segundo guias e o próprio AIS). Não estava ao vivo com jogo no momento da checagem. **Frequência:** lives de revista/programa; **não** usar este canal como “liga de graça no YouTube”. **Geo:** irrelevante para jogo completo no YT, porque o jogo não está aí.
- **FA Thailand** — https://www.youtube.com/@fathailand existe. Nesta passagem o `/live` e o `/streams` **não** mostraram partidas completas da liga nem uma live em andamento. Tratar como canal institucional da federação, **não verificado** como fonte de jogo completo.
- **AIS PLAY** no YouTube (`@AISPLAYOfficial`) era eSports nesta checagem, não a grade de futebol. O produto de jogos é o app/serviço pago AIS PLAY.

### Indonésia — BRI Super League, PSSI e Indosiar
A liga de elite foi rebatizada **BRI Super League 2026/27**. O official broadcaster (Emtek) é **Indosiar + Vidio**, em exclusividade segundo I.League e o próprio Indosiar. **Não há**, nesta passagem, live oficial de jogo completo da Super League no YouTube.
- **Indosiar** — https://www.youtube.com/@indosiar_ivm (o handle `@indosiar` deu 404). **Titular:** emissora oficial. A descrição do canal manda o espectador para **vidio.com** (“Tonton tayangan lengkap Indosiar di vidio.com”). O `/streams` tem lives religiosas (Salat, Sidang Isbat), não jogos da Super League. **Não usar** este YouTube como substituto do Vidio.
- **PSSI TV** — https://www.youtube.com/@PSSITV. **Titular:** Federação da Indonésia. `/streams` tem categorias de base (Piala Soeratin, EPA U18) e coletivas; **não** a Super League de profissionais. Não estava ao vivo com jogo da liga no momento da checagem. Event-only, base/institucional.
- Handles tentados e **não** confirmados como titular de jogo completo da Super League: `@ileagueid`, `@ileague_id`, `@vidio`, `@VidioIndonesia` (este último existia, mas o nome no canal era “Fdhil 1603” — não oficial). **Geo:** o pacote oficial é Indosiar (TV na Indonésia) e Vidio (app, territorial). Do Brasil, o caminho YouTube oficial de jogo completo **não foi encontrado**.

### Índia — Indian Super League, IFL (ex-I-League) e AIFF
- **MG Indian Super League** — https://www.youtube.com/@IndianSuperLeague. **Titular:** a liga (canal oficial; descrição “MG Indian Super League”). **Direitos 2026/27:** YouTube é parceiro digital **grátis** de **todos os 163 jogos**; Sony Sports Network na TV (80+ jogos); SonyLIV no pago (temporada completa). YouTube também foi anunciado para distribuição internacional (Business Standard, 08/10/2026). Às ~12:00 (America/Sao_Paulo) de 22/11/2026 estava **ao vivo** Churchill Brothers SC x Mohun Bagan SG (`watch?v=hI9tQwnCC18`, ~19 mil assistindo; o canal sobe também sinal em inglês/hindi e corte vertical). oEmbed ok neste computador — **não é teste residencial no Brasil**, mas não houve bloqueio aqui. **Frequência:** dias de rodada (out/2026–2027). Não é 24h. Evitar `@indsuperleague` / typo-squats.
- **AIFF / Indian Football** — https://www.youtube.com/@IndianFootball. **Titular:** All India Football Federation (canal oficial da federação e da seleção). `/streams` 2026/27: **Indian Women's League** (Lxme) e **I-League 3** (a AIFF anunciou que a I-League 3 2026/27 vai ao vivo neste canal). Não estava ao vivo no `/live` no momento da checagem (histórico recente de jogos completos). `@AiFFOfficial` / `@TheAIFF` não são este canal (typo-squat / 404).
- **Indian Football League (IFL, ex-I-League, 2ª divisão) 2026/27:** TV em DD Sports (todos) e Unite8 Sports (selecionados); digital em ZEE5 e WAVES; a imprensa (Sportstar, 30/10/2026) diz que todos os jogos também vão **grátis no YouTube da Unite8 Sports**. O handle oficial da Unite8 **não foi confirmado** nesta passagem (`@Unite8Sports` 404; `@Unite8SportsOfficial` era venda de handle). Marcar como **titular anunciado, URL do YouTube não verificada**.

### Venezuela — Liga FUTVE
- **URL:** https://www.youtube.com/@ligafutve (canal oficial da Liga FUTVE; descrição da temporada 2026).
- **Titular:** Liga FUTVE / aval da FVF. Contrato com YouTube renovado até 2027 (imprensa, fev/2025): 1ª e 2ª divisão, Copa Venezuela e feminino. Em 2026 a distribuição **não foi estável o ano inteiro** (houve rodadas só na LigaFUTVE App; TVES/Meridiano/IVC também pegam jogos no país). Fora da Venezuela, YouTube + app são a via gratuita usual; Fanatiz citado em alguns países.
- **Ao vivo:** `/streams` recente tem **jogos completos do Clausura 2026, fase final** (Metropolitanos–La Guaira, Táchira–Caracas, Carabobo–Portuguesa, Puerto Cabello–Monagas, etc.) e a Liga FUTVE Kids. Em 22/11/2026, ~12:03 (America/Sao_Paulo), `/live` era a **final Kids** Caracas x UCV (`watch?v=HjdrN3_guFc`, oEmbed ok) — não a 1ª divisão adulta naquele instante.
- **Frequência:** rodadas / fase final (evento). Não é 24h.
- **Geo:** oEmbed ok neste computador; a liga anuncia o YouTube como via internacional. Confirmar partida a partida (algumas só na app). A FVF institucional (`@FVF` etc.) **não** foi confirmada como canal de jogo (typo-squats).

### Outras ligas e federações oficiais (varredura complementar, 22/11/2026 ~12:03–12:06 America/Sao_Paulo)

Passagem **delimitada** (~20 min) depois do Jairo apontar que faltava, entre outras, a liga venezuelana. Handles conferidos; re-uploaders e typo-squats excluídos. **Não é um censo mundial.** Só entra o que foi verificado ou, se não, fica explícito. Já listados em outras secções (CazéTV, GOAT, LND, Canal 11, Armênia, Tailândia, Indonésia, Índia, estaduais BR) não se repetem em detalhe.

#### América do Sul (além da Venezuela)
| País | Canal oficial verificado | Jogo completo grátis no YouTube? | Ao vivo agora? | Notas |
|---|---|---|---|---|
| Peru | https://www.youtube.com/@L1MAX_ (L1MAX, titular da Liga 1 Te Apuesto) | **Em regra, não.** A descrição manda jogos completos e replays para a plataforma paga l1max.com / cabo. O `/streams` é sobretudo estúdio (*Hablemos de MAX*, *Al L1mite*). Há ao menos um título 2026 “Comerciantes Unidos vs Sport Boys EN VIVO para todo el mundo” (fecha 17 do Clausura) — possível janela grátis; **confirmar caso a caso** | Não | `@L1MAX` sem underscore era typo-squat |
| Equador | https://www.youtube.com/@ligaproecuador existe, mas o catálogo recente é highlights/arquivo, não a Serie A 2026. O ID `UC1nLI5ikeA9pQftBMAM9PMg` que circula como “LigaPro” é, nesta checagem, **tênis de mesa tcheco** — não usar | Serie A: típico Zapping (pago). Imprensa abr/2026: **alguns** jogos da Serie B grátis no YouTube da LigaPro (Showtime + Zapping). **Handle exato dessa grade não fechado aqui** | Não | `@Liga_Pro_Live` é outro produto (esports/GOTF) |
| Colômbia | https://www.youtube.com/@FCFOFICIAL (FCF, seleção: zona mista, não a liga). Dimayor: busca pública aponta `@divisionmayor1379`, mas o handle **deu 404** deste computador | Liga BetPlay é Win Sports (pago), não YT grátis da federação nesta passagem | Não | Canal Dimayor **não verificado** aqui |
| Paraguai | Canal da APF com jogo completo **não encontrado** (`@APFOficial` era associação paulista de fundações; `@APFofficial` era Mobile Legends) | Tigo Sports / TV local, em regra | Não | — |
| Uruguai | https://www.youtube.com/@AUFoficial (nome AUFTV; canal oficial). O produto de **vídeo** completo é auf.tv (plataforma própria) | No YouTube, o `/streams` 2026 é sobretudo **AUFTV Radio** (áudio das partidas da Liga AUF), não o sinal de TV | Não | Não tratar AUFTV YouTube como “jogo com imagens grátis” |
| Chile | TNT Sports Chile https://www.youtube.com/@TNTSportsCL é titular, mas a descrição manda a Liga de Primera para **TNT Sports no HBO Max**. `/streams`: coletivas, luta, celebrações — não a rodada | **Não** (pago/app) | Não | `@ANFP` puro era typo-squat |
| Argentina | https://www.youtube.com/@LigaProfesional (oficial da LPF/AFA): estúdio *LPF Show*, coletivas e **Torneo Proyección** (reserva), não a Liga Profissional principal. https://www.youtube.com/@tycsports (TyC Sports, titular de TV) tinha `/live` “River vs Lanús EN VIVO”, play-offs 2026 (`watch?v=nWOQ3pcNSl8`, oEmbed ok neste computador) | Elite: em regra TV/pago e possível **geo-block** fora da Argentina. O oEmbed da live do TyC **não garante** que o jogo toque no Brasil | TyC estava com live no título; **reprodução no BR não verificada** | Divisões de acesso (Nacional, Federal A) sem canal oficial de jogo completo confirmado nesta passagem |
| Bolívia | Canal oficial da FBF / División Profesional **não confirmado** (vários handles 404 ou genéricos) | Não verificado | Não | — |

#### América Central e Caribe
| País / órgão | Canal | Jogo completo no YT? | Notas |
|---|---|---|---|
| Costa Rica (UNAFUT) | https://www.youtube.com/@UNAFUT existe e é o órgão da liga | **Não** nesta passagem (`/streams`: hino e programa “La Voz de UNAFUT”) | Elite costuma ir para TV local (Teletica etc.) |
| Panamá, Guatemala, Honduras, El Salvador, Nicarágua, Jamaica, Trinidad | Handles óbvios não bateram ou eram typo-squats | Não verificado | Precisa de uma segunda passagem pelos sites das federações |
| Concacaf | https://www.youtube.com/@concacaf | Sorteios / institucional nesta checagem, não a liga doméstica | — |

#### Europa, Ásia e África (além do que já está nas secções acima)
Já cobertos com jogo completo oficial: Canal 11 (PT), LND/Serie D (IT), Armenian Premier League, ISL da Índia, I-League 3 e IWL no `@IndianFootball`. Nesta extensão:
- A maior parte das **ligas-top europeias e asiáticas** (J.League, K League, A-League, PSL, etc.) nos canais oficiais apareceu como highlights, media day ou institucional — o jogo completo está em TV/app pagos.
- Handles tentados e **não** confirmados como titular de jogo completo: muitas federações africanas e europeias menores (Irlanda, País de Gales, Malta, Ilhas Faroé, Estônia, etc.) deram 404 ou typo-squat. Gibraltar FA (`@GibraltarFA`) existe, mas o que vimos foram gols, não a temporada inteira.
- Malaysian Football League (`@MalaysianFootballLeague`) tem lives antigas de copa (2023) no histórico; **hábito 2026 não conferido**.
- AFC (`@TheAFC`) e CAF: institucional / seleções, não o campeonato doméstico semanal.

Essa lista deve crescer com pedidos pontuais (como a FUTVE). Não inventar handle.

### Espanha (RFEF / Tercera)
Não foi encontrada, nesta passagem rápida, uma grade oficial equivalente à da LND ou do Canal 11 (um canal da federação com jogos semanais no YouTube). Clubes da Tercera/Segunda Federación às vezes transmitem no YouTube próprio, mas isso exigiria varredura clube a clube e não foi feita.

## Basquete

### FIBA
- **URL:** https://www.youtube.com/@FIBA (youtube.com/fiba)
- **Titular:** Federação Internacional de Basquete
- **Ao vivo:** transmite provas selecionadas (ex.: pré-olímpico feminino 2026; no dia da checagem o `/live` abria EuroCup Women). Muitos jogos oficiais vão para o Courtside 1891 ou TV local. oEmbed da live do dia veio incompleto.
- **Frequência:** evento (janelas de copa/pré-olímpico/EuroCup pontual).
- **Geo:** varia por competição; pode fechar no Brasil se houver direito local.

### EuroLeague
- **URL:** https://www.youtube.com/@euroleague
- **Titular:** Euroleague Basketball
- **Ao vivo:** o próprio canal manda as partidas para o **EuroLeague TV** (serviço pago). No YouTube o uso típico é highlights, não a temporada inteira de graça. `/live` não estava em jogo no momento da checagem.
- **Frequência:** highlights frequentes; live de jogo, se houver, é pontual.
- **Geo:** o produto pago tem regras próprias.

### NBA (canal global)
- **URL:** https://www.youtube.com/@NBA
- **Titular:** NBA
- **Ao vivo:** sobretudo highlights e programas. Jogos de graça no Brasil estão no **NBA Brasil**. League Pass / ESPN / Prime cobrem o restante. `/live` não estava em jogo na checagem.
- **Frequência:** conteúdo diário; jogo completo é exceção neste canal.
- **Geo:** forte variação por país.

## Tênis

### ATP Tour
- **URL:** https://www.youtube.com/@ATPTour
- **Titular:** ATP
- **Ao vivo:** highlights e, no dia da checagem, **treino ao vivo** do Nitto ATP Finals (oEmbed ok). As partidas do circuito principal costumam estar no Tennis TV / direitos locais, não neste canal de graça.
- **Frequência:** evento pontual (treinos, talvez alguns Challenger/exibições).
- **Geo:** varia.

### ATP Challenger
- **URL:** https://www.youtube.com/@ATPChallenger
- **Titular:** ATP (canal lançado em 2026, anúncio no site da ATP)
- **Ao vivo:** canal oficial do circuito Challenger (highlights e ação do tour; lives selecionadas conforme o anúncio). Não estava ao vivo na checagem.
- **Frequência:** evento, ao longo do calendário Challenger.
- **Geo:** conferir torneio a torneio.

### WTA
- **URL:** https://www.youtube.com/@WTA
- **Titular:** WTA
- **Ao vivo:** highlights e alguns replays; o circuito principal costuma ser TV/streaming pago. `/live` não estava em jogo na checagem. A CazéTV anunciou torneios da WTA a partir de 2027 no Brasil — aí o lugar da live em português deve ser a CazéTV, não o canal global da WTA.
- **Frequência:** evento raro neste canal.
- **Geo:** varia.

## Vôlei

### Volleyball World (FIVB)
- **URL:** https://www.youtube.com/@volleyballworld
- **Titular:** Volleyball World / FIVB
- **Ao vivo:** canal oficial mundial (melhores momentos e algumas competições). `@FIVB` **não** é este canal (página de terceiros). VNL e Mundiais em geral têm direito local / Volleyball World TV.
- **Frequência:** evento.
- **Geo:** forte variação; no Brasil a Superliga é Globo/ge, não este canal.

## Atletismo

### World Athletics
- **URL:** https://www.youtube.com/@WorldAthletics
- **Titular:** World Athletics
- **Ao vivo:** canal oficial; algumas etapas e o Mundial podem ir ao YouTube ou ao World Athletics+ (site), conforme o evento e o país. Não estava ao vivo na checagem.
- **Frequência:** evento (Diamond League / mundiais / indoor).
- **Geo:** varia; pode haver blackout no Brasil.

## Jogos Olímpicos

### Olympic Games
- **URL:** https://www.youtube.com/@Olympics
- **Titular:** CIO
- **Ao vivo:** o canal oficial mantém uma aba de lives e transmite **provas de qualificatório / conteúdos** quando o CIO é o distribuidor digital. Os Jogos em si, no Brasil, pertencem à emissora local. `/live` não estava em prova no momento da checagem.
- **Frequência:** evento (ciclo olímpico e qualificatórios).
- **Geo:** muitos conteúdos liberados mundialmente; provas com direito local são bloqueadas.

## Automobilismo (internacional)

### FORMULA 1
- **URL:** https://www.youtube.com/@Formula1 (`UCd8iY-kEHtaB8qt8MH--zGw`)
- **Titular:** Formula 1
- **Ao vivo:** canal oficial de highlights, bastidores e programas. **Não transmite a corrida completa** (isso é F1 TV / Band no Brasil). `/live` não estava em sessão no momento da checagem.
- **Frequência:** conteúdo frequente; corrida ao vivo, não.
- **Geo:** highlights em geral globais.

### MotoGP
- **URL:** https://www.youtube.com/@motogp
- **Titular:** Dorna / MotoGP
- **Ao vivo:** mesmo padrão da F1 — highlights oficiais; a prova completa é serviço pago / TV. Sem live no momento da checagem.
- **Frequência:** highlights; corrida ao vivo, não (neste canal).
- **Geo:** varia.

## Surfe, ação, rugby, plataforma

### World Surf League
- **URL:** https://www.youtube.com/@wsl
- **Titular:** WSL
- **Ao vivo:** algumas etapas/finals no YouTube. O próprio canal avisa que, a partir das quartas em certos eventos, a cobertura nos EUA vai para o site/app da WSL e ESPN+. No dia da checagem o `/live` apontava o finals day do Pacifico Surf Open Cerritos; oEmbed incompleto.
- **Frequência:** evento (janela da etapa).
- **Geo:** CT nos EUA e outras etapas podem fechar no YouTube.

### Red Bull
- **URL:** https://www.youtube.com/@redbull
- **Titular:** Red Bull
- **Ao vivo:** muitas lives de esportes de ação, aviação, esportes radicais e alguns eventos próprios (event-only). Não estava ao vivo na checagem. Não substitui direitos de F1/futebol.
- **Frequência:** evento.
- **Geo:** em geral amplo, mas pode variar.

### World Rugby
- **URL:** https://www.youtube.com/@WorldRugby
- **Titular:** World Rugby
- **Ao vivo:** canal oficial; algumas janelas de qualificatórios / mundiais de menor porte podem ir ao YouTube. Copas principais em geral são TV local.
- **Frequência:** evento.
- **Geo:** varia.

### DAZN (canal no YouTube)
- **URL:** https://www.youtube.com/@DAZN
- **Titular:** DAZN
- **Ao vivo:** canal institucional (cortes, trailers). O catálogo **FIFA+ grátis** e as lives da DAZN estão no **app/site da DAZN**, não como grade contínua deste YouTube. Não usar este canal como “DAZN de graça no Tela”.
- **Frequência:** raro como jogo completo.
- **Geo:** o app DAZN é territorial.

### NFL (canal global)
- **URL:** https://www.youtube.com/@NFL
- **Titular:** NFL
- **Ao vivo:** highlights oficiais. Jogos completos: YouTube TV / Sunday Ticket nos EUA; no Brasil, no dia da checagem, um jogo completo estava na **ge tv**.
- **Frequência:** highlights diários; jogo neste canal é exceção.
- **Geo:** forte.

---

# 3. Contagens (desta passagem)

Números aproximados, só do que foi **verificado** (canal existe e o papel de direito/live foi checado). Não é “todos os canais de esporte do YouTube”.

| Grupo | Canais oficiais listados | Destes, com live de jogo/prova de forma regular ou confirmada | Só highlights / live rara ou institucional |
|---|---:|---:|---:|
| Nacionais | 20 | 14 claros (CazéTV, ge tv, N Sports, TNT, SportyNet, Jovem Pan, GOAT, Paulistão, NBB, FPB, NBA Brasil, Vôlei Brasil, Stock Car, Flamengo TV no NBB) | CBF, NFL Brasil, UFC Brasil (PPV no Paramount+), Time Brasil (ciclos), Palmeiras (depende do jogo), Band (estúdio + Stock Car) |
| Internacionais | 30 (Serie D: LND + 5 clubes; Canal 11; Armênia `@Armenian_PL` + FFA; Thai League Official + FA Thailand; Indosiar + PSSI TV) | 11+ com live de jogo recorrente ou confirmada (LND, Piacenza, Gela, Sanremese, Imperia com ressalvas, Derthona, Canal 11, Armenian Premier League, FFA em futsal/amador, FIBA selecionado, ATP Challenger, WSL/Red Bull em eventos) | FIFA, CONMEBOL, Olympics, NBA/NFL/F1/MotoGP/EuroLeague/WTA/ATP principal, DAZN YouTube, Thai League Official (só programa, jogo completo é pago), Indosiar/PSSI TV YouTube (Super League está no Vidio/Indosiar TV) |

**24h no YouTube:** nenhum dos canais acima foi confirmado como linear 24 horas de esporte no YouTube. Os que mais “parecem TV” (CazéTV, N Sports, ge tv, SportyNet) ainda entram e saem do ar a cada evento. Programas de estúdio (Band, Jovem Pan) têm grade, mas não preenchem 24h.

**Só no evento (a regra):** todos os canais de jogo. É o comportamento esperado no Tela: a maior parte do tempo a entrada vai aparecer como offline.

## Embed no Tela (quando houver grupo YouTube)

Nas lives testadas de CazéTV, ge tv, N Sports, NBB, TNT, Band, GOAT, SportyNet, NBA Brasil, Piacenza, LND (Teramo e Serie C Femminile), Armenian Premier League, FFA TV (futsal) e ATP Tour, o oEmbed devolveu `html` com `youtube.com/embed/...`. FIBA, WSL e Flamengo devolveram oEmbed mais pobre. Mesmo com oEmbed 200, o YouTube pode pedir login, mostrar anúncio, ou bloquear por país. A recomendação já combinada com o Jairo permanece: o caminho mais estável é **abrir no app do YouTube** (conta Premium, se ele tiver). Não extrair o fluxo.

## O que não entrar numa lista “oficial”

- Canais “Brasileirão ao vivo”, “assistir F1 grátis”, compilados de gols 24h, watch-along sem direito.
- Handles typo (`@F1` ≠ `@Formula1`).
- Assumir que o canal oficial de um clube da Série A brasileira transmite o jogo do Brasileirão com imagem — na maioria das vezes é pré-jogo, bastidores ou narração.

## Fontes principais (além das páginas do YouTube, 22/11/2026)

- LND / Vivo Azzurro TV (comunicados de set–nov 2026) e sites oficiais de Sanremese e Piacenza
- LNB (NBB 2026/27), CBV, FPF, FPB, COB
- Anúncios CazéTV / LiveMode, FIFA, CONMEBOL+GOAT, WBD/TNT Sports, Jovem Pan + Bundesliga, NBA Brasil, FPF/Canal 11, ATP Tour (canal Challenger 2026)
- Checagem direta de `/live` e `https://www.youtube.com/oembed?url=...` neste dia

## Adicionado depois (pedido do Jairo)
- **Canal Gol Brasil** — oficial, detém direitos (site canalgolbr.com.br). +1.000 jogos/ano grátis no YouTube: UEFA Conference League 2026/27, pré-Europa League, ligas da Sérvia, Dinamarca, Suíça, Noruega, República Tcheca, A-League (3 jogos/semana), Copa da Liga Escocesa, futsal (Brasileiro, Copa Nordeste, Liga Espanhola, Libertadores Fem.), Libertadores Feminina, beach soccer, futebol 7. Event-only. Handle do YouTube a confirmar no build.

---

# Atualização 22/11/2026, 11:26–11:34 (America/Sao_Paulo)

Pedido do Jairo: todos os clubes da Serie D 2026/27 cujo YouTube oficial estivesse **ao vivo agora** ou que transmitam jogos em casa; incluir as lives simultâneas da LND (`/streams`); e canais oficiais de futebol da Armênia, Tailândia e Indonésia (titulares de direitos, se transmitem jogo completo, se abre do Brasil). O app Tela **não foi alterado**. Nenhum fluxo foi extraído.

## Método (Serie D, hoje é 13ª jornada)

1. Grade de domingo 22/11 (casas da 13ª), a partir da guia da LND (20/11/2026) e seried24.com. Os anticipi de sábado (Borgosesia-Biellese, Scanzorosciate-Chievo, Triestina-Brian Lignano) já tinham sido jogados e não entraram na varredura de “ao vivo agora”.
2. Para cada mandante de domingo (~78), tentativa de handle oficial + `/live`. Confirmação extra de canais já conhecidos (Piacenza, Imperia, Sanremese, Derthona) e de IDs oficiais achados depois (Fezzanese `UCX9oHvQN7eO-ROXzW17wmBQ` = `@USDFezzanese`; Crema `@ACCrema-lr4ur`).
3. Lives simultâneas da LND lidas em `@legadilettanti/streams` (layout novo `lockupMetadataViewModel` + “N assistindo”). A aba `/live` sozinha **não basta**.
4. Isto **não** é um inventário dos 162 clubes da temporada. Só os mandantes de hoje + os três clubes já conhecidos que hoje jogavam fora (Sanremese, Derthona) e a LND. Clubes que transmitem em casa mas não jogavam hoje podem ter ficado de fora.

Horários da rodada (CET = America/Sao_Paulo + 4h neste domingo): a maioria 14:30 CET / 10:30 BRT; alguns 15:00 CET / 11:00 BRT; Fezzanese-Sanremese 15:30 CET / 11:30 BRT; Gela 16:00 CET / 12:00 BRT; Martina-Brindisi 17:00 CET / 13:00 BRT. Às 11:34 BRT, os jogos das 14:30 e 15:00 CET já estavam em andamento.

## Ao vivo AGORA (Serie D + lives simultâneas da LND)

Confirmado de novo às 11:34 (America/Sao_Paulo):

| Clube / canal | Jogo | URL | oEmbed |
|---|---|---|---|
| **LND** (`@legadilettanti`) | Serie D, Gir. F, 13ª: **Teramo x Ancona** (escolha oficial da jornada) | https://www.youtube.com/watch?v=podFjuWjgYg | Sim |
| **Piacenza** (`@PiacenzaCalcio`) | Serie D, Gir. B, 13ª: **Piacenza x Villa Valle** (casa) | https://www.youtube.com/watch?v=jUA8FHnec1w | Sim |

Também no ar no **mesmo** canal da LND (não é Serie D):

| Canal | Jogo | URL | oEmbed |
|---|---|---|---|
| LND | Serie C Femminile, 6ª: Salernitana x S. Antonio Abate | https://www.youtube.com/watch?v=zoIU3k7W92I | Sim |

**Próximo, ainda não ao vivo:** Gela Calcio (`@GelaCalcio`) — Gela x Nuova Igea Virtus, Gir. I, 13ª, agendado para **12:00 (America/Sao_Paulo)** / 16:00 CET: https://www.youtube.com/watch?v=zyHdvOXeYMc

Nenhum outro mandante de domingo teve `/live` oficial em andamento nesta varredura. Isso não prova que não exista um canal com handle incomum que tenha escapado; os que encontramos e eram oficiais estavam offline (ou só com highlights).

## Transmitem (ou já transmitiram) jogo em casa, mas não estavam ao vivo agora

Verificados, oficiais:

| Clube | URL | Situação hoje | Evidência de direta |
|---|---|---|---|
| **Gela** (Gir. I, mandante) | https://www.youtube.com/@GelaCalcio | Jogo de hoje **agendado** para 12:00 (America/Sao_Paulo), ainda não no ar | O próprio canal anuncia diretas em casa; arquivo 2026/27 de partidas no `/streams` |
| **Sanremese** (Gir. A, visitante em Fezzanese) | https://www.youtube.com/@sanremesecalcio933 | Não ao vivo (não era mandante) | Site do clube anuncia “Diretta su YouTube” nos jogos em casa; arquivo com jogos completos |
| **Imperia** (Gir. A, mandante vs Bra) | https://www.youtube.com/@ImperiaNerazzurra | **Mandante hoje e mesmo assim offline** por volta das 11:34 BRT (o jogo das 15:00 CET já devia estar rolando) | Canal oficial; `/streams` com “Diretta Live” (amostra recente sobretudo como visitante). Hoje a casa provavelmente foi para TV local, ou não subiu no YT |
| **Derthona** (Gir. A, visitante em Sestri Levante) | https://www.youtube.com/@DerthonaFbc1908 | Não ao vivo (não era mandante) | Canal oficial; muitas lives de jogo completo (casa e fora, Coppa inclusive) |

### Oficiais, mas só highlights / síntese (não listar como “transmite o jogo”)

- **USD Fezzanese** (`@USDFezzanese`) — canal oficial, mandante hoje vs Sanremese; `/streams` é highlights e entrevistas, `/live` não estava ao vivo.
- **AC Crema 1908** (`@ACCrema-lr4ur`) — oficial; síntese e entrevistas, não jogo completo.
- **Pro Palazzolo** (`@ProPalazzolo`) — oficial; highlights e “parole del mister”.

### Indício de direta, **não verificado** como jogo completo de Serie D 2026/27

- **Modica Calcio** (`@ModicaCalcio`) — oficial (“Modica Calcio 1932”); há pelo menos “2 Tempo Integrale” vs Enna. Mandante hoje vs Avola, **não ao vivo**. Frequência 2026/27 não confirmada.
- **Cjarlins Muzane** (`@CjarlinsMuzane`) — oficial; vídeos de giornata (alguns de rodadas altas, talvez temporada anterior). Duração (90 min vs corte) **não conferida**. Mandante hoje, não ao vivo.
- **U.S. Palmese 1912** (`@USPALMESE1912`) — oficial; arquivo de jogos da **Eccellenza**. Mandante hoje vs Gravina, não ao vivo. **Não verificado** se passou a transmitir a Serie D 2026/27.
- **Asti** (`@asticalcio`) e **Nibbiano & Valtidone** (`@NibbianoValtidone`) — handles plausíveis e vídeos com placar; **não verificado** se são jogo completo ou resumo, nem se o hábito vale para 2026/27. Mandantes hoje, não ao vivo.

Siena-Sasso Marconi (hoje) foi indicada pela imprensa local na **Canale 3 Toscana** (site/app da emissora), não no YouTube do clube — exemplo da exceção da regra LND (partida vendida a TV local credenciada).

Vários handles “óbvios” **não** eram o clube (`@lucchese` é marca de sapatos; `@siena` pessoa; `@enna` canal coreano de gimbal; `@LicataCalcio1931` tinha vídeo alheio; etc.). Não usar handle no chute.

## Armênia, Tailândia, Indonésia (titulares oficiais)

Ver secções correspondentes em Internacionais > Futebol, acima. Resumo:

| País | Canal oficial | O que transmite no YouTube | Jogo completo? | Do Brasil? |
|---|---|---|---|---|
| Armênia | https://www.youtube.com/@Armenian_PL (Armenian Premier League) | Jogos da Premier League (ex-Fastex). **Ao vivo** às ~11:33 BRT: Pyunik x Sardarapat, 14ª (`watch?v=SB38S93EuAc`, oEmbed ok). Alashkert x Noah (22/11) estava no `/streams` sem “assistindo” — não confirmado como live na hora | Sim, a liga | oEmbed ok neste computador; **não é teste residencial no BR** |
| Armênia | https://www.youtube.com/@FFArmOfficial (FFA TV Official) | Futsal e amador da federação. **Ao vivo** às 11:34 BRT: Logikon x Van (futsal, `watch?v=M1nsVpveRYs`, oEmbed ok) | Sim, mas **não** a Premier League de campo | Idem |
| Tailândia | https://www.youtube.com/@ThaiLeagueOfficial | Programa *Thai League Mania* (estúdio) | **Não** (Thai League 1 2026/27 é paga: AIS PLAY / MONOMAX) | Jogo completo não está no YT |
| Tailândia | https://www.youtube.com/@fathailand | Canal da federação existe; nesta passagem sem live e sem catálogo claro de jogos completos | **Não verificado** | — |
| Indonésia | https://www.youtube.com/@indosiar_ivm (Indosiar; `@indosiar` 404) | Lives institucionais/religiosas; a descrição manda o conteúdo completo para **vidio.com** | **Não** a Super League no YT. Direitos 2026/27: Indosiar TV + Vidio (Emtek), exclusivos | Pacote oficial não é YouTube |
| Indonésia | https://www.youtube.com/@PSSITV (PSSI TV) | Base (Piala Soeratin, EPA U18) e coletivas, não a Super League profissional | Jogos de base, não a liga de elite | oEmbed não testado em live da liga (não havia) |

Excluídos: re-uploaders; `@FastTvOfficial` (não é a FAST TV da Armênia); `@VidioIndonesia` (não oficial).

## Fontes desta atualização

- https://www.youtube.com/@legadilettanti/streams e páginas `/live` dos clubes (22/11/2026, 11:26–11:34 America/Sao_Paulo)
- Guia LND da 13ª jornada (lnd.it, 20/11/2026) e seried24.com; setecalcio.it para Siena/Canale 3 Toscana
- oEmbed público das lives listadas
- Canais `@Armenian_PL`, `@FFArmOfficial`, `@ThaiLeagueOfficial`, `@indosiar_ivm`, `@PSSITV`; I.League / Indosiar sobre o broadcaster 2026/27; AIS sobre a Thai League paga

---

# Atualização 22/11/2026, 11:56–12:06 (America/Sao_Paulo) — federações, Índia, LNFTV e varredura extra

Pedido do Jairo: estaduais nos canais das 27 federações; depois Índia e LNFTV; depois a lacuna da Liga FUTVE e um passeio mais largo por ligas oficiais. O app Tela **não foi alterado**. Nenhum fluxo foi extraído.

- Tabela das 27 UFs, Índia, LNFTV, CBFSTV, CBSB TV e a varredura complementar estão nas secções correspondentes acima.
- Lives reconfirmadas neste bloco (oEmbed ok, salvo upcoming): Paulista F Sub-17, Taça Rio Sub-20, Copa Rio Sub-14, final do Mineiro Feminino, Copa MS, playout LNF Cresol, ISL Churchill Brothers x Mohun Bagan, FUTVE Kids. CBFSTV tinha semifinal do Brasileiro de Futsal agendada.
- A varredura internacional foi **deliberadamente limitada**. Onde o handle oficial de jogo completo não fechou, está marcado como não verificado — não completar com chute.

---

# Atualização 22/11/2026, ~16:50 (America/Sao_Paulo) — German Football e Metrópoles Esportes

Pedido do Jairo para a **próxima atualização** do Tela (ainda sem bump de versão / APK). Entraram em `assets/youtube.m3u`. Nenhum fluxo foi extraído.

## German Football — `@germanfootball` — Esportes Mundo — `/live`

- Título do canal: **German Football**. ID `UC7am34-1rGU_ky1vWYnoOJQ`. HTTP 200.
- Titular: **Deutscher Fußball-Bund e.V. (DFB)**. A descrição chama o canal de “official international home of the German Football Association (DFB) on YouTube”, com impressum do DFB-Campus (Kennedyallee 274, Frankfurt), presidente Bernd Neuendorf, e links para [dfb.de](https://www.dfb.de/en/en-start/).
- A [Social Media Policy](https://www.dfb.de/en/social-media-policy) da DFB lista explicitamente **“German Football (International – Facebook, X, Instagram, YouTube)”** como conta do DFB e.V. Um comunicado da própria DFB (26/09/2023, [dfb.de](https://www.dfb.de/news/detail/neue-internationale-medienrechtvertraege-fuer-den-dfb-pokal-255266)) cita o “YouTube-Kanal des DFB (‘German Football’)” para lives e on-demand selecionados.
- Conteúdo legítimo (não é re-uploader): seleções alemãs, DFB-Pokal, **3. Liga** e outras competições da DFB. Em 22/11/2026, `/live` estava no jogo oficial da 3. Liga 2026/27 **MSV Duisburg vs FC Hansa Rostock** (`watch?v=vU-Tk4Pw5IM`).
- **Não confundir** com `@DFB` (`UCfMo0xj-sbdzHuzxvKdu1hw`), o “DFB Channel” em alemão, também oficial (listado à parte na mesma policy). Não foi incluído neste pedido. Também **não** é o canal `@Bundesliga` (direitos da Bundesliga; no Brasil a JP anunciou jogos da I e da II). German Football é o canal internacional da federação, não o da liga.
- Handle: `@germanfootball` (YouTube também aceita `@GermanFootball`, mesmo canal). Variantes `@german_football`, `@germanfootball_`, `@GermanFootballOfficial` deram 404.

## Metrópoles Esportes — `@metropolesesportes` — Esportes Brasil — `/streams`

- Título do canal: **Metrópoles Esportes**. ID `UC8RrjoT8ovQ43Le7qvHuoMA`. HTTP 200.
- Braço esportivo do portal [Metrópoles](https://www.metropoles.com/esportes/): a descrição é “Canal do Metrópoles dedicado aos vídeos e transmissões das principais competições esportivas do Brasil” e aponta para metropoles.com/esportes/. A página do canal lista canais irmãos (Metrópoles, Metrópoles Entretê, Rádio Metrópoles, etc.).
- Direitos oficiais, anunciados no próprio site: Série D junto à **CBF**, pelo segundo ano (2025 e 2026; [matéria de 06/03/2026](https://www.metropoles.com/esportes/pelo-2o-ano-seguido-metropoles-esportes-adquire-direitos-da-serie-d) — até 20 jogos por rodada no YouTube, grátis); Copa Paraíba 2026 com a FPF ([20/10/2026](https://www.metropoles.com/esportes/metropoles-esportes-fecha-acordo-com-a-fpf-e-transmitira-copa-paraiba-2026)); também estaduais (Candango, Catarinense, Paulistão A2/A3, etc.) e Copa do Brasil de Futsal.
- Em 22/11/2026, `/live` estava no jogo oficial **Esporte x Serra Branca, Copa Paraíba 2026** (`watch?v=KSXkX9I4fYM`). Usamos **`/streams`** porque o canal costuma ter várias diretas simultâneas (ex.: 20 jogos por rodada da Série D).
- **Não usar `@metropoles`** (canal alheio “K a n e k i k e n”, ID `UCmWCJT9UtdaYluQ67o3RwJQ`). O canal de notícias oficial do grupo é **Metrópoles** / `@MetrópolesTV` (`UC9mdw2mmn49ZuqGOpSri7Fw`, também ligado em metropoles.com/esportes como `/c/MetrópolesTV`) — irmão, não o de esportes. `@tvmetropoles` é outro canal, não oficial. Variantes `@metropolesesporte`, `@metropoles_esportes` deram 404.

---

# Atualização 22/11/2026, ~22:20 (America/Sao_Paulo) — NicaSports e TVMAX Panamá

Pedido do Jairo para a **próxima atualização** do Tela (ainda sem bump de versão / APK). Entraram em `assets/youtube.m3u`, grupo Esportes Mundo. Nenhum fluxo foi extraído.

## NicaSports — `@NicaSportsTV` — Esportes Mundo — `/live`

- Título do canal: **NicaSports**. ID `UCexwV89Wi7cvUZ9yKobFYRg`. HTTP 200. Vanity oficial `@NicaSportsTV` (YouTube também aceita `@nicasportstv`, mesmo canal).
- Titular: canal esportivo nicaraguense com site oficial [nicasports.tv](https://nicasports.tv/), que aponta diretamente para `https://www.youtube.com/@NicaSportsTV`. A descrição das lives cita “Sitio web oficial: https://nicasports.tv”, além de Facebook `/NicaSports`, Instagram `/nicasports.tv` e Kick `/nicasports`. Sede em Bolonia, Managua (`info@nicasports.tv`). O site apresenta-se como meio multiplataforma (TV/cabo: Tigo, Claro, IBW, Telecable, Casavisión) e lista parceiros como FENIFUT, Liga Primera, Comité Olímpico, IND e Canal 6.
- Conteúdo legítimo (não é re-uploader): em 22/11/2026, `/live` estava no jogo oficial da **Liga Primera**, Torneo Apertura 2026, jornada 17, **Diriangén FC vs Managua FC** (`watch?v=8aEIDCE3LNE`).
- **Não usar `@nicasports` nem `@NicaSports`** (404). Também 404: `@nicasportstv_`, `@nicasports.tv`, `@NicaSportsOficial`.

## TVMAX Panamá — `@TVMAXPANAMAYT` — Esportes Mundo — `/live`

- Título do canal: **TVMAX PANAMÁ**. ID `UC1ESp-VpmbrmKHmQIu_NOMQ`. HTTP 200.
- Titular: canal esportivo do grupo **TVN Panamá**. A descrição aponta para [tvmax-9.com](https://www.tvmax-9.com/) (redireciona a [tvn-2.com/tvmax/](https://www.tvn-2.com/tvmax/)), Facebook `/TVMaxPanama`, Instagram `/tvmaxdeporte`, Twitter `/tvnpanama`. O próprio “SUSCRÍBETE” das lives usa `https://bit.ly/TVMAXPanamaYT`, que redireciona para este mesmo ID `UC1ESp-VpmbrmKHmQIu_NOMQ`.
- O site do grupo anuncia transmissões no “canal de YouTube TVMAX PANAMÁ”: semifinal da **LPF** Tauro vs Plaza Amador (Apertura 2026, [21–22/11/2026](https://www.tvn-2.com/tvmax/lpf/tauro-fc-vs-plaza-amador-en-vivo-lpf-semifinales-torneo-apertura-2026-resultado-partido-ida-panama-futbol_1_2272245.html)), Mundial Sub-17, Mundial de Béisbol U23, Copa Nestlé, etc.
- Conteúdo legítimo: em 22/11/2026 à noite, `/live` estava exatamente no clássico oficial **Tauro FC vs Plaza Amador**, semifinal do Apertura 2026 da LPF (`watch?v=HNKCfvNG4Zk`), o jogo que o site do TVN indicou para o YouTube.
- **Não usar `@TVMAX`** — é o canal norueguês **MAX** da SBS Discovery (`UCBRL4t5nxE2FPl-6kkeU3Pw`, max.no). `@tvmaxpanama`, `@TVMAXPANAMA`, `@tvmaxpanamaoficial`, `@TVMAX9`, `@tvmaxdeportes` deram 404.
- O rodapé de tvn-2.com aponta para o canal irmão de **notícias** `@TVNNoticiasYT` (`UC_r4iEfF8Nx6IAIZydux7yg`), não o de esportes. `@TVNPanama` (`UCu92OPEt1QKX439UNtjKApw`) é outro canal, não o de TVMAX. A descrição do TVMAX cita ligas europeias como parte da grade **de TV**; no YouTube o que vimos nesta checagem são eventos oficiais panamenhos (LPF, seleções), não re-uploads dessas ligas.

---

# Atualização 22/11/2026, ~22:25 (America/Sao_Paulo) — IVC Networks

Pedido do Jairo para a **próxima atualização** do Tela (ainda sem bump de versão / APK). Entrou em `assets/youtube.m3u`, grupo Esportes Mundo, ao lado de Liga FUTVE. Nenhum fluxo foi extraído.

## IVC Networks — `@IVCNetworks` — Esportes Mundo — `/live`

- Título do canal: **IVC Networks**. ID `UCz22gaAIPdIfkYOSXYG6bqQ`. HTTP 200. Vanity oficial `@IVCNetworks` (YouTube também aceita `@ivcnetworks`, mesmo canal).
- Titular: canal de TV paga venezuelano do **Grupo Ole Communications** (operado com Ole Distribution). A descrição do YouTube cita “el respaldo de Grupo Ole Communications, pioneros en la TV paga en Latinoamérica”, e-mails `mipublicidadenivc@ivcnetworks.com` e `ivcnetworks@vcmedios.com`, WhatsApp +58, e o site [www.ivcnetworks.com](https://www.ivcnetworks.com/). O [Linktree oficial](https://linktr.ee/ivcnetworks) aponta para `https://www.youtube.com/@IVCNetworks` e as redes Instagram/Facebook/TikTok `@ivcnetworks`, X `@IVCNetworks` / `@IVCNetworksVE` e LinkedIn `/company/ivcnetworks` (homepage listada: ivcnetworks.com).
- **Nota:** em 22/11/2026 o site www.ivcnetworks.com estava fora do ar (HTTP 530 / falha TLS). A identificação não depende só dele: o Linktree, a página do YouTube e o anúncio da liga bastam.
- Direitos oficiais: em 11/08/2026 a própria [Liga FUTVE](https://ligafutve.org/torneo-clausura-de-la-liga-futve-llega-a-la-pantalla-de-ivc/) anunciou o acordo com IVC Networks (assinado por Ernesto Müller e o diretor-geral Jaime Ross) para transmitir o Torneo Clausura 2026 (“el partido de la semana”) e pediu para seguir `@ivcnetworks`. O Instagram do canal também anunciou jogos da fase final da FUTVE “a través de la pantalla de IVC y en nuestro canal de YouTube.” Também tem histórico de LVBP / Série do Caribe na grade de TV. O canal da liga (`@ligafutve`) já está na lista do Tela; IVC é o emissor de TV, não um re-uploader da liga.
- Conteúdo desta noite: `/live` estava na produção própria **“Celebración de Campeones | Caravana Héroes del Clásico Mundial 2026”** (`watch?v=phJBId9krYA`), recepção da seleção venezuelana do Clásico Mundial de Béisbol — não é reenvio de sinal alheio.
- **Não usar `@ivc`** (canal pessoal “ivcvideo”, ID `UCrH53nfKA6RPgzP8YmfmRFQ`) nem `@ivcnetwork` no singular (canal vazio “IVCNetwork”, ID `UChTIaFP_cVhFbGiF4CK43PQ`). `@IVCNetworksVE` e `@ivcplay` deram 404.

