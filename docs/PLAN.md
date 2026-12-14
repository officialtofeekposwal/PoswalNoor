# PoswalNoor all-in-one app: roadmap aur plan

Dec 14, 2026 · Tofeek Poswal

PoswalNoor v3 scratch se bana online-first Android app hai: Home pe namaz, phir Quran, aur Hadith aur Library baad ke releases me. Plan teen releases me bata hai, har ek ke screens, tech, data, tests aur pass hone ke numbers ke saath. Andaza: 12 ghante/hafta par lagbhag 28 hafte (6-7 mahine).

## Quality scorecard (Naya)

Pichhle round me maine is plan ko lagbhag 9/10 kaha tha, jo zyada tha. Neeche ke weighted framework par pehle wala plan **5.4/10** banta hai. Tumhara 2/10 bhi kuch kathor tha, par asli kami sahi pakdi: execution, documentation aur security ki kami.

| Area | Weight | Pehle | Ab | Kyun |
| --- | --- | --- | --- | --- |
| 12 stages ka coverage | 20 | 11 | 17 | Pehle launch aur post-launch gayab the, Play prep patli thi. Ab sab 12 ka map hai. Research abhi sirf paper par hai |
| 6 POVs ka coverage | 15 | 8 | 12.5 | Practising Muslim aur privacy POV ke liye specific cheezein joodin. Asli users se validate nahi hua |
| Technical quality | 15 | 9 | 12.5 | DB schema, API contracts, target API 36 aur desugaring ka fix. Docs abhi likhe nahi gaye |
| UI/UX aur accessibility | 10 | 6.5 | 8.5 | User journey, a11y aur i18n checklist. Wireframes abhi bane nahi |
| Islamic content aur licensing | 10 | 5 | 7.5 | Source register, repo rule wapas. Fonts aur Collections ka license, content reviewer baaki |
| Security aur privacy | 10 | 4 | 7.5 | Permission audit, network inventory, retention policy. Privacy policy abhi likhi nahi |
| Testing aur QA | 10 | 6 | 8 | Edge-case matrix, measurable targets. Asli device numbers nahi |
| Execution clarity aur docs | 10 | 4 | 8.5 | Acceptance criteria, docs set, Claude Code guide. Docs abhi sirf list me hain |
| **Total** | **100** | **53.5** | **82** | **5.4/10 se 8.2/10** |

**Ab ka score 8.2/10 hai, 10 nahi.** Is round mein brand tokens (contrast verified), UI/UX interior, motion rules, Worker design aur timeline buffer jode, isse 1.5 point badha. Baaki points paper se nahi aate: wireframes/prototype, asli users ka test, device par measurements, Play policy ka poora padhna, fonts ka license, aur docs ka asal me likha jana. Aakhri section me ye gaps honestly likhe hain.

## 12 stages ka map (Naya)

Har stage: objective, existing kya hai (is doc ka kaun sa section), kya naya joda, priority, deliverable aur done-when. Existing sections nahi hataye; sirf neeche likhi corrections aur naye sections joode. Priority: Critical (bina iske release nahi), High, Medium.

| # | Stage | Objective | Existing | Naya | Priority | Deliverable | Done when |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Idea aur research | Tay karo app kiske liye aur kyun alag | Product, Design | 5 user interviews, competitor audit (ads, permissions, alarm reliability, size) | High | 1-page research note, 3 personas | 5 interviews, top 5 pain points likhe |
| 2 | Scope aur strategy | v1.0/1.1/1.2 ki seema | Scope aur timeline | Non-goals, priority labels, decision log | Critical | `docs/DECISIONS.md` | Har feature ka release aur priority tay |
| 3 | Content aur permissions | Content aur Android permissions ka saaf hisaab | Content rules, Data | Source register, permission audit, repo rule wapas, font licenses, juz data apna JSON, content review | Critical | `docs/CONTENT_SOURCES.md`, `docs/PERMISSIONS.md` | Har source, font, permission ki ek verified row |
| 4 | Roadmap aur milestones | Sahi order aur gates | Roadmap | Release gates, dependency order, buffer | Critical | Release gates table | Har gate measurable |
| 5 | UI/UX design | Saaf, accessible, consistent | Design system, Onboarding, Home | User journey, a11y aur i18n checklist, prototype test | Critical | Prototype, `docs/DESIGN_SYSTEM.md` | 5 me se 4 log flows bina madad ke kar lein |
| 6 | Technical setup | Build karne layak neev | Tech architecture | Target API 36, desugaring, DB schema, API contracts, signing, secrets | Critical | Repo, CI green, `docs/ARCHITECTURE.md` | Clean clone se ek command me build aur test |
| 7 | Development | Feature banana | Roadmap phases | Definition of Done, Claude Code workflow | High | Har phase ka chalne wala build | DoD checklist har feature par |
| 8 | Testing aur QA | Bharosa | Testing | Edge-case matrix, device matrix, performance targets | Critical | `docs/TESTING.md`, test reports | Release gates pass |
| 9 | Closed beta | Asli users se validate | Roadmap Phase 3 | Play ki closed-test shart (12 testers, 14 din), feedback form, anjaan testers | Critical | Beta report | Beta ke numbers pass |
| 10 | Play Store prep | Policy aur listing | Data Safety ka zikr | Privacy policy URL, content rating, target API 36, AAB, screenshots, exact-alarm check | Critical | Store listing, privacy policy | Pre-launch report saaf |
| 11 | Launch | Dheere aur surakshit | Nahi tha | Staged rollout, monitoring, rollback plan | High | Launch checklist | 10%, 50%, 100% bina blocker |
| 12 | Post-launch | Chalte rehna | Nahi tha | Content refresh schedule, bug triage, release notes, support email | Medium | `docs/RELEASE_NOTES.md`, `docs/TROUBLESHOOTING.md` | Pehle 30 din ka review |

## 6 POVs ka check (Naya)

| POV | Kya chahiye | Pehle se | Naya fix | Priority |
| --- | --- | --- | --- | --- |
| Ordinary user | Seedhi namaz timing, simple UI, apni bhasha | Home, onboarding | Phone ki language se shuru, pehle 3 din ka hint, kam jargon | Critical |
| Practising Muslim ya student | Authentic text, saaf source, Asr (Hanafi/Standard), Hijri, grade | Source line, Asr toggle, Explained Hadith | Content review (doosra padhne wala), galti report ka raasta, tafsir ke translator/source har sheet me, Hijri ke baare me moon-sighting note | Critical |
| Privacy-conscious | No ads, kam permissions, data device par | No analytics, coarse location | Permission audit, network inventory, retention policy, online search opt-in, policy aur app ka match | Critical |
| Power user | Tez search, export, multi-translation, backup | Search, export, 2-3 translations | Export/import ka test, storage manager (downloads), koi naya feature nahi | Medium |
| UI/UX designer | Consistency, tokens, states | Design system | A11y spec, RTL review, component docs | High |
| Developer | Maintainable, testable, secure | Architecture | Decision log, schema, contracts, lint, secrets handling | High |

## Scope aur timeline

Ek saath sab kuch banane ke bajaye teen releases. Har release akele me poora, saaf aur use karne layak ho.

| Release | Isme kya | Hafte | Ghante |
| --- | --- | --- | --- |
| v1.0 Namaz aur Quran | Onboarding, Home (namaz, alarm, Hijri), Quran (Surah/Juz reader, translations, tafsir, bookmarks, offline download), More (settings, saved, credits) | 17 | \~210 |
| v1.1 Hadith aur tools | Hadith (Explained Hadith, collections, search), Hisnul Muslim, Tasbih, Qibla, widgets | 6 | \~70 |
| v1.2 Library aur audio | IslamHouse Library, Quran audio, share cards, Calendar, UI ki aur languages | 5 | \~60 |

Kul lagbhag 28 hafte (6-7 mahine) 12 ghante/hafta par. Ye andaza bina AI coding madad ke hai; madad se 25-30% kam lag sakta hai, par device testing aur beta ka samay nahi ghatta. Pariksha ke hafte ke liye har 6 hafte me 1 hafta buffer rakho.

**v1.0 me nahi:** Mushaf/Page mode (604 pages ke layout aur special fonts alag bada kaam hai), hifz coach, streaks, planners, web companion, AI chat.

**Scope freeze:** koi naya feature aaye to ek purana nikalo ya agle release me daalo. Is rule ke bina 28 hafte 50 ho jate hain.

## Product: tabs aur ⋮ menu

Tab bar me sirf wahi tabs jo us release me ready hon. v1.0 me 3 tabs, phir ek-ek badhta hai.

| Tab | Release | Sections |
| --- | --- | --- |
| Home | v1.0 | Agli namaz, aaj ke 6 waqt, ek daily ayah card |
| Quran | v1.0 | Surah/Juz list, reader, translations, tafsir, bookmarks, search |
| Hadith | v1.1 | Explained Hadith, collections, search, saved |
| Library | v1.2 | IslamHouse books, audio, video, language filter |
| More | v1.0 | Language, theme, downloads, saved, tools (Duas, Tasbih, Qibla, Calendar), credits, privacy |

