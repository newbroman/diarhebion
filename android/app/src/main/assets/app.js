// The whole app. Runs on old web views too (Chrome 74, ES2019).
const PRIVACY = 'https://newbroman.github.io/diarhebion/privacy.html';
const TEXT = {
  en: {
    subtitle: 'Learn and play with Welsh proverbs',
    tabLearn: 'Learn', tabCards: 'Cards', tabQuiz: 'Quiz', tabOrder: 'Order',
    hear: 'Listen', slow: 'Slowly', back: 'Back', next: 'Next', helpName: 'Help and settings',
    literally: 'Word for word: ', means: 'What it means: ', sayIt: 'Say it like: ',
    sounds: 'Welsh has sounds English does not. “Ll” is a breathy “hl”, “dd” is the “th” in “this”, and “ch” is as in “loch”.',
    flipTip: 'Tap the card to turn it over.', again: 'Show again', knew: 'I knew it', front: 'English', dirTo: 'English first', dirFrom: 'Welsh first',
    done: 'You have been through all the cards. Tap one of the buttons to shuffle them.',
    which: 'Which Welsh proverb means this?', score: n => 'Score ' + n, right: 'Right!', wrong: 'Not this time. The right one is green.',
    playAgain: 'Play again', of: (a, b) => a + ' of ' + b,
    marks: ['Keep going. It comes with practice.', 'Da iawn! Well done.', 'Gwych! Excellent.'],
    clear: 'Clear', check: 'Check', another: 'Another proverb', orderTip: 'Tap the words in the right order. Tap a word again to take it back.',
    orderRight: 'Right!', orderMore: 'Use all the words first.', orderWrong: 'Not quite. Try again.',
    noSound: 'The sound could not be played.', close: 'Back to the proverbs', language: 'Language', feedback: 'Rate or comment on Google Play', version: 'Version ',
    help: `<h2>How it works</h2>
<p><b>Learn</b> goes through 63 proverbs: the Welsh, how to say it, what it says word for word and what it means.</p>
<p><b>Cards</b> lets you test yourself. “Show again” puts the card back in the pack.</p>
<p><b>Quiz</b> gives you a meaning and four proverbs. <b>Order</b> gives you the words of a proverb to put in order.</p>
<h2>About</h2>
<p>The proverbs are traditional. The translations and sound guides are a learner's help, not a scholarly edition. The Welsh is a computer voice, so a Welsh speaker may say some things differently.</p>
<p>The app works without the internet. It has no accounts, no adverts and no tracking.</p>
<p><a href="${PRIVACY}">Privacy policy</a></p>
<h2>Thanks</h2>
<p>The Welsh voice was made by the Language Technologies Unit at Bangor University and placed in the public domain. The app is not connected with the university.</p>
<p>Typefaces: Fraunces and Newsreader, under the SIL Open Font License.</p>
<p>Made by Martin Hollingham, Hollingham Apps.</p>`,
  },
  pl: {
    subtitle: 'Poznaj walijskie przysłowia i baw się nimi',
    tabLearn: 'Nauka', tabCards: 'Fiszki', tabQuiz: 'Quiz', tabOrder: 'Układanka',
    hear: 'Posłuchaj', slow: 'Powoli', back: 'Wstecz', next: 'Dalej', helpName: 'Pomoc i ustawienia',
    literally: 'Dosłownie: ', means: 'Co znaczy: ', sayIt: 'Wymowa (zapis angielski): ',
    sounds: 'Walijski ma dźwięki, których nie ma w polskim. „Ll” to bezdźwięczne, „dmuchane” l, „dd” brzmi jak „th” w angielskim „this”, a „ch” jak w słowie „chleb”.',
    flipTip: 'Dotknij karty, aby ją odwrócić.', again: 'Powtórz', knew: 'Umiem to', front: 'Polski', dirTo: 'Najpierw polski', dirFrom: 'Najpierw walijski',
    done: 'To już wszystkie karty. Dotknij jednego z przycisków, aby je przetasować.',
    which: 'Które walijskie przysłowie to znaczy?', score: n => 'Wynik: ' + n, right: 'Dobrze!', wrong: 'Tym razem nie. Właściwe jest zielone.',
    playAgain: 'Zagraj jeszcze raz', of: (a, b) => a + ' z ' + b,
    marks: ['Próbuj dalej. Trening czyni mistrza.', 'Da iawn! Dobra robota.', 'Gwych! Świetnie.'],
    clear: 'Wyczyść', check: 'Sprawdź', another: 'Następne przysłowie', orderTip: 'Dotykaj słów we właściwej kolejności. Dotknij słowa jeszcze raz, aby je cofnąć.',
    orderRight: 'Dobrze!', orderMore: 'Najpierw użyj wszystkich słów.', orderWrong: 'Niezupełnie. Spróbuj jeszcze raz.',
    noSound: 'Nie udało się odtworzyć dźwięku.', close: 'Wróć do przysłów', language: 'Język', feedback: 'Oceń lub skomentuj w Google Play', version: 'Wersja ',
    help: `<h2>Jak to działa</h2>
<p><b>Nauka</b> prowadzi przez 63 przysłowia: tekst walijski, wymowa, znaczenie słowo w słowo i sens.</p>
<p><b>Fiszki</b> pozwalają się sprawdzić. „Powtórz” wkłada kartę z powrotem do talii.</p>
<p><b>Quiz</b> podaje znaczenie i cztery przysłowia. <b>Układanka</b> podaje słowa przysłowia do ułożenia w kolejności.</p>
<h2>O aplikacji</h2>
<p>Przysłowia są tradycyjne. Tłumaczenia i zapis wymowy mają pomagać w nauce i nie są opracowaniem naukowym. Walijski głos jest komputerowy, więc Walijczyk może powiedzieć coś inaczej.</p>
<p>Aplikacja działa bez internetu. Nie ma kont, reklam ani śledzenia.</p>
<p><a href="${PRIVACY}">Polityka prywatności (po angielsku)</a></p>
<h2>Podziękowania</h2>
<p>Walijski głos stworzył zespół Language Technologies Unit na Uniwersytecie w Bangor i udostępnił go w domenie publicznej. Aplikacja nie jest związana z uczelnią.</p>
<p>Kroje pisma: Fraunces i Newsreader, na licencji SIL Open Font License.</p>
<p>Autor: Martin Hollingham, Hollingham Apps.</p>`,
  },
};

