# Diarhebion HQ

The record of the app "Diarhebion" (Welsh proverbs). Written 29 Dec 2026 by its lead, the project thread "Lead Diarhebion".

## State
- On Google Play as "Diarhebion: Welsh Proverbs", `uk.newbroman.diarhebion`. **PUBLIC since 30 Dec 2026, 22:39 UTC**: 2.0.0 (4), 178 countries (seen in the Play Console).
  https://play.google.com/store/apps/details?id=uk.newbroman.diarhebion
- 1.0 (code 1), English and Polish, no payments: merged (PR 1) and sent to Internal testing 29 Dec 2026.
- 1.1 (code 2): merged (PR 2) and on Internal testing 29 Dec 2026: 14 languages, supporter payments, version number beside the
  name. The three supporter products are active on Play (174 countries); store texts (12 languages) and pictures are uploaded.
- 1.1.1 (code 3): on Internal testing 29 Dec 2026, on Martin's tap. Support section at the end of Help.
- Impeccable review of 1.1.1, 29 Dec 2026: 16 of 20, https://claude.ai/artifact/RbpAHt1RY2x6E6VsTALMj8 . Google Gemini
  reviewed the same version on 30 Dec 2026 (Martin pasted it).
- 1.1.2 (30 Dec 2026, PR 6): the fixes from both reviews, still as a web page, 18 of 20:
  https://claude.ai/artifact/6tzj7n34yzw3etxDb6HKjX . Never merged or sent: 2.0.0 contains it.
- 2.0.0 (code 4): the app rewritten in Kotlin with Jetpack Compose, with the seven ideas from that review: list with search and
  favourites, cards and quiz scores remembered, record yourself, listening quiz, kinder Order, proverb of the day widget, slow
  sound in Cards. Same package name and key; an update keeps the language and the place in Learn (`OldPage.kt`).
  On Internal testing since 30 Dec 2026 01:30 UTC, sent from the branch `claude/kotlin` (PR 7) on Martin's "push to play".
  Martin approved the new wording in `privacy.html`, the merge and the store listing on a card, 30 Dec 2026 01:47 UTC.
- Impeccable's native Android audit of 2.0.0: 17 of 20, https://claude.ai/artifact/DmiesWuKZPPK1PsaUBZCud (not comparable with the
  web audit's 18 for 1.1.2). In the first two emulator runs the app closed itself on the first start after the update from 1.1.1;
  the exact cause was not seen in the log, only that it happened while the old web view was read. Two runs since the change passed.
- Speech recognition, tested 30 Dec 2026 (`tools/hear/`, report on `claude/hear-report`): Bangor's
  `techiaith/stt_cy_parakeet_tdt_ctc_110m` (Apache 2.0, its NOTICE must travel with it) picked the right proverb 188 of 189 times
  from three computer voices, with about half the words misheard; about 130 MB. Good enough for "which proverb", not for marking
  pronunciation. Not in the app; Martin's decision.
- About the reviews. Sound guides were checked against Bangor's pronouncing dictionary: 12 proverbs changed. In the guides, `ai` is always
  as in "aisle", `ay` as in "day"; `hl` = ll, `dh` = dd, `kh` = ch, `v` = f.
  Not taken from Gemini: waiting for the sound to start, keeping decoded sounds in memory, a guard for a missing `fromPlay`,
  link attributes (the Android shell already opens links in the browser), hiding the first word's capital in Order (it is a
  helpful first step). Its section 4 is ideas for Martin to choose from.