Har screen pe sirf padhne layak cheez. Baaki sab uske ⋮ menu me. ⋮ tab dikhe jab item tap ya long-press se select ho, har row pe hamesha nahi, warna lambi surah me clutter ho jata hai. Sabse zyada use hone wale 2 kaam (bookmark, share) ka long-press shortcut bhi do, aur pehle 3 din ek chhota hint dikhao.

| Jagah | Screen par bas itna | ⋮ menu me | Release |
| --- | --- | --- | --- |
| Agli namaz card | Naam, waqt, countdown | Alarm on/off, is namaz ka waqt adjust, calculation method, location badlo | v1.0 |
| Ayah | Arabic + ek translation + chhoti source line | Translation badlo ya 2-3 saath dekho, tafsir, bookmark, note, copy, share (poora text), is vishay ki hadith dhundo (v1.1), audio (v1.2) | v1.0 |
| Surah ya Juz row | Naam, ayah ginti | Offline download, last read se shuru | v1.0 |
| Translation chooser | Language ke hisaab se list, search, recent | Translator aur version ki jaankari, offline download, hatao | v1.0 |
| Hadith card | Hadith + grade + chhoti source line | Explanation, dusri language me dekho, save, copy, share, galti report | v1.1 |
| Dua (Hisnul Muslim) | Arabic + translation | Bookmark, copy, share, counter ke saath padho | v1.1 |
| Tasbih | Bada counter | Reset, target set, vibration on/off | v1.1 |
| Library item | Title, author, language | Page kholo, download, link share, is author ke aur materials | v1.2 |
| Saved (More) | Bookmarks aur notes | Markdown ya JSON me export, folder me daalo, hatao | v1.0 |

**Differentiation (Naya):** competitors ki copy nahi, ye 6 cheezein measurable banao. Muslim Pro, Pillars jaise apps ke baare me research file ke dave maine verify nahi kiye, isliye unhe doc me fact ki tarah nahi likha.

| Kya | PoswalNoor kya karega | Saabit kaise hoga |
| --- | --- | --- |
| Ad-free | Koi ad SDK nahi, Quran/Hadith ke paas koi third-party content nahi | CI dependency check me ad SDK zero |
| Privacy-first | Account nahi, analytics nahi, location sirf device par | Network inventory me sirf content hosts |
| Reliable alerts | Exact alarm flow, reboot recovery, battery guide, Test alarm | 5 devices, 3 din, 95% se zyada 1 min ke andar |
| Authentic, sourced content | Har card pe source line aur version, text bina badlav, galti report | Text-integrity test 100% |
| Minimal UI | ⋮ menu, ek daily card, tab bar release ke saath badhta | Usability test 5 me se 4 |
| Free essentials | Koi paywall nahi | Release gate me check |

## Onboarding aur key flows

Onboarding 3 screens se zyada nahi. Har permission tab maango jab uska matlab samajh aaye.

| Screen | Kya poochho | Skip |
| --- | --- | --- |
| 1. Bhasha | "Meri bhasha": ek choice jo UI aur default translation dono set kare. "Alag chunein" link se UI aur translation alag. Search box aur recent languages | Nahi, phone ki language default |
| 2. Location | City search ya "meri location use karo" (coarse). Country se calculation method suggest, Asr: Standard ya Hanafi | "Baad me": Home pe "Location set karo" card dikhe |
| 3. Alert | "Namaz ki alert chahiye?" Haan par notification aur exact alarm permission ka seedha matlab batao | "Abhi nahi": More me baad me on kar sako |

| Flow | Taps | Raasta |
| --- | --- | --- |
| Agli namaz dekhna | 0 | App kholo |
| Pichhla padha hua ayah kholna | 1 | Quran tab, "Continue" |
| Nayi surah kholna | 3 | Quran tab, surah, padho |
| Translation badalna | 3 | Ayah tap, ⋮, translation chuno |
| Bookmark | 2 | Ayah tap, bookmark (ya long-press) |
| Namaz alarm on/off | 2 | Namaz card ⋮, alarm |
| Hadith dhundna (v1.1) | 3 | Search, likho, result |

Ye taps ka target usability test me naapna hai (testing section).

**Poori user journey (Naya)**

| Stage | Kya hota hai | Safal jab | Fail par |
| --- | --- | --- | --- |
| 1. Pehla open | Splash nahi, seedha onboarding, bhasha phone se | 3 screens 60 second me | Har screen pe skip ya back |
| 2. Location | Matlab batao, coarse location maango | Sahi city set | Deny par city search, Home pe banner |
| 3. Pehla prayer setup | Method auto, Asr choice, aaj ke waqt ka preview, Test alarm | User bole "waqt sahi hai" | Galat lage to method badalne ka link |
| 4. Roz ka use | Home pe agli namaz, alarm time par | Alarm 1 min ke andar | Edge-case table (Prayer engine ke neeche) |
| 5. Quran padhna | Quran tab, Continue, surah, ayah, ⋮ | 3 taps | Content na aaye to cache ya retry |
| 6. Bookmark aur progress | Last read auto-save, bookmark, note | Restart ke baad wahi jagah | DB corrupt ho to recovery (neeche) |
| 7. Offline | Download for offline, "Offline" label | Airplane mode me padh sake | Adhoora download resume ho |
| 8. Settings | Language, theme, font, method, minutes adjust, export | Badlav turant dikhe | "Default par wapas" option |
| 9. Lautne wala user | Continue, naya content chupchap refresh | Koi popup nahi | Refresh fail ho to chup raho |

## Home screen

Home pe ek hi sawal ka jawab: agli namaz kab hai. Baaki sab chhota aur neeche.

```markdown
[ City ▾ ]        [ Hijri date ]

        AGLI NAMAZ
        ASR   04:12 PM
        1h 25m baaki                      [⋮]

 Fajr  Sunrise  Dhuhr  [Asr]  Maghrib  Isha     (ek line, abhi wali highlight)

  Aaj ka ayah
  (poora ayah + ek translation + source line)  [⋮]
```

- Daily card sirf **ek**: v1.0 me ayah, v1.1 se ayah aur hadith baari-baari. "Continue reading" Quran tab me rahe, Home pe nahi.
- Tools (Duas, Tasbih, Qibla, Calendar) v1.1 se **ek chhoti row** me, max 4 icons. v1.0 me Home pe koi tool icon nahi. (Sudhaar: pehle Qibla v1.0 Home par likha tha, par scope table me wo v1.1 hai. Qibla me sensor calibration aur alag testing lagti hai, isliye v1.1 rakha.)
- Isha ke baad card agli subah ka Fajr dikhaye. Countdown har minute update.
- Card tap karo to poore din aur mahine ka timetable khule.
- Location na ho to hero card ki jagah "Location set karo" ka ek button.
- Background rang ya animation waqt ke saath badalne wali cheez v1.0 me nahi.

## Quran reader

v1.0 me Surah list, Juz list aur ek continuous reader. Mushaf/Page mode baad me.

| Cheez | Source | Note |
| --- | --- | --- |
| Arabic text, translations | QuranEnc API: `translation/sura/{key}/{n}` (har row me `arabic_text`) | Ek surah ek call, phir cache |
| Tafsir | QuranEnc ki tafsir keys (jaise `hindi_mokhtasar`, `urdu_saadi`) | Har language me nahi, jis me nahi uska menu item chhupao |
| Juz, hizb, sajda, ayah ginti | Apna JSON (juz, hizb, sajda ki tay shuda shuruaat), do alag sources se cross-check. Tanzil ke metadata page par license nahi likha mila, isliye us par depend nahi | QuranEnc ke surah/ayah endpoints me juz/page map nahi dikha. Source tay karo aur uska license padho |
| Audio (v1.2) | IslamHouse Quran recitations (`quran/get-sura-recitations`) | Media3 se stream |

**Reader ka behaviour**

- Surah ke upar Bismillah header, har ayah ke aage number marker, ayah tap par select aur ⋮.
- 1-3 translations saath; translation ki language ke hisaab se text direction alag (Urdu RTL, Hindi LTR).
- Scroll karte waqt upar ki bar chhup jaye, upar scroll par wapas.
- Last read position har ayah par save, "Continue" Quran tab me.
- Settings sheet: Arabic size 20-44sp (default 28), translation 14-24sp (default 16), line spacing, theme.
- Text copy ya share me hamesha poora ayah, aadha nahi.

**Performance budget** (CI aur device par naapna hai)