const $ = id => document.getElementById(id);
const APP = window.AndroidApp;
const store = { get(k) { try { return localStorage.getItem(k); } catch (e) { return null; } }, set(k, v) { try { localStorage.setItem(k, v); } catch (e) { /* not kept */ } } };
const shuffle = a => { a = a.slice(); for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
const all = () => PROVERBS.map((_, i) => i);
const quote = s => lang === 'pl' ? '„' + s + '”' : '“' + s + '”';
const el = (tag, cls, text) => { const e = document.createElement(tag); if (cls) e.className = cls; if (text !== undefined) e.textContent = text; return e; };

let lang = store.get('lang') || (navigator.language || 'en').slice(0, 2);
if (!TEXT[lang]) lang = 'en';
const T = () => TEXT[lang];
const tr = i => PROVERBS[i][lang];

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
    window.__played = [i, !!slow, sound.duration];
  } catch (e) { if (mine === wanted) say(T().noSound); }
}
function hush() { try { if (playing) playing.stop(); } catch (e) { /* already over */ } playing = null; }
function say(text) { const n = tab === 'order' ? $('o-note') : tab === 'quiz' ? $('q-note') : null; if (n) n.textContent = text; else if (window.AndroidApp) APP.toast(text); }
document.addEventListener('visibilitychange', () => { if (document.hidden) { wanted++; hush(); } });

/* Learn */
let at = Math.min(Math.max(0, parseInt(store.get('at') || '0', 10) || 0), PROVERBS.length - 1);
function drawLearn() {
  const p = PROVERBS[at], t = tr(at);
  $('l-cy').textContent = p.cy; $('l-say').textContent = T().sayIt + p.say;
  $('l-tr').textContent = quote(t.t); $('l-lit').textContent = T().literally + t.lit;
  $('l-mean').textContent = T().means + t.mean;
  $('l-count').textContent = T().of(at + 1, PROVERBS.length);
}
function step(d) { at = (at + d + PROVERBS.length) % PROVERBS.length; store.set('at', at); wanted++; hush(); drawLearn(); }

/* Cards */
let pack = shuffle(all()), turned = false, welshFirst = false;
function drawCard() {
  const c = $('c-card'), over = !pack.length;
  c.textContent = '';
  $('c-count').textContent = over ? '' : lang === 'pl' ? 'Zostało: ' + pack.length : pack.length + ' left';
  $('c-dir').textContent = welshFirst ? T().dirFrom : T().dirTo;
  $('c-hear').disabled = over;
  if (over) { c.append(el('span', 'tr', T().done)); return; }
  const p = PROVERBS[pack[0]], t = tr(pack[0]), welsh = turned !== welshFirst;
  c.append(el('span', 'side', welsh ? 'Cymraeg' : T().front));
  if (welsh) { const w = el('span', 'cy', p.cy); w.lang = 'cy'; c.append(w, el('span', 'say', p.say)); }
  else c.append(el('span', 'cy', quote(t.t)));
  if (turned) c.append(el('span', 'lit', T().literally + t.lit));
}
function rate(knew) {
  if (!pack.length) pack = shuffle(all());
  else { const i = pack.shift(); if (!knew) pack.splice(Math.min(pack.length, 6), 0, i); }
  turned = false; wanted++; hush(); drawCard();
}

