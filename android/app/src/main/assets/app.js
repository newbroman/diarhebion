// The whole app. Runs on old web views too (Chrome 74, ES2019).
const PRIVACY = 'https://newbroman.github.io/diarhebion/privacy.html';
const TERMS = 'https://newbroman.github.io/diarhebion/terms.html';

const $ = id => document.getElementById(id);
const APP = window.AndroidApp;
const fromPlay = !!APP && APP.fromPlay();
const store = { get(k) { try { return localStorage.getItem(k); } catch (e) { return null; } }, set(k, v) { try { localStorage.setItem(k, v); } catch (e) { /* not kept */ } } };
const shuffle = a => { a = a.slice(); for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
const all = () => PROVERBS.map((_, i) => i);
const fill = (line, o) => line.replace(/\{(\w+)\}/g, (m, k) => k in o ? o[k] : m);
const quote = s => fill(L.ui.quote, { s });
const outOf = (a, b) => fill(L.ui.of, { a, b });
const el = (tag, cls, text) => { const e = document.createElement(tag); if (cls) e.className = cls; if (text !== undefined) e.textContent = text; return e; };

/* Languages: lang/<code>.json holds the texts of the page and of the proverbs, in the order of proverbs.js */
const LANGS = Array.from($('lang').options).map(o => o.value);
function phoneLang() {
  for (const tag of navigator.languages || [navigator.language || 'en']) {
    const two = tag.toLowerCase().split('-')[0];
    const code = { zh: 'zh-Hans', pt: 'pt-BR', no: 'nb' }[two] || two;
    if (LANGS.includes(code)) return code;
  }
  return 'en';
}
let lang = store.get('lang'), L = null;
if (!LANGS.includes(lang)) lang = phoneLang();
async function load(code) {
  const file = await fetch('lang/' + code + '.json');
  if (!file.ok) throw new Error(file.status);
  return file.json();
}
async function setLang(code, keep) {
  lang = code;
  let got = null;
  try { got = await load(code); } catch (e) { if (code === 'en') throw e; }
  if (lang !== code) return; // another one was chosen meanwhile
  if (!got) return setLang('en');
  if (keep) store.set('lang', code);
  L = got; draw();
}
const T = () => L.ui;
const tr = i => L.proverbs[i];

/* Sound: recorded files, decoded in the page */
let audio = null, playing = null, wanted = 0;
async function hear(i, slow) {
  const mine = ++wanted;
  try {
    audio = audio || new (window.AudioContext || window.webkitAudioContext)();
    if (audio.state === 'suspended') audio.resume();
    const file = await fetch('audio/' + String(i + 1).padStart(2, '0') + (slow ? 's' : '') + '.mp3');
    if (!file.ok) throw new Error(file.status);
    const sound = await audio.decodeAudioData(await file.arrayBuffer());
    if (mine !== wanted) return;
    hush();
    playing = audio.createBufferSource(); playing.buffer = sound; playing.connect(audio.destination); playing.start();
  } catch (e) { if (mine === wanted) toast(T().noSound); }
}
function hush() { try { if (playing) playing.stop(); } catch (e) { /* already over */ } playing = null; }
const quiet = () => { wanted++; hush(); };
let toastOff = 0;
function toast(text) { $('toast').textContent = text; clearTimeout(toastOff); toastOff = setTimeout(() => { $('toast').textContent = ''; }, 5000); }
// Tells a screen reader what has changed: Welsh in Welsh, the rest in the language of the page
function announce(cy, text) { const w = el('span', '', cy ? cy + '. ' : ''); w.lang = 'cy'; $('live').textContent = ''; $('live').append(w, text || ''); }
const sayAs = (cls, text) => { const s = el('span', cls, text); s.lang = 'en'; return s; };
document.addEventListener('visibilitychange', () => { if (document.hidden) quiet(); });

/* Learn */
let at = Math.min(Math.max(0, parseInt(store.get('at') || '0', 10) || 0), PROVERBS.length - 1);
function drawLearn() {
  const p = PROVERBS[at], t = tr(at);
  $('l-cy').textContent = p.cy; $('l-say').textContent = T().sayIt; $('l-say').append(sayAs('', p.say));
  $('l-tr').textContent = quote(t.t); $('l-lit').textContent = T().literally + t.lit;
  $('l-mean').textContent = T().means + t.mean;
  $('l-count').textContent = outOf(at + 1, PROVERBS.length);
}
function step(d) { at = (at + d + PROVERBS.length) % PROVERBS.length; store.set('at', at); quiet(); drawLearn(); announce(PROVERBS[at].cy, tr(at).t); }

/* Cards */
let pack = shuffle(all()), turned = false, welshFirst = false;
function drawCard() {
  const c = $('c-card'), over = !pack.length;
  c.textContent = '';
  $('c-count').textContent = over ? '' : fill(T().left, { n: pack.length });
  $('c-dir').textContent = welshFirst ? T().dirFrom : T().dirTo;
  $('c-hear').disabled = c.disabled = over;
  if (over) { c.append(el('span', 'tr', T().done)); return; }
  const p = PROVERBS[pack[0]], t = tr(pack[0]), welsh = turned !== welshFirst;
  const side = el('span', 'side', welsh ? 'Cymraeg' : T().front); if (welsh) side.lang = 'cy'; c.append(side);
  if (welsh) { const w = el('span', 'cy', p.cy); w.lang = 'cy'; c.append(w, sayAs('say', p.say)); }
  else c.append(el('span', 'cy', quote(t.t)));
  if (turned) c.append(el('span', 'lit', T().literally + t.lit));
}
function tellCard() { const i = pack[0], welsh = turned !== welshFirst; if (i === undefined) announce('', T().done); else announce(welsh ? PROVERBS[i].cy : '', welsh ? '' : tr(i).t); }
function rate(knew) {
  if (!pack.length) pack = shuffle(all());
  else { const i = pack.shift(); if (!knew) pack.splice(Math.min(pack.length, 6), 0, i); }
  turned = false; quiet(); drawCard(); tellCard();
}

/* Quiz */
const ROUND = 10, ALIKE = [[39, 54], [20, 60]]; // pairs that mean nearly the same: never both in one question
let quiz = null;
function newQuiz() { quiz = { asks: shuffle(all()).slice(0, ROUND), n: 0, right: 0, picked: null, opts: [] }; ask(); }
function ask() {
  const i = quiz.asks[quiz.n]; quiz.picked = null;
  quiz.opts = shuffle([i].concat(shuffle(all().filter(x => x !== i && !ALIKE.some(a => a.includes(i) && a.includes(x)))).slice(0, 3)));
  drawQuiz(); announce('', tr(i).t);
}
function drawQuiz() {
  const over = quiz.n >= ROUND;
  $('q-play').hidden = over; $('q-end').hidden = !over;
  if (over) {
    $('q-final').textContent = outOf(quiz.right, ROUND);
    $('q-msg').textContent = T().marks[quiz.right >= 9 ? 2 : quiz.right >= 5 ? 1 : 0]; return;
  }
  const i = quiz.asks[quiz.n], done = quiz.picked !== null;
  $('q-count').textContent = outOf(quiz.n + 1, ROUND); $('q-score').textContent = fill(T().score, { n: quiz.right });
  $('q-ask').textContent = quote(tr(i).t);
  $('q-note').textContent = done ? (quiz.picked === i ? T().right : T().wrong) : '';
  $('q-next').hidden = !done;
  $('q-opts').textContent = '';
  quiz.opts.forEach(o => {
    const b = el('button', 'opt' + (done && o === i ? ' right' : done && o === quiz.picked ? ' wrong' : ''), (done && o === i ? '✓ ' : done && o === quiz.picked ? '✗ ' : '') + PROVERBS[o].cy);
    b.lang = 'cy'; b.disabled = done;
    b.onclick = () => { quiz.picked = o; if (o === i) quiz.right++; drawQuiz(); hear(i); $('q-next').focus({ preventScroll: true }); $('q-next').scrollIntoView({ block: 'nearest' }); };
    $('q-opts').append(b);
  });
}

/* Order: each word is known by its place, so a word that comes twice is no trouble */
let puzzle = null;
const wordsOf = i => PROVERBS[i].cy.replace(/,/g, '').split(' ');
function newOrder() {
  let i; do i = Math.floor(Math.random() * PROVERBS.length); while (puzzle && i === puzzle.i);
  const words = wordsOf(i); let pool; let tries = 0;
  do pool = shuffle(words.map((_, k) => k)); while (++tries < 20 && pool.every((k, n) => words[k] === words[n]));
  puzzle = { i, words, pool, put: [], done: false }; drawOrder(''); announce('', tr(i).t);
}
function drawOrder(note) {
  $('o-tr').textContent = quote(tr(puzzle.i).t); $('o-note').textContent = note || '';
  const chip = (k, tap) => { const b = el('button', 'word', puzzle.words[k]); b.onclick = tap; return b; };
  $('o-target').textContent = ''; $('o-pool').textContent = '';
  $('o-check').disabled = puzzle.done;
  if (puzzle.done) { $('o-note').textContent = T().orderRight; $('o-target').append(el('p', 'cy', PROVERBS[puzzle.i].cy)); return; }
  puzzle.put.forEach((k, n) => $('o-target').append(chip(k, () => { puzzle.put.splice(n, 1); drawOrder(); toWord(n, 'o-target'); })));
  puzzle.pool.filter(k => !puzzle.put.includes(k)).forEach((k, n) => $('o-pool').append(chip(k, () => { puzzle.put.push(k); drawOrder(); toWord(n, 'o-pool'); })));
}
// The words are drawn afresh after each tap: keep the focus beside the one that was tapped
function toWord(n, box) { const b = $(box).children; (b[Math.min(n, b.length - 1)] || (box === 'o-pool' ? $('o-check') : $('o-pool').firstChild)).focus({ preventScroll: true }); }
function checkOrder() {
  if (puzzle.put.length < puzzle.words.length) return drawOrder(T().orderMore);
  const ok = puzzle.put.map(k => puzzle.words[k]).join(' ').toLowerCase() === puzzle.words.join(' ').toLowerCase();
  puzzle.done = ok; drawOrder(ok ? '' : T().orderWrong);
  if (ok) { hear(puzzle.i); $('o-next').focus({ preventScroll: true }); }
}

/* Screens */
let tab = 'learn';
function show(name) {
  tab = name; quiet(); announce('');
  document.querySelectorAll('[data-tab]').forEach(b => { const on = b.dataset.tab === name; b.setAttribute('aria-selected', on); b.tabIndex = on ? 0 : -1; });
  ['learn', 'cards', 'quiz', 'order'].forEach(s => { $(s).hidden = s !== name; });
  if (name === 'quiz' && !quiz) newQuiz();
  if (name === 'order' && !puzzle) newOrder();
}
function help(on) {
  if (on === !$('help').hidden) return;
  $('help').hidden = !on; $('play').hidden = on; $('help-open').hidden = on; quiet();
  if (on && fromPlay && window.AndroidSupport) AndroidSupport.refresh();
  $(on ? 'help-close' : 'help-open').focus({ preventScroll: true }); scrollTo(0, 0);
}
/* Supporter payments: only in a copy from Google Play, once Play has sent the levels. They unlock nothing. */
const LEVELS = ['supporter_small', 'supporter_medium', 'supporter_large'];
let support = { levels: [], said: '' };
window.__support = state => { support = state; if (L) drawSupport(); };
function drawSupport() {
  const said = { thanks: T().supportThanks, pending: T().supportPending, failed: T().supportFailed }[support.said] || '';
  $('support').hidden = !support.levels.length && !said;
  $('support-text').hidden = !support.levels.length;
  $('support-said').textContent = said;
  $('support-levels').textContent = '';
  support.levels.forEach(l => {
    const b = el('button', 'btn', (T().levels[LEVELS.indexOf(l.id)] || l.name) + ' · ' + l.price);
    b.onclick = () => AndroidSupport.buy(l.id); $('support-levels').append(b);
  });
}
// The phone's back button closes Help first (MainActivity asks)
window.__back = () => { if ($('help').hidden) return false; help(false); return true; };
function draw() {
  document.documentElement.lang = lang;
  document.querySelectorAll('[data-t]').forEach(e => { e.textContent = T()[e.dataset.t]; });
  $('help-open').setAttribute('aria-label', T().helpName); $('lang').value = lang; $('lang').setAttribute('aria-label', T().language);
  $('help-text').innerHTML = fill(T().help, { privacy: PRIVACY, terms: TERMS });
  $('version').textContent = APP ? T().version + APP.version() : '';
  $('ver').textContent = APP ? APP.version().split(' ')[0] : '';
  $('feedback').hidden = !fromPlay;
  drawLearn(); drawCard(); if (quiz) drawQuiz(); if (puzzle) drawOrder(); drawSupport();
}
document.querySelectorAll('[data-tab]').forEach(b => { b.onclick = () => show(b.dataset.tab); });
document.querySelector('nav').onkeydown = e => {
  const t = Array.from(document.querySelectorAll('[data-tab]')), n = t.findIndex(b => b.dataset.tab === tab);
  const to = { ArrowRight: n + 1, ArrowLeft: n - 1, Home: 0, End: t.length - 1 }[e.key];
  if (to === undefined) return;
  e.preventDefault(); const b = t[(to + t.length) % t.length]; show(b.dataset.tab); b.focus();
};
$('help-open').onclick = () => help(true); $('help-close').onclick = () => help(false);
$('lang').onchange = e => { setLang(e.target.value, true); };
$('feedback-btn').onclick = () => APP.openStorePage(T().noPlay);
$('l-hear').onclick = () => hear(at); $('l-slow').onclick = () => hear(at, true);
$('l-back').onclick = () => step(-1); $('l-next').onclick = () => step(1);
$('c-card').onclick = () => { if (pack.length) { turned = !turned; drawCard(); tellCard(); } };
$('c-dir').onclick = () => { welshFirst = !welshFirst; turned = false; drawCard(); };
$('c-hear').onclick = () => { if (pack.length) hear(pack[0]); };
$('c-again').onclick = () => rate(false); $('c-knew').onclick = () => rate(true);
$('q-next').onclick = () => { quiet(); quiz.n++; if (quiz.n < ROUND) { ask(); $('q-opts').firstChild.focus({ preventScroll: true }); } else { drawQuiz(); announce('', $('q-final').textContent + '. ' + $('q-msg').textContent); $('q-new').focus({ preventScroll: true }); } scrollTo(0, 0); };
$('q-new').onclick = () => { quiet(); newQuiz(); $('q-opts').firstChild.focus({ preventScroll: true }); };
$('o-clear').onclick = () => { puzzle.put = []; puzzle.done = false; drawOrder(); }; $('o-check').onclick = checkOrder; $('o-next').onclick = () => { quiet(); newOrder(); };
setLang(lang).then(() => show('learn'));