| Metric | Target | Kaise |
| --- | --- | --- |
| Cold start | 2 second se kam (3 GB RAM phone) | Macrobenchmark |
| Al-Baqarah scroll, 3 translations on | 60 fps, jank 1% se kam | Macrobenchmark |
| Local search | 300 ms se kam | Benchmark test |
| Base APK | 30 MB se kam | CI size check |
| Surah load (cache se) | 100 ms se kam | Benchmark test |

**Fonts:** Arabic (Uthmani ya Amiri), Urdu (Noto Nastaliq) aur Devanagari ko pehle hafte me ek test screen pe teen phones par render karke dekho: ligature, line height aur matra cut. Nastaliq font bhari hota hai, to size budget me gino aur sirf zaroori weights rakho.

## Design system

Style: calm, minimal, bada Arabic text. Material 3 base par PoswalNoor brand palette (Midnight Navy, Deep Teal, Soft Ivory, Champagne Gold). Sirf do theme: Light aur Dark (pehli baar device ke mode ke hisaab se, phir user ki choice). Sepia aur AMOLED hata diye. Contrast WCAG formula se calculate kiye hain (normal text ke liye 4.5:1 chahiye). Poora kit: PoswalNoor\_BrandKit\_v2.zip.

| Role | Light | Dark |
| --- | --- | --- |
| Background | #F5F1E8 Soft Ivory | #101B2D Midnight Navy |
| Surface (cards) | #FFFFFF | #142238 (teal card: #164E52) |
| Text | #172235 (14.2:1) | #F2EFE6 (15.0:1) |
| Secondary text | #536174 (5.6:1) | #8B96A5 Slate (5.8:1; teal card par #C3CCD6, 5.8:1) |
| Primary (buttons) | #164E52 Deep Teal, white text (9.4:1) | #83B4AE (7.5:1), text #101B2D |
| Link | #2F6F6B (5.2:1) | #83B4AE |
| Gold (text/icon) | #80590B (5.6:1; surfaceVariant par 5.1:1) | #D6B979 (9.1:1) |
| Border, switch track (outline) | #827A68 (3.8:1) | #667A9E (4.0:1) |
| Gold (sirf sajawat) | #C6A765 (2.0:1, text kabhi nahi) | n/a |
| Error | #B3261E (5.8:1) | #F2B8B5 (10.1:1) |

Brand kit ke 3 rang light theme par text ke liye fail the: Slate #8B96A5 (2.7:1), Muted Teal #6C9B98 (2.8:1), Champagne Gold #D6B979 (1.7:1). Light mein unki jagah upar wale rang use honge. Fixed tokens `tokens.json` mein hain.

| Cheez | Faisla |
| --- | --- |
| Arabic | Uthmani ya Amiri, 28sp (20-44), line height 1.8 |
| Translation | 16sp (14-24), line height 1.5, Urdu/Hindi ke liye Noto fonts |
| UI font | Noto Sans (har script ka fallback), body 16, title 20, source line 12 |
| Spacing | 4dp grid, card radius 16, chip radius 12, elevation 0-2 |
| Touch | Kam se kam 48dp |
| Motion | 150-250 ms, halke transitions, reader me koi animation nahi |
| RTL | Arabic aur Urdu me layout, icons aur swipe direction mirror, sirf text nahi |
| Accessibility | TalkBack label ("Surah Baqarah, ayah 5"), 200% font scale, rang akele se matlab nahi |

| State | Kya dikhao |
| --- | --- |
| Loading | Pehle cache ka content turant, na ho to skeleton rows |
| Offline | Cache ka content aur chhota "Offline" label |
| API error | Cache ka content rahe, upar retry button |
| Khaali bookmarks | Ek line aur bookmark kaise karte hain |
| Is language me tafsir nahi | Menu item chhupao, ya nazdeeki language suggest |
| Location nahi | Hero card ki jagah "Location set karo" |

**Accessibility aur i18n (Naya)**

| Cheez | Standard | Kaise check |
| --- | --- | --- |
| TalkBack | Har control ka `contentDescription`. Ayah ka padhne ka order: Arabic, phir translation. ⋮ ka label "Aur options". Countdown har second announce nahi, sirf minute badalne par | 7 flows TalkBack se |
| Font scale | 200% par koi text kata nahi, screen scroll ho | Font scale 2.0 par screenshot test |
| Touch target | Kam se kam 48dp | Accessibility Scanner |
| Contrast | Text 4.5:1, icons 3:1 (upar ki rang table) | Scanner plus calculation |
| Rang akele se matlab nahi | Abhi wali namaz ko bold plus marker, sirf rang nahi | Design review |
| RTL | Arabic aur Urdu content hamesha RTL, UI mirror, icons aur swipe bhi | RTL screenshot tests |
| Reduce motion | System animation scale ka sammaan | Manual test |
| Display sizes | Chhota phone (360dp), bada phone, tablet/foldable par reader ki width 600dp tak | 3 emulators |
| UI languages | **v1.0: English aur Hindi.** Urdu aur Arabic UI v1.2 me | Pseudo-locale aur Hindi screenshot tests |

Sudhaar ka karan: pehle plan me Hindi UI v1.2 me tha, par onboarding ka pehla screen hi bhasha poochta hai, aur tumhara pehla audience Hindi bolne wala hai. Isliye Hindi v1.0 me aayi. Content ki languages (translations) alag cheez hai aur wo API se aati hain.

## Brand aur design reference alignment (Naya)

Aapke brand kit aur showcase image ko plan se milaya. Jahan alag the, ye faisla liya:

| Brand kit / image | Plan ka faisla |
| --- | --- |
| Bottom nav: Home, Qibla, Library, More | Tabs release ke hisaab se: v1.0 Home, Quran, More; Hadith v1.1; Library v1.2. Qibla Home ke tool tile se (v1.1) |
| Home par 6 quick tiles | Maximum 4, v1.1 se. v1.0 mein koi nahi |
| Onboarding 4-5 screens | 3 screens: language, location (method auto), alerts |
| Recommended for you, universal search, extra categories (Fiqh, History...) | Baad mein. Category tab tab dikhegi jab us language mein sach mein content ho |
| Light, Dark, System (DESIGN 7.14) vs sirf 2 themes (section 14) | Sirf Light aur Dark; pehli baar device follow |
| Glass effect | Sirf bottom bar aur next-prayer card; asli blur Android 12+ par, neeche solid translucent fill. Quran/Hadith text ke peeche kabhi nahi |
| Light Home ka background art | Reference image sirf 142x208 px hai, use nahi ho sakta. Original high-res (1080x1350+) chahiye, WebP, 200 KB ke aas-paas |
| Wordmark font | Abhi final nahi (Lora, Cormorant Garamond, Playfair). Licence check baaki |
| Onboarding mein insaan ki silhouette | Optional. Abstract masjid wala version tayyar rakhein |

## UI/UX interior: har screen ka andar ka design (Naya)

Showcase image ke screens ko plan ke hisaab se structure kiya. Har screen par: kya dikhta hai, 3-dot menu mein kya, aur kaunsa motion.

| Screen | Andar kya (top se neeche) | ⋮ menu | Motion |
| --- | --- | --- | --- |
| Splash | Logo, tagline, chhota loader | n/a | Logo fade + halka scale (400 ms); chand halka tair-ta hai. Agar data ready hai to 1 second se pehle Home par |
| Onboarding (3) | Illustration, ek line, ek button, dots | Skip | Pages ke beech slide + illustration parallax; dot indicator morph |
| Home | Greeting + shehar, Next prayer card (naam, waqt, countdown, progress ring), aaj ke 5 waqt ki patti, Daily ayah. v1.1 se 4 tool tiles | Card par: Method badlo, Alarm on/off, Share | Countdown har second sirf text badalta hai; ring smooth arc; prayer badalne par card cross-fade |
| Prayer Times | Tareekh (Hijri bhi), 6 waqt ki list, agla waqt highlighted, method aur Asr setting neeche | Tareekh badlo, Method, Notification per prayer | Highlight row slide karti hai; alarm toggle par chhota bounce |
| Quran | Continue Reading, Surah list, Bookmarks, Juz index, Search (tabs ya chips) | Sort, Translation badlo, Font size | List item press par halka scale; Continue Reading par shared-element transition reader tak |
| Quran reader | Sirf Arabic + translation, upar chhota bar | Bookmark, Share ayah, Copy, Tafsir, Settings | Bar scroll par chhup-ta hai; bookmark par fill animation; ayah tap par halka highlight |
| Hadith (v1.1) | Kitab ka card, Browse, categories | Language, Save | Card press feedback, list stagger (sirf pehli baar) |
| Library (v1.2) | Tabs (Books, Articles, Audio, Video) sirf jahan content ho, list rows | Sort, Download, Share | Tab indicator slide; download progress ring |
| More | Settings, Language, Theme, About, Sources | n/a | Standard |

Interaction rules:

