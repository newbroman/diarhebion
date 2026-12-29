// Fails if a proverb lacks a text or a sound file, or if a language lacks a line the page uses.   node tools/check_page.js
const fs = require('fs'), path = require('path'), A = path.join(process.cwd(), 'android/app/src/main/assets');
const P = Function(fs.readFileSync(A + '/proverbs.js', 'utf8') + ';return PROVERBS')(), bad = [];
const app = fs.readFileSync(A + '/app.js', 'utf8'), html = fs.readFileSync(A + '/diarhebion.html', 'utf8');
const TEXT = Function(app.slice(app.indexOf('const PRIVACY'), app.indexOf('\nconst $ =')) + ';return TEXT')(), langs = Object.keys(TEXT);
P.forEach((p, i) => {
  const n = String(i + 1).padStart(2, '0');
  if (!p.cy || !p.say) bad.push(`${n}: no Welsh or sound guide`);
  langs.forEach(l => ['t', 'lit', 'mean'].forEach(k => { if (!p[l] || !p[l][k]) bad.push(`${n}: no ${l}.${k}`); }));
  ['', 's'].forEach(s => { const f = `${A}/audio/${n}${s}.mp3`; if (!fs.existsSync(f) || fs.statSync(f).size < 3000) bad.push(`${n}${s}.mp3 missing or too short`); });
});
if (new Set(P.map(p => p.cy)).size !== P.length) bad.push('a proverb comes twice');
langs.forEach(l => { Object.keys(TEXT.en).forEach(k => { if (typeof TEXT[l][k] !== typeof TEXT.en[k]) bad.push(`${l}: ${k}`); }); if (!TEXT[l].help.includes(String(P.length))) bad.push(`${l}: help gives another number of proverbs`); });
for (const m of html.matchAll(/data-t="(\w+)"/g)) if (!TEXT.en[m[1]]) bad.push('no text for ' + m[1]);
if (bad.length) { console.error(bad.join('\n')); process.exit(1); }
console.log(`${P.length} proverbs, languages ${langs.join(', ')}: complete`);
