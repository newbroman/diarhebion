// Fails if a proverb lacks a text or a sound file, or if a language lacks a line the app uses.   node tools/check_texts.js
const fs = require('fs'), path = require('path'), A = path.join(process.cwd(), 'android/app/src/main/assets');
const read = f => fs.readFileSync(path.join(A, f), 'utf8'), bad = [];
const P = JSON.parse(read('proverbs.json')), langs = fs.readdirSync(A + '/lang').map(f => f.replace('.json', ''));
const K = path.join(A, '../java/uk/newbroman/diarhebion'), app = fs.readdirSync(K).map(f => fs.readFileSync(path.join(K, f), 'utf8')).join('\n');
const listed = [...app.match(/NAMES = linkedMapOf\(([^)]*\)?[^)]*)\n/s)[0].matchAll(/"([\w-]+)" to "/g)].map(m => m[1]);
if (listed.slice().sort().join() !== langs.slice().sort().join()) bad.push(`languages offered (${listed}) and files (${langs}) differ`);
P.forEach((p, i) => {
  const n = String(i + 1).padStart(2, '0');
  if (!p.cy || !p.say) bad.push(`${n}: no Welsh or sound guide`);
  ['', 's'].forEach(s => { const f = `${A}/audio/${n}${s}.mp3`; if (!fs.existsSync(f) || fs.statSync(f).size < 3000) bad.push(`${n}${s}.mp3 missing or too short`); });
});
if (new Set(P.map(p => p.cy)).size !== P.length) bad.push('a proverb comes twice');
const EN = JSON.parse(read('lang/en.json')).ui, marks = s => (String(s).match(/\{\w+\}|<\/?\w+/g) || []).sort().join();
for (const l of langs) {
  const { ui, proverbs } = JSON.parse(read(`lang/${l}.json`));
  if (proverbs.length !== P.length) bad.push(`${l}: ${proverbs.length} proverbs`);
  proverbs.forEach((p, i) => ['t', 'lit', 'mean'].forEach(k => { if (!p[k]) bad.push(`${l} ${i + 1}: no ${k}`); }));
  // English has its sound guide in proverbs.json, and Welsh shows that one
  proverbs.forEach((p, i) => { if (!p.say !== ['en', 'cy'].includes(l)) bad.push(`${l} ${i + 1}: sound guide`); });
  for (const k in EN) if (!ui[k] || ui[k].length === 0 || Array.isArray(EN[k]) && ui[k].length !== EN[k].length || marks(ui[k]) !== marks(EN[k])) bad.push(`${l}: ${k}`);
  if (!ui.help.includes(String(P.length))) bad.push(`${l}: help gives another number of proverbs`);
}
const used = new Set([...app.matchAll(/(?:\bt|texts)\[([^\]]+)\]|(?:say|fill|list)\(("\w+")|note = ([^\n]+)|key: |"(tab\w+)"/g)].flatMap(m => (m.slice(1).join(' ').match(/"(\w+)"/g) || []).concat(m[4] ? `"${m[4]}"` : [])).map(k => k.replace(/"/g, '')));
for (const k of used) if (!(k in EN)) bad.push('no text for ' + k);
for (const k in EN) if (!used.has(k)) bad.push('never used: ' + k);
if (bad.length) { console.error(bad.join('\n')); process.exit(1); }
console.log(`${P.length} proverbs, languages ${langs.join(', ')}: complete`);