- Har screen par ek hi primary action. Bahut kuch ek saath nahi.
- Loading par spinner nahi, shimmer skeleton (card ki shape ka). Cache ho to turant dikhao.
- Empty aur error state: ek line + ek button (Retry / Download). Dar dene wale ya technical messages nahi.
- Bottom bar ke tabs ke beech switch par state bachi rahe (scroll position, search).
- Back gesture predictive back ke saath (Android 14+).

## Animation aur smoothness plan (Naya)

Honest baat: "bilkul lag nahi" ka 100% guarantee koi app nahi de sakta, kyunki sasta phone, kam RAM aur background load aapke control mein nahi. Isliye target number hai jise hum naap sakte hain: frame time budget 16.7 ms (60 Hz) ya 8.3 ms (120 Hz), aur release se pehle low-end phone par test.

**Motion ke rules (animation zyada, lekin matlab ke saath):**

| Rule | Detail |
| --- | --- |
| Kam se kam 1 animation har screen par, zyada nahi har cheez par | Har animation ka kaam ho: jagah dikhana, feedback dena, ya state badalna. Sirf sajawat wali animation Home aur splash tak |
| Time | Chhote feedback 100-150 ms, transitions 250-300 ms, badi screen change 350 ms se zyada nahi |
| Easing | Ek hi curve poori app mein (decelerate in, accelerate out), alag alag nahi |
| Kya animate karein | Sirf transform, alpha aur color. Width/height/padding animate nahi karni (layout dobara chalta hai, lag aata hai) |
| Quran/Hadith reader | Padhte waqt koi chalti animation nahi. Sirf bar ka chhupna aur bookmark |
| Reduce motion | Agar user ne system mein animations band ki hain to sab animations band ya seedhe fade; app ka apna "Reduce motion" switch bhi |
| Low-end devices | Kam RAM wale phone par blur band, parallax band, durations chhoti |

**Lag-free banane ke technical kaam:**

| Kaam | Kaise |
| --- | --- |
| Recomposition kam | State ko chhota rakho, `remember`, `derivedStateOf`, stable data classes; animation values ko lambda modifier (`graphicsLayer {}`, `offset {}`) se padho taaki sirf draw phase chale |
| Lists | `LazyColumn` mein `key` aur `contentType`; Quran ke liye surah ka ayah data pehle se split, bade items ek hi composable mein na bharna; Room se `Paging` ya window mein load |
| Main thread khali | Database, JSON, prayer calculation, file kaam sab `Dispatchers.IO/Default` par; main par sirf UI |
| Startup | Baseline Profile (compile hone se pehle hi hot code tayyar), splash par kuch bhaari kaam nahi, content.db lazy |
| Images | Home background WebP, size ke hisaab se decode; Coil se cache; avatar/icons vector |
| Blur/glass | Sirf 2 jagah, API 31+, aur sirf jab device capable ho; warna solid fill |
| Build | R8 full mode release mein, debug build par kabhi performance mat naapo |
| Naapna | Macrobenchmark (startup, scroll jank), JankStats debug mein, Perfetto jab koi screen atke |

**Release se pehle pass karne ke number (khud ke test phone par naapne hain):**

- Cold start: 5 s Play ki limit se bahut neeche, target 1.5 s.
- Quran list scroll: jank frames 1% se kam.
- Home countdown chalte waqt CPU spike nahi (recomposition count dekho Layout Inspector se).
- Sabse purane phone par (API 24-26, 2-3 GB RAM) poora flow test.
- Animation scale 0x aur 1x dono par app theek chale.

Tooling: Compose animation APIs (`animate*AsState`, `AnimatedContent`, `Crossfade`, shared element transition) kaafi hain. Lottie sirf agar designer ne asli animation file di ho, nahi to extra dependency aur size ka kharcha hai.

**Motion tokens (ek jagah, poori app mein wahi):**

| Token | Duration | Easing | Kahan |
| --- | --- | --- | --- |
| `motion.feedback` | 100 ms | standard | Button press, toggle, bookmark fill |
| `motion.enter` | 250 ms | decelerate | Card/list ka dikhna, sheet khulna |
| `motion.exit` | 200 ms | accelerate | Dismiss, sheet band |
| `motion.screen` | 300 ms | emphasized (decelerate) | Screen transition, shared element |
| `motion.hero` | 400 ms | emphasized | Splash logo, onboarding pages (sirf yahin) |
| `motion.stagger` | 30 ms har item, max 6 items | decelerate | List ka pehli baar dikhna, baad mein nahi |
| `motion.countdown` | 1 s tick, ring 250 ms | linear | Home next-prayer card |

Ye values shuruaati hain (Material motion ke aam range ke hisaab se, mere chune hue). Asli phone par dekh kar badal sakte hain, lekin ek hi jagah (`MotionTokens.kt` in `:core:design`) se badlein. Reduce motion on ho to sab `motion.*` 0 ya seedhe fade.

## Tech architecture

Naya repo (`PoswalNoor-v3`), purana v2.0.0 sirf reference ke liye. Kit ka importer starter data banane ke kaam aayega, baaki code naya.

| Layer | Choice |
| --- | --- |
| UI | Kotlin, Jetpack Compose (BOM), Material 3 |
| SDK | minSdk 24, targetSdk latest |
| Architecture | MVVM + unidirectional data flow (StateFlow), Repository, single source of truth = Room |
| DI, navigation | Hilt, Navigation Compose (type-safe routes) |
| Network | Retrofit/OkHttp + kotlinx.serialization |
| Storage | Room (+ FTS5 search), DataStore (settings) |
| Background | WorkManager (downloads, refresh), AlarmManager (prayer) |
| Prayer times | Adhan (open-source Kotlin/Java library) |
| Widgets, media | Glance (widgets, v1.1), Media3 (audio, v1.2) |

**Modules:** `:app`, `:core:design`, `:core:model`, `:core:network`, `:core:database`, `:core:data`, `:core:prayer`, `:feature:home`, `:feature:quran`, `:feature:more`, aur baad me `:feature:hadith`, `:feature:library`. Chhote modules se build tez aur features alag rehte hain.

**CI (GitHub Actions):** build, ktlint/detekt, unit tests, Compose screenshot tests (Paparazzi), APK size check, text-integrity test (data section dekho). Release signing key secrets me.

**UI ki languages:** `strings.xml` per language, translation ke liye Crowdin ya Weblate (open-source ke liye free plans check karo). Pehle Hindi, Urdu, Arabic.

**Technical sudhaar (Naya, verify kiye gaye)**

- **Target API 36.** Google Play ne phones aur tablets ke liye naye apps aur updates ko Android 16 (API 36) target karne ko kaha tha, deadline 31 August 2026 (extension 1 November 2026 tak). Ab ye lagoo hai, to "targetSdk latest" ko API 36 likho aur Play Console me confirm karo.
- **Adhan library.** `adhan-kotlin` (MIT) java.time par chalti hai, to minSdk 24 ke saath `coreLibraryDesugaring` on karo (library API 26 ya desugaring maangti hai). README ke hisaab se methods: MWL, Egyptian, Karachi, Umm al-Qura, Dubai, Qatar, Kuwait, Moon Sighting Committee, Singapore, North America, Turkey. High-latitude: middle of night, seventh of night, twilight angle. Version pin karo aur Asr (Hanafi/Shafi) setting integration ke time confirm karo.

**Documentation set (Naya)**

| File | Kya hoga | Kab |
| --- | --- | --- |
| `README.md`, `docs/SETUP.md` | Clean clone se build aur run | Phase 0 |
| `docs/ARCHITECTURE.md` | Modules, data flow | Phase 0 |
| `docs/DECISIONS.md` | Decision log (kya, kyun, kab) | Phase 0, chalta rahe |
| `docs/API_CONTRACTS.md` | Endpoints, sample JSON fixtures, error handling | Phase 0-2 |
| `docs/DATABASE.md` | Schema (neeche), migrations | Phase 1-2 |
| `docs/DESIGN_SYSTEM.md` | Tokens, components, a11y | Phase 0 |
| `docs/CONTENT_SOURCES.md` | Har source ka license aur verify ki date | Phase 0 |
| `docs/PERMISSIONS.md` | Har permission ka karan | Phase 1 |
| `docs/TESTING.md` | Test pyramid, device matrix, manual checklists | Phase 1 |
| `docs/TROUBLESHOOTING.md` | "Alarm nahi baja", "content nahi khula" jaise masle | v1.0 se pehle |
| `docs/RELEASE_NOTES.md` | Har release ke badlav | Har release |
| Privacy policy (public URL) | App ke asli behaviour se match | Phase 3 |

**Database schema (Naya):** do alag databases. `content.db` kabhi bhi mita ke dobara ban sakti hai. `user.db` keemti hai aur backup hoti hai.

