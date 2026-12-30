# Diarhebion: notes for a coding session

Read `hq/HQ.md` first and keep it current. This repository is PUBLIC: no keys, passwords, sign-in or account details.

- The app is a page in `android/app/src/main/assets/`, shown by one Android activity. It asks for no permissions of its own; Google Play's payment library adds internet, network state and billing (supporter payments, Martin, 29 Dec 2026). The page itself is kept off the internet by `MainActivity`: keep it so.
- Page scripts must run on old web views (Chrome 74, ES2019). Run `node tools/check_texts.js` after any change.
- Texts are in `assets/lang/<code>.json`, 14 languages; `proverbs.js` holds only the Welsh and the sound guide. The order of the proverbs is the same in all of them. A new line in `en.json` is needed in every file.
- After changing how the page looks, make the store pictures again: `node tools/store_pictures.js`.
- If a proverb's Welsh changes or moves, record it again (`tools/voice/`): sound files follow the order in `proverbs.js`.
- Never use the voice `cy_GB-bu_tts-medium` from rhasspy/piper-voices in a version older than 17 Dec 2026, or put espeak-ng in the app (see `hq/HQ.md`).
- Merging to `main` changes the live privacy and terms pages. Ask Martin before merging, except for records only (`hq/`, this file).
- Nothing goes to Google Play without Martin's yes. Design, legal and money decisions are Martin's; record them in `hq/HQ.md`.