/* Quiz */
const ROUND = 10;
let quiz = null;
function newQuiz() { quiz = { asks: shuffle(all()).slice(0, ROUND), n: 0, right: 0, picked: null, opts: [] }; ask(); }
function ask() {
  const i = quiz.asks[quiz.n]; quiz.picked = null;
  quiz.opts = shuffle([i].concat(shuffle(all().filter(x => x !== i)).slice(0, 3)));
  drawQuiz();
}
function drawQuiz() {
  const over = quiz.n >= ROUND;
  $('q-play').hidden = over; $('q-end').hidden = !over;
  if (over) {
    $('q-final').textContent = T().of(quiz.right, ROUND);
    $('q-msg').textContent = T().marks[quiz.right >= 9 ? 2 : quiz.right >= 5 ? 1 : 0]; return;
  }
  const i = quiz.asks[quiz.n], done = quiz.picked !== null;
  $('q-count').textContent = T().of(quiz.n + 1, ROUND); $('q-score').textContent = T().score(quiz.right);
  $('q-ask').textContent = quote(tr(i).t);
  $('q-note').textContent = done ? (quiz.picked === i ? T().right : T().wrong) : '';
  $('q-next').hidden = !done;
  $('q-opts').textContent = '';
  quiz.opts.forEach(o => {
    const b = el('button', 'opt' + (done && o === i ? ' right' : done && o === quiz.picked ? ' wrong' : ''), PROVERBS[o].cy);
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
  puzzle = { i, words, pool, put: [] }; drawOrder('');
}
function drawOrder(note) {
  $('o-tr').textContent = quote(tr(puzzle.i).t); $('o-note').textContent = note || '';
  const chip = (k, tap) => { const b = el('button', 'word', puzzle.words[k]); b.onclick = tap; return b; };
  $('o-target').textContent = ''; $('o-pool').textContent = '';
  puzzle.put.forEach((k, n) => $('o-target').append(chip(k, () => { puzzle.put.splice(n, 1); drawOrder(); })));
  puzzle.pool.filter(k => !puzzle.put.includes(k)).forEach(k => $('o-pool').append(chip(k, () => { puzzle.put.push(k); drawOrder(); })));
}
function checkOrder() {
  if (puzzle.put.length < puzzle.words.length) return drawOrder(T().orderMore);
  const ok = puzzle.put.map(k => puzzle.words[k]).join(' ') === puzzle.words.join(' ');
  drawOrder(ok ? T().orderRight : T().orderWrong);
  if (ok) hear(puzzle.i);
}

/* Screens */
let tab = 'learn';
function open(name) {
  tab = name; wanted++; hush();
  document.querySelectorAll('[data-tab]').forEach(b => b.setAttribute('aria-selected', b.dataset.tab === name));
  ['learn', 'cards', 'quiz', 'order'].forEach(s => { $(s).hidden = s !== name; });
  if (name === 'quiz' && !quiz) newQuiz();
  if (name === 'order' && !puzzle) newOrder();
}
function help(show) {
  if (show === !$('help').hidden) return;
  $('help').hidden = !show; $('play').hidden = show; $('help-open').hidden = show; wanted++; hush(); scrollTo(0, 0);
}
// The phone's back button closes Help first (MainActivity asks)
window.__back = () => { if ($('help').hidden) return false; help(false); return true; };
function draw() {
  document.documentElement.lang = lang;
  document.querySelectorAll('[data-t]').forEach(e => { e.textContent = T()[e.dataset.t]; });
  $('help-open').setAttribute('aria-label', T().helpName); $('lang').value = lang; $('lang').setAttribute('aria-label', T().language);
  $('help-text').innerHTML = T().help;
  $('version').textContent = APP ? T().version + APP.version() : '';
  $('feedback').hidden = !(APP && APP.fromPlay());
  drawLearn(); drawCard(); if (quiz) drawQuiz(); if (puzzle) drawOrder();
}
document.querySelectorAll('[data-tab]').forEach(b => { b.onclick = () => open(b.dataset.tab); });
$('help-open').onclick = () => help(true); $('help-close').onclick = () => help(false);
$('lang').onchange = e => { lang = e.target.value; store.set('lang', lang); draw(); };
$('feedback-btn').onclick = () => APP.openStorePage();
$('l-hear').onclick = () => hear(at); $('l-slow').onclick = () => hear(at, true);
$('l-back').onclick = () => step(-1); $('l-next').onclick = () => step(1);
$('c-card').onclick = () => { if (pack.length) { turned = !turned; drawCard(); } };
$('c-dir').onclick = () => { welshFirst = !welshFirst; turned = false; drawCard(); };
$('c-hear').onclick = () => { if (pack.length) hear(pack[0]); };
$('c-again').onclick = () => rate(false); $('c-knew').onclick = () => rate(true);
$('q-next').onclick = () => { quiz.n++; if (quiz.n < ROUND) ask(); else drawQuiz(); scrollTo(0, 0); };
$('q-new').onclick = newQuiz;
$('o-clear').onclick = () => { puzzle.put = []; drawOrder(); }; $('o-check').onclick = checkOrder; $('o-next').onclick = newOrder;
draw(); open('learn');