| DB | Table | Columns |
| --- | --- | --- |
| content | `quran_translation` | key (PK), title, language, version, fetched\_at |
| content | `quran_ayah` | translation\_key, surah, ayah, arabic, translation, footnotes. PK (translation\_key, surah, ayah) |
| content | `quran_surah_hash` | translation\_key, surah, sha256 |
| content | `hadith` | lang, id, title, hadeeth, explanation, attribution, grade, fetched\_at. PK (lang, id) |
| content | `hadith_category` | lang, id, parent\_id, title |
| content | `search_fts` (FTS5) | Quran aur hadith ka search text |
| content | `library_item` (v1.2) | id, lang, type, title, author, translator, page\_url, fetched\_at |
| user | `bookmark` | id, kind, ref, created\_at |
| user | `note` | id, kind, ref, text, updated\_at |
| user | `reading_progress` | kind, ref, updated\_at |
| user | `download_job` | translation\_key, state, progress |

Settings (language, theme, method, font) DataStore me rahengi.

## Data aur backend

Flow: Screen → Repository → Room cache → (khaali ya purana ho to) API → cache update. Content hamesha pehle cache se turant dikhta hai. Internet ki permission ke saath privacy promise ab "no ads, no analytics, no account" ban jata hai; README, Play Data Safety aur privacy policy me ye likho.

| Cheez | Faisla |
| --- | --- |
| Proxy | Patla Cloudflare Worker jo QuranEnc, HadeethEnc, IslamHouse ke responses edge par cache kare (TTL 7 din, stale-while-revalidate). IslamHouse ki public key bhi yahin. Free tier se shuru, limits check karo. Proxy fail ho to app seedha API try kare |
| Remote config | Ek chhota JSON (Worker ya GitHub Pages): kaun sa endpoint band/chalu, refresh interval, minimum app version |
| Parsing | `ignoreUnknownKeys`, nullable fields, `coerceInputValues`. Har endpoint ka sample JSON fixture banao aur contract tests chalao, taaki API badle to test toote, users ka app nahi |
| Quran cache rule | `translations/list` ka version har 7 din dekho. Badla to us translation ke saare rows hata ke naye lo, do versions mix nahi |
| Hadith cache rule | HadeethEnc me version field nahi hai, to har row ke saath `fetched_at`. 30 din ya app update par refresh, aur hadith ki kul ginti badle to re-sync |
| Integrity | Har surah payload ka SHA-256 save. Test: 114 surah aur 6,236 ayah. Bundled starter data ka checksum build me verify |
| Starter bundle | Arabic Quran, English aur Hindi/Urdu ek-ek translation, cities list. Pehli baar bina internet ke bhi app kaam kare |
| Offline download | WorkManager, Wi-Fi only default, resume, progress aur storage size dikhao |
| Sync | Account nahi. Android Auto Backup (sirf user DB, content cache exclude) aur export/import (JSON, Markdown) |
| Crash reports | Play Console vitals plus "Crash log bhejo" button jo user khud share kare. Koi analytics SDK nahi |
| Search | FTS5 per language. Arabic ke liye harakat hata ke alag search column (original text ko mat chhedo). Hindi aur Urdu me tokenizer ka test karo |
| Rate limits | Docs me zikr nahi mila. Surah-wise fetch plus proxy cache. Abdullah se rate limit aur API badlav ki notice ka tareeka puch lo |

**Repo rule wapas joda (Naya):** pichhle rewrite me ye chhoot gaya tha. Abdullah ke email me public repo me IslamHouse/QuranEnc/HadeethEnc ki data files mana hain. Isliye starter data Gradle task `generateStarterData` se build ke time bane, `.gitignore` me rahe, aur CI build roke agar repo me ye data files milen.

## API keys aur MCP: kahan, kaise use honge (Naya)

**Rule:** koi secret repo mein ya APK mein nahi. APK mein jo bhi hai wo nikala ja sakta hai.

| Cheez | Key chahiye? | Kahan rakhein | Kaun use karega |
| --- | --- | --- | --- |
| QuranEnc API | Nahi | n/a | App (Retrofit, proxy ke through) |
| HadeethEnc API | Nahi | n/a | App (Retrofit, proxy ke through) |
| IslamHouse API v3 | Haan (kit ki .env.example mein public free key) | Cloudflare Worker secret; dev ke liye local.properties (gitignored). Repo mein hardcode nahi | Worker proxy, app seedhe nahi |
| Risala | Sirf langs endpoint, v1 mein zaroorat nahi | .env (khali) | Abhi kuch nahi |
| Bayan, Mofeed | Nahi | n/a | v1 mein use nahi |
| AI model key (Phase 6 assistant) | Haan | Sirf Worker secret | Worker. APK mein kabhi nahi |
| Cloudflare API token, Play upload keystore | Haan | GitHub Actions secrets | CI |

`.env.example` repo mein jaye lekin sab values khali; `.env` aur `local.properties` `.gitignore` mein.

**MCP servers: sirf aapki dev machine par**

| MCP | Kaise jodein | Kis kaam ke liye |
| --- | --- | --- |
| islamic-content-mcp-server@1.1.12 | `claude mcp add islamic-content -- npx -y islamic-content-mcp-server@1.1.12` | Phase 0 mein content explore, test fixtures banana, spot-check |
| HadeethEnc MCP | `claude mcp add --transport http hadeethenc https://hadeethenc.com/mcp/` | Hadith ke liye wahi |
| Kit ka plugin | `claude --plugin-dir ./plugin` | Dono ek saath |

Ye commands maine chalaye nahi, pehli baar chalane par check kar lein.

- MCP Android app ke andar kabhi nahi. App sirf REST (Retrofit) se Worker proxy ya seedhe QuranEnc/HadeethEnc ko bulati hai.
- npm MCP mein IslamHouse tools band hain; IslamHouse ke liye kit ki `ai/islamhouse_example.mjs` use karein.
- MCP ka output sirf jaanch ke liye. App content mein paste nahi karna; content hamesha API se, text bina badle, source line ke saath.
- Kit ka importer aur SDK sirf scripts aur fixtures ke liye. Wo sirf mock servers par test hue hain, live par nahi.
- Phase 6 mein AI assistant banao to wahi MCP tools Worker ke andar retrieval ke liye ban sakte hain.
- Aapne teen zip bheje: doosra purana version tha, teesra pehle jaisa hi hai.

**Cloudflare Worker proxy: design (Naya)**

Kaam: key chhupana, cache karna, app ko ek hi stable format dena. App ke paas hamesha direct-API fallback rahega.

| Route (app ke liye) | Upstream | Cache time (shuruaati) | Notes |
| --- | --- | --- | --- |
| `GET /v1/quran/{lang}/{surah}` | QuranEnc | 7 din | Translation version response mein wapas, SourceLine ke liye |
| `GET /v1/hadith/{lang}/categories` | HadeethEnc | 1 din | v1.1 |
| `GET /v1/hadith/{lang}/list?category=&page=` | HadeethEnc | 1 din | v1.1 |
| `GET /v1/hadith/{lang}/{id}` | HadeethEnc | 7 din | Source credit field ke saath |
| `GET /v1/library/{lang}/{type}?page=` | IslamHouse v3 | 6 ghante | v1.2. Key sirf Worker mein |
| `GET /v1/config` | Static JSON | 1 ghanta | Remote config, kill switch |

Rules:

- **Text bina badle** (aapki partnership shart): Worker sirf cache aur forward karta hai, kabhi content edit nahi karta.
- **Upstream down:** purana cached jawab (stale) wapas, header `X-Stale: 1`; cache bhi nahi to `503` aur app apni Room cache ya starter bundle dikhaye.
- **Error format:** `{"error":"upstream_unavailable","retryAfter":60}` sab routes par ek jaisa.
- **Limits:** free plan par roz 100,000 requests, 50 subrequests, 10 ms CPU (Cloudflare docs se). Isliye Worker mein koi bhaari processing nahi, sirf forward + cache. App Room cache se bhi padhti hai, to asli traffic kam rahega.
- **Abuse:** sirf GET, rate limit per IP, input validate (lang aur id ka format).
- **Baaki jaanch:** Cache API free plan par kaise chalti hai, ye mujhe docs se saaf nahi mila. Phase 0 mein ek chhote Worker par test karein; kaam na kare to KV ya seedha upstream.
- Worker ka code `workers/` folder mein, deploy GitHub Actions se; secrets sirf Cloudflare mein.

## Security, privacy aur permissions (Naya)

**Permission audit.** Har release se pehle merged manifest dekho, kyunki libraries bhi permissions jodti hain.

