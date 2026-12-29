// Fails if a proverb lacks a text or a sound file, or if a language lacks a line the page uses.   node tools/check_page.js
const fs = require('fs'), path = require('path'), A = path.join(process.cwd(), 'android/app/src/main/assets');
const read = f => fs.readFileSync(path.join(A, f), 'utf8'), html = read('diarhebion.html'), app = read('app.js'), bad = [];
const P = Function(read('proverbs.js') + ';return PROVERBS')(), langs = fs.readdirSync(A + '/lang').map(f => f.replace('.json', ''));
const listed = [...html.matchAll(/<option value="([\w-]+)"/g)].map(m => m[1]);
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
  for (const k in EN) if (!ui[k] || ui[k].length === 0 || Array.isArray(EN[k]) && ui[k].length !== EN[k].length || marks(ui[k]) !== marks(EN[k])) bad.push(`${l}: ${k}`);
  if (!ui.help.includes(String(P.length))) bad.push(`${l}: help gives another number of proverbs`);
}
for (const m of [...html.matchAll(/data-t="(\w+)"/g), ...app.matchAll(/T\(\)\.(\w+)/g)]) if (!EN[m[1]]) bad.push('no text for ' + m[1]);
if (bad.length) { console.error(bad.join('\n')); process.exit(1); }
console.log(`${P.length} proverbs, languages ${langs.join(', ')}: complete`);
