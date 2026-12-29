# Diarhebion HQ

The record of the app "Diarhebion" (Welsh proverbs). Written 29 Dec 2026 by its lead, the project thread "Lead Diarhebion".

## State
- Not on Google Play yet. Play id proposed: `uk.newbroman.diarhebion` (permanent once used). Version 1.0 (code 1).
- All the work is on the branch `claude/play-internal-testing`.

## Martin's decisions
- 29 Dec 2026: add the app to Google Play through Internal testing.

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
  The June app also carried espeak-ng, which is GPL. The two June APKs are still public on the release v1.0.
- Both voices come from the same source, Bangor University's own Welsh recordings (`techiaith/bu-tts-cy-en`, now marked CC0),
  as Martin remembered. Only the older Piper version added the "lessac" base.
- New voice: Bangor University, `cy_en_GB-bu_tts-bangor-cc0-medium`, CC0, warm-started from Piper's
  `en_US-ljspeech-medium` (its card: trained from scratch on LJ Speech, public domain; both cards read 29 Dec 2026)
  (https://huggingface.co/techiaith/cy_en_GB-bu_tts). Only finished recordings are in the app. Three voices exist (0, 1, 2);
  the app has voice 0.
- Fonts: SIL Open Font License, text in `assets/fonts/OFL.txt`.

## Against the shared baseline
| Item | State |
|---|---|
| Feedback button, Help with version at the bottom, privacy link, bars, dark theme, target 36, minify, no tracking | done |
| Release from GitHub | `release.yml` and `listing.yml` copied from Polska; need three secrets |
| Supporter payments | not in 1.0 (Polski did the same); would add the internet permission |
| 14 languages | English and Polish only |

## To release to Internal testing
1. Martin makes the upload key and keeps it in `~/keys/diarhebion/`, then sets the repository secrets `UPLOAD_KEYSTORE_B64`,
   `UPLOAD_KEYSTORE_PASS` and `PLAY_SERVICE_ACCOUNT_JSON` (names only here, never values). The key's alias must be `upload`.
2. Create the app in the Play Console (Martin makes the declarations) and give the shared release account access to it.
3. Tick the shared internal tester list.
4. Merge, then Actions > Release: kind release, track internal, status draft for the first upload.

## Not tested
- On a real phone: everything, above all the sound, the back button and the bars.
- The Welsh, the sound guides and the voice's pronunciation, by a Welsh speaker. The Polish pages, by a Polish speaker.
- A screen reader.

## Voice samples
Three proverbs and one slow reading per voice: branch `claude/voice-output`, folder `samples/`.
