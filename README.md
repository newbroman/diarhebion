# Diarhebion

An Android app of 63 Welsh proverbs (*diarhebion*) for learners, in 14 languages, by Martin Hollingham.

- The app: Kotlin and Jetpack Compose, in `android/app/src/main/java/`. Texts and sound: `android/app/src/main/assets/`.
- `node tools/check_texts.js` checks that every proverb has its texts and sound files.
- The sound: `tools/voice/make_voice.py`, run by the workflow "Record the proverbs".
- Building and releasing: GitHub Actions, "Android check", "Phone test" and "Release". Record: `hq/HQ.md`.

Voice: Language Technologies Unit, Bangor University, CC0. Fonts: Fraunces and Newsreader, SIL Open Font License.