| Permission | Kyun | Release | Note |
| --- | --- | --- | --- |
| `INTERNET` | Content API | v1.0 | Sirf HTTPS, sirf neeche ke hosts |
| `ACCESS_NETWORK_STATE` | Wi-Fi only download | v1.0 |  |
| `ACCESS_COARSE_LOCATION` | Namaz timing | v1.0 | Optional. City-level kaafi hai, fine location nahi. Manual city hamesha available |
| `POST_NOTIFICATIONS` | Namaz alert | v1.0 | Android 13+ runtime permission |
| `SCHEDULE_EXACT_ALARM` | Waqt par alert | v1.0 | Android 14 me naye installs par default denied. `canScheduleExactAlarms()` check, settings page ka intent, na mile to inexact fallback (minimum 10 minute window) aur user ko saaf warning |
| `RECEIVE_BOOT_COMPLETED` | Restart ke baad alarms | v1.0 |  |
| `VIBRATE` | Tasbih aur alert | v1.1 |  |

`USE_EXACT_ALARM` mat lo. Android docs ke hisaab se ye calendar aur alarm clock apps ke liye hai aur Play policy se bandha hai. Prayer app ka qualify karna maine confirm nahi kiya (policy ka poora text nahi padh paya), isliye pehle Play ki exact-alarm policy padho.

**Kabhi nahi maangni:** fine ya background location, contacts, phone state, broad storage access, advertising ID, foreground service (alarms ko zarurat nahi).

**Dependencies.** Koi ad, analytics ya crash-reporting SDK nahi. Location ke liye platform `LocationManager` (Play Services nahi). Allowed list: Compose, Hilt, Room, Retrofit/OkHttp, kotlinx.serialization, WorkManager, Media3, Adhan. CI me dependency license report aur naye dependency par review.

**Network inventory.** Doosra koi host nahi.

| Host | Kya jaata hai | Release |
| --- | --- | --- |
| Tumhara proxy (Worker) | Neeche ke hosts ki hi requests | v1.0 |
| `quranenc.com`, `d.quranenc.com` | Translation key, surah number | v1.0 |
| `hadeethenc.com` | Language, hadith id ya search query | v1.1 |
| `api3.islamhouse.com` | Category/item id, IslamHouse ki public key | v1.2 |

**Online search opt-in:** HadeethEnc search me user ka query third-party server tak jaata hai. Default search local (FTS5) rakho, aur "Online search (query HadeethEnc ko jaayegi)" ek toggle ho jo privacy policy me bhi likha ho.

**API aur local data ki suraksha.** HTTPS only (`cleartextTrafficPermitted=false`), timeouts aur response size limit, R8 minify, release build me content ya location ka log nahi. Certificate pinning nahi lagana: ye public APIs hain aur pinning toot jaye to poora app band ho sakta hai. User data app ke private storage me; extra encryption v1.0 me nahi (bookmarks secrets nahi hain, device encryption hai). Backup rules me sirf `user.db`, content cache aur location nahi.

| Data | Kahan | Kab tak | Hatane ka tareeka |
| --- | --- | --- | --- |
| Location (2 decimal tak round) | Sirf device | Jab tak user badle | Settings, "Location hatao" |
| Bookmarks, notes, progress | Device aur Android Auto Backup | Jab tak user hataye | Har item delete aur "Sab hatao" |
| Content cache | Device | Refresh ya user delete | Settings, Downloads |
| Crash log | Sirf jab user khud bheje | Bhejne tak | Share karne ke baad user ke paas |
| Proxy logs | Apna logging nahi | n/a | Cloudflare ke apne logs hote hain, policy me zikr karo |

**Privacy policy match:** policy me wahi permissions aur hosts likho jo upar hain. Play Data Safety form har sawal padh ke bharo. Release gate me "policy aur app ka match" check hai.

## Prayer engine

Namaz app ki sabse badi shikayat alarm ka miss hona hai, isliye ise Quran se pehle pakka banao.

| Problem | Fix |
| --- | --- |
| Exact alarm | `SCHEDULE_EXACT_ALARM` ke saath permission screen. Na mile to inexact fallback aur Home pe warning. `USE_EXACT_ALARM` ki Play policy alag hai (alarm/calendar apps ke liye), use check karke hi lo |
| Notification permission | Android 13+ par `POST_NOTIFICATIONS`, onboarding screen 3 me matlab ke saath |
| Reboot, time ya timezone badle | Boot, time-set aur timezone-change receivers alarms dobara lagayen |
| Alarm window | Agle 48 ghante ke alarm lagao, roz WorkManager se refresh |
| DST, safar | `java.time` se, location badalne par dobara calculate |
| High latitude | Adhan ke rules: middle of night, seventh of night, twilight angle. Default region se |
| Method | Country se default (Karachi, MWL, Umm al-Qura, Egyptian, ISNA), Asr Standard ya Hanafi, har namaz ke liye +/- minutes |
| Battery killers | Xiaomi, Oppo, Vivo, Samsung par first-run battery guide screen (dontkillmyapp.com ke steps) aur "Test alarm" button |
| Azan awaaz | Apni recording ya jiski ijazat ho. Alag notification channel |
| Accuracy | Delhi, Makkah aur London ke published timetable se unit tests, farq 1 minute se kam |
| Hijri date | Umm al-Qura calendar plus +/- 1 din adjust. Ramzan aur Eid ki shuruaat local chand dekhne se alag ho sakti hai, ye note app me likho |

## Edge cases aur recovery (Naya)

| Scenario | App ka behaviour | Recovery |
| --- | --- | --- |
| Internet nahi | Cache turant, chhota "Offline" label. Namaz, Hijri normal | Network aate hi auto retry, manual retry button |
| GPS band ya location unavailable | Aakhri save ki hui city | City search, "Location off hai" ek line |
| Location permission denied | Onboarding chal jaye, Home pe "Location set karo" | Manual city. "Dobara mat poochho" ke baad app settings ka link |
| Phone restart | Boot par alarms dobara lagen | Roz WorkManager se check, app khulne par reschedule |
| Timezone badla | Timezone-change par waqt aur alarms dobara | Safar ho to location refresh ka suggestion |
| Date ya time haath se badla | Time-set par reschedule, Hijri aur timetable refresh | n/a |
| Battery saver ya Doze | `setExactAndAllowWhileIdle` use, alarm late ho sakta hai | First-run guide, Test alarm, exact alarm permission na ho to Home pe banner |
| App force-stop | Android force-stop par alarms hat jaate hain (known behaviour), app khulne tak nahi chalte | App khulte hi reschedule, guide me "Force stop mat karo" |
| API unavailable | Cache se content, chhota error banner | Proxy se direct fallback, backoff retry, remote config se endpoint band |
| Local DB corrupt | Open par `integrity_check`. `content.db`: hata ke starter se dobara aur refetch | `user.db`: Auto Backup ya export file se restore. Settings me "Content reset" |
| Download fail ya adhoora | Surah-level transaction, progress save | Resume, 3 retry, phir "Retry" button |
| Duplicate notifications | Har (tareekh, namaz) ka ek hi alarm id, scheduling idempotent, notification id fixed | Test: 3 baar reschedule, 1 notification |
| Alarm miss ho gaya | Koi guilt wala message nahi. Agle app open par bina daraye battery guide ka link | Self-check: alarm fire ka local record, na mile to guide |
| Storage full | Saaf message, kuch bhi adhoora na rahe | Downloads hatane ka suggestion |
| Translation ka version beech me badla | Reader purani poori surah dikhaye jab tak nayi poori na aa jaye | Atomic swap |

## Hadith, Library aur AI

**Hadith (v1.1).** Do hisse: "Explained Hadith" (HadeethEnc: categories, grade, attribution, explanation, bahut languages) aur "Collections" (Bukhari, Muslim). HadeethEnc chuni hui hadithon ka collection hai, poori kitaabon ka replacement nahi, to Collections ka data source alag tay karna hoga; pehle Explained Hadith se shuru karo. Card pe hadith, grade aur chhoti source line; explanation tap par khule. Search HadeethEnc ke `hadeeths/search` se online aur FTS5 se cache me.

**Library (v1.2).** IslamHouse API v3: categories, items language ke hisaab se, author page, item details. Audio aur video Media3 se stream, mini-player, PDF external viewer ya download. Har item pe author, translator aur page link. Mofeed ke user comments moderation ke bina mat dikhao. Risala ke attachment me `file` field ko site URL ke saath jodo.

**AI chat (release ke baad).** Chhota backend (Cloudflare Worker ya Firebase Function) jo AI key rakhe. Is me:

- Play Integrity se check ki request asli app se aa rahi hai.
- Har device ka daily quota (jaise 20 sawal) aur provider par monthly kharch ki limit.
- Prompts ka log nahi.
- Jawab sirf retrieve kiye hue ayah/hadith ke hawale se, aur "AI summary" ka label. AI ka jawab kabhi original text ki tarah nahi.
- HadeethEnc ka MCP server (`hadeethenc.com/mcp/`) aur `islamic-content-mcp-server` backend ke tools ki tarah chal sakte hain.

## Roadmap

Har phase ke end me chalne wala build. Agla phase tabhi shuru jab "Done when" poora ho.

