# Diarhebion

An Android app of 63 Welsh proverbs (*diarhebion*) for learners, in 14 languages, by Martin Hollingham.

- The page: `android/app/src/main/assets/` (`diarhebion.html`, `app.js`, `proverbs.js`, `lang/`, `audio/`, `fonts/`).
- `node tools/check_page.js` checks that every proverb has its texts and sound files.
- The sound: `tools/voice/make_voice.py`, run by the workflow "Record the proverbs".
- Building and releasing: GitHub Actions, "Android check" and "Release". Record: `hq/HQ.md`.

Voice: Language Technologies Unit, Bangor University, CC0. Fonts: Fraunces and Newsreader, SIL Open Font License.
