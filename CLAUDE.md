# Diarhebion: notes for a coding session

Read `hq/HQ.md` first and keep it current. This repository is PUBLIC: no keys, passwords, sign-in or account details.

- The app is a page in `android/app/src/main/assets/`, shown by one Android activity. It has no permissions: keep it so unless Martin decides on supporter payments.
- Page scripts must run on old web views (Chrome 74, ES2019). Run `node tools/check_page.js` after any change.
- If a proverb's Welsh changes or moves, record it again (`tools/voice/`): sound files follow the order in `proverbs.js`.
- Never use the voice `cy_GB-bu_tts-medium` from rhasspy/piper-voices in a version older than 17 Dec 2026, or put espeak-ng in the app (see `hq/HQ.md`).
- Merging to `main` changes the live privacy page. Ask Martin before merging, except for records only (`hq/`, this file).
- Nothing goes to Google Play without Martin's yes. Design, legal and money decisions are Martin's; record them in `hq/HQ.md`.