| Phase | Release | Hafte | Kaam | Done when |
| --- | --- | --- | --- | --- |
| 0. Design aur neev | v1.0 | 1-3 | 12 wireframes, tokens, clickable prototype, 5 logon se 15-min flow test. Repo, modules, CI. Importer asli network par chalao, sample JSON fixtures aur starter data. Font test screen | Prototype par 5 me se 4 log bina madad ke agli namaz aur surah dhoondh lein. CI green |
| 1. Namaz | v1.0 | 4-8 | Onboarding, Home, prayer engine, alarms, Hijri, battery guide | Airplane mode me sahi waqt, 3 shehron me farq 1 min se kam, alarm 5 devices par 3 din |
| 2. Quran | v1.0 | 9-14 | Surah/Juz list, reader, translations, tafsir, bookmarks, offline download, proxy, More ka basic | Performance budget pass, 6,236 ayah integrity test pass |
| 3. Polish aur beta | v1.0 | 15-17 | Accessibility audit, RTL pass, closed beta 20-30 log, fixes, Play listing, Data Safety form | Beta ke numbers (agla section) |
| 4. Hadith aur tools | v1.1 | 18-23 | Explained Hadith, collections, search, Hisnul Muslim, Tasbih, Qibla, widgets | Search 300 ms se kam, har hadith card pe grade aur attribution |
| 5. Library aur audio | v1.2 | 24-28 | IslamHouse Library, Quran audio, share cards, Calendar, UI ki aur languages | 4G par audio stream, widgets aur share cards me text poora |
| 6. AI | release ke baad | alag | AI backend aur chat | Quota, Integrity check aur "AI summary" label kaam karein |

**Timeline buffer aur kya kaatenge (Naya):** 12 ghante/hafta par 28 hafte tabhi chalega jab scope na badhe. Isliye har release ke baad 1 hafta buffer rakhein (v1.0, v1.1, v1.2 = 3 hafta, total lagbhag 31). Agar do hafte se zyada late hon to is order mein kaato: (1) Hindi ke baad ki extra UI languages, (2) Home ka animated background, (3) widgets, (4) audio (v1.2 se v1.3). Namaz aur Quran kabhi nahi kaatenge.

## Release gates (Naya)

Release tabhi jab neeche ki har row pass ho. Development poora hona kaafi nahi.

| Gate | v1.0 | v1.1 | v1.2 |
| --- | --- | --- | --- |
| Functional | 7 flows, onboarding, prayer, Quran reader, offline, bookmarks | Hadith, search, Duas, Tasbih, Qibla, widgets | Library, audio, share cards, Calendar |
| Performance | Performance targets table pass | Search 300 ms se kam, widgets se battery par asar nahi | Audio background me wake-lock metric saaf |
| Security aur privacy | Permission audit, network inventory = privacy policy, ad/analytics SDK zero, HTTPS only | Online search toggle policy me | Media hosts inventory me |
| Accessibility | TalkBack 7 flows, 200% font, contrast, RTL | Hadith screens bhi | Library aur player screens bhi |
| Content quality | 6,236 ayah integrity, har card pe source aur version, Hindi UI strings ko ek doosre insaan ne padha, galti report ka raasta chalu | Grade aur attribution dikhe, Collections ka source verified | Author, translator, link har item pe |
| Stability | Beta me crash-free 99.5% se zyada, koi P0/P1 open nahi | Wahi | Wahi |
| Docs | SETUP, ARCHITECTURE, DATABASE, API\_CONTRACTS, privacy policy, RELEASE\_NOTES | TESTING aur TROUBLESHOOTING update | Dono update |

## Play Store, launch aur post-launch (Naya)

| Step | Kaam | Dependency |
| --- | --- | --- |
| Closed test | Naye personal developer account (13 November 2023 ke baad bane) ko production access ke liye 12 testers chahiye jo lagataar 14 din opted-in rahen (verified). 15-20 testers jodo taaki kuch chhoot jayen to bhi kaam chale. Recruiting Phase 2 me shuru | Play account, app setup poora |
| Listing | Privacy policy URL, Data Safety, content rating, ads declaration (koi ad nahi), screenshots, AAB, target API 36 | Phase 3 |
| Exact alarm | Play ki exact-alarm policy padho aur declaration jo maange wo do | Play policy page |
| Staged rollout | 10%, phir 50%, phir 100%. Har step par 48 ghante vitals dekho | Launch |
| Rollback | Rollout rokna aur fix release. Purana build wapas nahi aata, to hotfix ka raasta taiyar rakho | Launch |
| Pehle 30 din | Roz vitals, bug triage (P0 24 ghante), release notes, feedback email | Post-launch |
| Mahine ka kaam | QuranEnc versions check, HadeethEnc re-sync, remote config review | Post-launch |
| Saal ka kaam | Target API ka naya requirement (har saal 31 August ke aas-paas) aur Play policy changes | Post-launch |

## Testing aur success numbers

"World best UX" sirf research se nahi, asli users ke feedback se banta hai. Isliye har release ke saamne ye numbers pass hone chahiye.

| Test | Kaise | Pass |
| --- | --- | --- |
| Prayer accuracy | Unit tests, published timetables (Delhi, Makkah, London) | Farq 1 min se kam |
| Text integrity | Automated: 114 surah, 6,236 ayah, checksum, UI/share/widget me text kata nahi | 100% |
| Performance | Macrobenchmark, 2 low-end phones | Budget table ke numbers |
| Alarm reliability | 5 devices (Samsung, Xiaomi, Oppo ya Vivo, Pixel, Motorola), 3 din, 5 waqt | 95% se zyada 1 min ke andar |
| Usability | 5 log, upar ke 7 flows | 4 me se 5 log bina madad ke pehli koshish me |
| Accessibility | TalkBack walkthrough, 200% font, RTL screens | Koi blocker nahi |
| UI regression | Paparazzi screenshot tests | Koi bina soche badlav nahi |
| Languages | 10 languages me Quran kholna | Sab me ayah aur source dikhe |
| Closed beta | 20-30 log, 2 hafte | Crash-free sessions 99.5% se zyada, "saaf aur simple" par 5 me se 4 ya zyada ka survey score |

**Performance targets (Naya):** ye upar ke Quran performance budget ko replace nahi karte, unka aadhar batate hain. Jo number maine verify kiya wahi "verified" likha hai.

| Metric | Target | Aadhar | Kaise naapo |
| --- | --- | --- | --- |
| Crash rate | 0.5% se kam | Play ki bad-behavior limit 1.09% daily users (verified) | Play vitals, beta |
| ANR rate | 0.2% se kam | Play ki limit 0.47% (verified) | Play vitals |
| Cold start | 2 s se kam, kabhi 5 s nahi | Play ki "slow cold start" 5 s, warm 2 s, hot 1 s (verified). 2 s hamara apna stricter target | Macrobenchmark |
| Warm / hot start | 1 s / 0.5 s se kam | Play limit se aadha, apna target | Macrobenchmark |
| Screen navigation | Cache wali screen ka pehla frame 100 ms se kam, janky frames 2% se kam | 60 Hz par ek frame ka budget lagbhag 16 ms, baaki apna target | JankStats, Macrobenchmark |
| RAM | Phase 1 me baseline naapo, phir limit baseline + 20%. Surah 2 par OOM zero | Device-wise farq, isliye guess nahi | Android Studio Profiler, 3 GB phone |
| Battery | Background me koi wake lock ya foreground service nahi. 24 ghante idle me `batterystats` me app ka hissa na ke barabar | Play ka wake-lock metric: 5% sessions me 3 ghante se zyada partial wake lock bura mana jata hai (verified) | `dumpsys batterystats` |
| Background network | 0 MB. Sirf user ke kaam ya user ke shuru kiye download | Play: roz 50 MB se zyada background network impact deta hai (verified) | Profiler |
| APK/AAB size | Base install 30 MB se kam (design budget) | Starter data aur fonts naapne ke baad dobara tay karo | CI size check |
| Offline | Airplane mode me Home, starter Quran, downloaded translations, bookmarks 100% kaam karein | Functional | UI tests |
| Database ops | Cache se surah load 100 ms se kam, FTS search 300 ms se kam | Low-end phone par naap ke Phase 2 me adjust | Benchmarks |
| Notification reliability | 95% se zyada alarm 1 min ke andar (5 devices, 3 din). v1.1 me 98% | Google koi number nahi deta, apna target | Device test log |

Android vitals ke "excessive wake-ups" ki limit ka number mujhe Play ke page par nahi dikha, isliye usme sirf "koi unnecessary wake-up nahi" likha hai.

## Risks, kharcha aur content rules

