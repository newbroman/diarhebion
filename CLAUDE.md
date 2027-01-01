# Diarhebion: notes for a coding session

Read `hq/HQ.md` first and keep it current. This repository is PUBLIC: no keys, passwords, sign-in or account details.

- Since 2.0 the app is native Kotlin with Jetpack Compose (Martin, 30 Dec 2026); up to 1.1.1 it was a web page. `AppModel.kt` holds
  the state, `Games.kt` the rules, `App.kt` and `Screens.kt` the screens, `Look.kt` colours and type, `Sound.kt` playing and recording.
- Its one own permission is the microphone, for "Record yourself": held in memory, never saved or sent. Keep it so, or change
  `privacy.html` first. Google Play's payment library adds internet, network state and billing.
- Texts are in `assets/lang/<code>.json`, 14 languages; `proverbs.json` holds only the Welsh and the sound guide for English readers. The order of
  the proverbs is the same in all of them. A new line in `en.json` is needed in every file: run `node tools/check_texts.js`.
- Cloud sessions cannot build Android. The workflow "Android check" builds it and goes through every screen in 14 languages, on
  small, dark and large-text screens; its pictures are on the branch `claude/shots`. "Phone test" tries the finished build on an
  emulator as an update of 1.1.1 (pictures on `claude/phone-shots`).
- After changing how the app looks, make the store pictures again: `node tools/store_pictures.js <checkout of claude/shots>`.
- If a proverb's Welsh changes or moves, record it again (`tools/voice/`): sound files follow the order in `proverbs.json`.
- How to say each proverb, for readers of the other languages, is made by `python3 tools/sounds/make_guides.py` from `tools/sounds/welsh.txt`:
  change the sounds or the spelling rules there, never the `say` lines in `assets/lang`. Each language explains its spelling in its text `spell`.
- Never use the voice `cy_GB-bu_tts-medium` from rhasspy/piper-voices in a version older than 17 Dec 2026, or put espeak-ng in the app (see `hq/HQ.md`).
- Merging to `main` changes the live privacy and terms pages. Ask Martin before merging, except for records only (`hq/`, this file).
- Nothing goes to Google Play without Martin's yes. Design, legal and money decisions are Martin's; record them in `hq/HQ.md`.