- 2.1.1 (code 6), merged (PR 13) and on Internal testing since 1 Jan 2027 on Martin's word; not public. Store pictures and text on main are for it: upload them (listing.yml) only when it goes public: the recordings changed to voice 1 ("Voice 2" in the samples), Martin's choice.
- 2.1.0 (code 5), merged (PR 12) and on Internal testing since 1 Jan 2027 on Martin's tap; not public: how to say each proverb is spelled for readers of each of 12 languages
  (`tools/sounds/`, made from the sounds in Bangor University's pronouncing dictionary and read through by Claude). English keeps Martin's June lines and
  Welsh shows those. Each language has its own key to the letters. The English lines write "ei" and "yw" as "ee"; the new lines follow the dictionary and the recording.
  Impeccable, the changed parts only: still 17 of 20 (same document as 2.0.0); one minor point left, the key to the letters is small print below the buttons.

## Martin's decisions
- 29 Dec 2026: add the app to Google Play through Internal testing.
- 29 Dec 2026, on a card: merge 1.0, create the app in Google Play and send it to Internal testing.
- 29 Dec 2026: the app needs a supporter page, a version number and, if possible, several languages. Built as in Polski: three
  one-off levels, £1.99, £4.99 and £9.99, that unlock nothing. 14 languages as in the shared baseline.
- 29 Dec 2026: the icon and the screenshots for the store are Claude's job.
- 29 Dec 2026, on a card: merge 1.1, send it to Internal testing, upload the store texts and pictures, create the three levels.
- 29 Dec 2026: the support section goes at the end of Help, just above the version number, and looks like the rest of the page (1.1.1).
- 29 Dec 2026: the app should become a native Kotlin app; put on hold the same day.
- 30 Dec 2026: "Let's apply all your ideas as the impeccable review of both apps also gone through. When ready, convert to Kotlin and
  then push to play." So the hold is over: all seven ideas, in Kotlin, then Internal testing.
- 30 Dec 2026, for every app: listening happens inside the app, never in Google's pop-up window. Asking for the microphone is fine.
- 1 Jan 2027: "make the phonetics for the other languages." Martin asked for lines that say how to pronounce each proverb in every language of the app, not only in English.
- 1 Jan 2027, on the HQ page: the app should use "Voice 2" (folder 1 on `claude/voice-output`).
- 2 Jan 2027: releases must not depend on the L14. Builds and uploads run on GitHub; anything left for Martin must work from any browser or phone.

## Where it came from
- June 2026: two test APKs (GitHub release v1.0), one in English and one in Polish, `com.example.diarhebion`, debug-signed.
  Their page is the source of the proverbs and both translations here. The June source is also in Martin's Google Drive.
- New here: one app with both languages, dark theme, larger text and buttons, Help, recorded sound, its own Android shell.
- One spelling corrected: "A ddwg wy a ddwg fwy" (was "ŵy"). All words were looked up in Bangor's pronouncing dictionary;
  the 10 others it lacks look like ordinary mutated, inflected or older forms, but no Welsh speaker has checked them.

## Rights
- Proverbs: traditional. Translations, notes and sound guides: from Martin's June app.
- Old voice, dropped: rhasspy/piper-voices `cy_GB-bu_tts-medium` as it was in June 2026. That version's card (April 2025) says
  it was made from the "lessac" voice, whose licence allows research only
  (https://www.cstr.ed.ac.uk/projects/blizzard/2013/lessac_blizzard2013/license.html). On 17 Dec 2026 Piper retrained the voice
  from `hifi_tts_92` (Hi-Fi TTS, CC BY 4.0), so today's version does not have that problem but needs a credit.
  The June app also carried espeak-ng, which is GPL. The two June APKs were deleted from the release v1.0 on 2 Jan 2027, by Martin.
- Both voices come from the same source, Bangor University's own Welsh recordings (`techiaith/bu-tts-cy-en`, now marked CC0),
  as Martin remembered. Only the older Piper version added the "lessac" base.
- New voice: Bangor University, `cy_en_GB-bu_tts-bangor-cc0-medium`, CC0, warm-started from Piper's
  `en_US-ljspeech-medium` (its card: trained from scratch on LJ Speech, public domain; both cards read 29 Dec 2026)
  (https://huggingface.co/techiaith/cy_en_GB-bu_tts). Only finished recordings are in the app. Three voices exist (0, 1, 2);
  the app had voice 0 up to 2.1.0 and has voice 1 from 2.1.1.
- Fonts: SIL Open Font License, text in `assets/OFL.txt`.

## Against the shared baseline
| Item | State |
|---|---|
| Feedback button, Help with version at the bottom, privacy link, bars, dark theme, target 36, minify, no tracking | done |
| Release from GitHub | `release.yml` and `listing.yml` copied from Polska; need three secrets |
| Permissions | 2.0.0 adds the microphone, only for "Record yourself": in memory, at most 10 seconds, never saved or sent |
| Supporter payments | in 1.1, copied from Polska. Its library adds the internet, network state and billing permissions |
| 14 languages | in 1.1, translated by Claude from the English; checked by nobody else |

## To release to Internal testing
1. Martin makes the upload key and keeps it in `~/keys/diarhebion/`, then sets the repository secrets `UPLOAD_KEYSTORE_B64`,
   `UPLOAD_KEYSTORE_PASS` and `PLAY_SERVICE_ACCOUNT_JSON` (names only here, never values). The key's alias must be `upload`.
2. Create the app in the Play Console (Martin makes the declarations) and give the shared release account access to it.
3. Tick the shared internal tester list.
4. Merge, then Actions > Release: kind release, track internal, status draft for the first upload.

Steps 1 to 3 are done (29 Dec 2026).

## Going public
- 30 Dec 2026, Martin, after trying it on a phone: "both work well , lets take them through to production" (Diarhebion and Wierszyki).
- Answers, approved by Martin 30 Dec 2026 22:02 UTC ("I approve to Hebion's answers for Google. Let's take it public"): https://claude.ai/artifact/HtFLyKudSdFXPjz7iyNcoB

| Form | Answer |
|---|---|
| Privacy policy | https://newbroman.github.io/diarhebion/privacy.html |
| Ads, Advertising ID, Government | No |
| Sign-in details | Everything works without signing in |
| Content rating | "All other app types"; Yes to educational product and to buying digital goods; No to the rest |
| Target audience | 13 to 15, 16 to 17, 18 and over |
| Data safety | No data collected or shared: the recording stays in memory on the phone, Google Play takes the payments |
| Financial features, Health | None |
| Trader status | As for the other apps; terms https://newbroman.github.io/diarhebion/terms.html |

- Store settings: App, Education, free, all countries.
- **Sent for Google's review 30 Dec 2026, 22:30 UTC**: 2.0.0 (4) to production, 178 countries, the 11 forms with the answers above, category
  Education, store page in 12 languages. Martin ticked the rating terms personally. Approved and public at 22:39 UTC.
- Rating questions answered: Yes to digital goods and to educational product; No to random purchases and to everything else.
- The release account could make the production draft with the rights it has. Its "Edit and delete draft apps" right was removed on 1 Jan 2027 (Martin saved it).
- Then promote the build on Internal testing (nothing is rebuilt). Play refuses "completed" on production until the app has been public
  once, so: status draft, then finish it in the Console and send it for review in Publishing overview (as in Polska's `hq/PLAY.md`).

## Not tested
- On a real phone: Martin tried it on 30 Dec 2026 ("work well"); which parts was not said.
- The Welsh, the sound guides (all 13 spellings) and the voice's pronunciation, by a Welsh speaker. The other 13 languages, by anyone who speaks them.
- Where a language has its own proverb with the same sense, that one is given as the meaning; the word-for-word line stays literal.
- A payment.
- A screen reader.

## Voice samples
Three proverbs and one slow reading per voice: branch `claude/voice-output`, folder `samples/`.