| Risk | Bachav |
| --- | --- |
| Timeline kheench jana | Teen releases, scope freeze, har 6 hafte me 1 hafta buffer |
| API down, slow ya badal gayi | Proxy cache, Room cache, starter data, contract tests, remote config |
| Alarm miss | Battery guide, Test alarm button, 5 devices par testing |
| Fonts ka rendering ya size | Hafte 1 me test screen, size budget |
| Feature creep | Table me "abhi nahi" wali cheezein, scope freeze |
| AI key ya bill ka misuse | Key sirf backend me, quota, spend cap, Integrity check |
| Beta me sirf dost-rishtedar | 20-30 me kam se kam 10 anjaan log (Telegram ya Instagram se) |

**Kharcha:** Play developer account ek baar ka $25. Cloudflare Worker free tier se shuru (limits check karo). AI chat aane par provider ka bill, isliye spend cap pehle. App free aur ad-free rahe to support ke liye More me ek optional donation link rakh sakte ho.

**Content rules, chhote me:** text jaisa API se aaye waisa dikhao (trim ya summary nahi, share card aur widget me bhi poora). Source line ("Source: QuranEnc.com" + translation naam + version, hadith ke saath "Source: HadeethEnc.com", IslamHouse item par author aur page link) ek reusable `SourceLine` component me ek baar banao aur har content card me wahi lage. Isse ye alag se yaad nahi rakhna padta aur Abdullah ki di hui permission ki shart bhi poori rehti hai. Baaki ke liye legal ka alag kaam nahi.

**Risk aur dependency register (Naya)**

| Item | Type | Level | Backup plan |
| --- | --- | --- | --- |
| QuranEnc, HadeethEnc, IslamHouse APIs | Bahari API | High | Starter data, cache, remote config, sample JSON fixtures, Abdullah se contact |
| Content ki shartein (text bina badlav, source aur version, copy update, galat ads nahi, repo me data nahi) | Licensing | Critical blocker | `SourceLine` component, CI checks, `CONTENT_SOURCES.md` |
| Bukhari/Muslim Collections ka source | Licensing aur data | High (v1.1 blocker) | Pehle Explained Hadith, Phase 4 se pehle source tay |
| Fonts ka license | Licensing | Medium | License verify karke hi lo. Amiri aur Noto ko pehle dekho (SIL OFL hone ki baat maine verify nahi ki) |
| Juz/hizb data | Content | Medium | Apna JSON, do sources se cross-check, 30 juz ki shuruaat ka test |
| Play exact-alarm policy | Play policy | High | `SCHEDULE_EXACT_ALARM` settings flow, na mile to inexact fallback aur saaf warning |
| Closed test (12 testers, 14 din) | Play policy | Critical blocker | Testers jaldi, 15-20 ka target |
| Target API 36 | Play policy | High | Phase 0 me AGP, Compose versions us hisaab se |
| Cloudflare free tier: 100,000 requests/din, 10 ms CPU (verified) | Infra | Medium | Limit par app seedha API par jaye. Zarurat par paid plan. Free tier me Cache API ka behaviour Phase 0 me test karo, page ne saaf nahi likha |
| Adhan library ki maintenance | Technical | Medium | Version pin, timetables se unit tests, `java` branch ya apna fork |
| Akela developer aur pariksha | Execution | High | Buffer hafte, docs, scope freeze |
| Exact alarm reliability | High-risk feature | High | 5 devices test, Test alarm, battery guide |
| Arabic fonts ke saath reader performance | High-risk feature | High | Hafte 1 me test screen, benchmark |
| AI chat | High-risk feature | High | Release ke baad hi, quota aur spend cap ke saath |

## Agle 7 din aur Phase 0 wireframes

- [ ] Naya repo `PoswalNoor-v3`: modules aur CI ka skeleton
- [ ] Kit ka importer asli network par chalao, ek surah ka JSON fixture save karo
- [ ] QuranEnc ki `translations/list` se pehli 10 languages tay karo
- [ ] Juz/hizb metadata ka source tay karo (apna JSON, do alag sources se cross-check; Tanzil ke metadata page par license nahi likha mila, to us par depend mat karo)
- [ ] Design tokens (upar ki table) Compose theme me daalo
- [ ] Ek test screen: Arabic, Urdu, Devanagari teeno, 3 phones par
- [ ] Home, Reader aur Onboarding 1 ke 3 wireframes
- [ ] 5 logon ke naam likho jo prototype test karenge (kam se kam 2 anjaan)

**Phase 0 ke 12 wireframes:**

1. Onboarding: bhasha
2. Onboarding: location
3. Onboarding: alert
4. Home
5. Namaz timetable (din aur mahina)
6. Quran: Surah list
7. Quran: Juz list
8. Reader
9. Reader: ayah ⋮ menu aur translation sheet
10. Reader settings sheet
11. More
12. Downloads aur Saved

## Claude Code ke saath kaise chalayein (Naya)

Har feature ek chhota, test hone wala task ho. Claude Code ko kaam dene ka tareeka:

1. **`CLAUDE.md`** repo ki jad me: stack aur module map, commands (`./gradlew test`, lint, screenshot tests), aur ye rules: Quran/Hadith ka text kabhi badalna ya "theek" nahi karna, har content card me `SourceLine`, koi naya dependency ya permission bina `PERMISSIONS.md` update ke nahi, koi analytics ya ad SDK nahi, saari strings resources me.
2. **Har task ka template:** "Task: ...  Acceptance: (is doc ki table se)  Constraints: module, koi naya dependency nahi, a11y labels, Hindi aur English strings  Done when: tests pass, screenshot tests pass, docs update."
3. **Pehle plan, phir code.** Claude Code ko pehle plan likhne do, tum padho, phir implement. Chhote commits, har ek ke baad CI.
4. **Insaan ki review zaroori:** Islamic content aur Hindi strings, merged manifest ka diff, naye dependencies, aur alarm ka code. AI se Quran ya Hadith ka text kabhi generate ya "sudhara" mat karwao; wo sirf API se aaye aur integrity test se guzre.

| Task | Phase 0 ke pehle prompts (idea) |
| --- | --- |
| 1 | Multi-module project banao (modules upar ki list jaisi), version catalog, target API 36, desugaring, ek khaali Compose screen, CI (build, ktlint/detekt, test) |
| 2 | `:core:design` me tokens (rang, type, spacing) aur 5 base components, light, dark, sepia, AMOLED previews aur screenshot tests |
| 3 | `:core:network` me QuranEnc client, sample JSON fixtures aur contract tests (unknown keys ignore) |
| 4 | `:core:prayer` me Adhan ke upar wrapper, method aur Asr setting, Delhi, Makkah, London ke timetable se unit tests |

## Naye improvements ki list (Naya)

- Honest scorecard aur 12-stage map (priority, deliverable, done-when ke saath) aur 6 POV table.
- User journey, edge-case matrix (15 scenarios), accessibility aur i18n checklist.
- Permission audit, network inventory, data retention table, online search opt-in.
- Performance targets verified Play thresholds par, aur release gates v1.0, v1.1, v1.2 ke liye.
- Play Store, launch aur post-launch plan, closed-test ki shart (12 testers, 14 din) ke saath.
- DB schema, documentation set, risk aur dependency register, Claude Code workflow.
- **Sudhaar (existing me badlav, karan ke saath):** Qibla v1.0 Home se hata ke v1.1 (scope table se mel); Hindi UI v1.2 se v1.0 me; juz/hizb data Tanzil par nahi, apna JSON; repo rule wapas; targetSdk API 36.

## Abhi bhi baaki gaps (Honest)

- **Asli users se test nahi hua.** Research, wireframes aur prototype test abhi paper par hain.
- **Play exact-alarm policy ka poora text maine nahi padha.** Prayer app `USE_EXACT_ALARM` ke layak hai ya nahi, ye confirm karna baaki hai.
- **Fonts ka license** verify nahi hua (Amiri, Noto ko dekhna hai).
- **Bukhari/Muslim Collections ka data source** tay nahi.
- **Juz/hizb ka apna JSON** abhi bana nahi, cross-check baaki.
- **Content reviewer:** koi aisa insaan jo Islamic content aur Hindi strings padhe, abhi tay nahi.
- **Device measurements:** RAM, battery, startup ke asli numbers nahi. Targets tabhi final honge.
- **Cloudflare free tier me Cache API** ka behaviour page par saaf nahi tha, Phase 0 me test karna hai.
- **Verify nahi kiye:** Play developer account ki fee, Android vitals ke "excessive wake-ups" ka number, competitors ke dave.
- **Docs abhi likhe nahi gaye**, sirf unki list aur schema hai.

## Agla task (Naya)

**Repo `PoswalNoor-v3` banao: `CLAUDE.md`, `docs/` ka skeleton, multi-module project aur CI green.** Ye Critical hai kyunki baaki sab isi par chalta hai. Acceptance: clean clone se `./gradlew build test` pass, target API 36, `CLAUDE.md` me content aur privacy rules, aur `docs/CONTENT_SOURCES.md` me teeno sources ki rows (license text ka link aur verify ki date). Saath me (tumhara kaam, code nahi): 5 logon ko interview ke liye pooch lo.
