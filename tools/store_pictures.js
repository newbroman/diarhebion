// Takes the Play Store pictures from the real page: six captioned phone screens (1080 x 1920), the feature graphic
// (1024 x 500) and the Play icon, into store/graphics/.     node tools/store_pictures.js    (needs Playwright with Chromium)
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path'), http = require('http');
const ROOT = path.resolve(__dirname, '..'), A = path.join(ROOT, 'android/app/src/main/assets'), OUT = path.join(ROOT, 'store/graphics');
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json', '.woff2': 'font/woff2' };
const data = (file, type) => `data:${type};base64,${fs.readFileSync(file).toString('base64')}`;
const face = (name, f) => `@font-face{font-family:${name};src:url(${data(path.join(A, 'fonts', f), 'font/woff2')});font-weight:100 900}`;
const FONT = face('F', 'fraunces-latin-wght-normal.woff2') + face('N', 'newsreader-latin-wght-normal.woff2');
const svg = fs.readFileSync(path.join(ROOT, 'store/icon.svg'), 'utf8');
const flower = svg.replace(/<path fill="#1f6f5c"[^>]*\/>/, '').replace('viewBox="18 18 72 72"', 'viewBox="22 22 64 64"');

const SCREENS = [
  ['63 Welsh proverbs, spoken for you', () => { at = 4; drawLearn(); }],
  ['Hear them slowly and see how to say them', () => { at = 57; drawLearn(); }],
  ['Test yourself with cards', () => { open('cards'); welshFirst = true; pack = [8].concat(pack.filter(i => i !== 8)); turned = true; drawCard(); }],
  ['Ten questions, four proverbs each', () => { open('quiz'); quiz.asks[2] = 9; quiz.n = 2; quiz.right = 2; quiz.opts = [2, 9, 6, 18]; quiz.picked = 9; quiz.right = 3; drawQuiz(); }],
  ['Put the words in order', () => { open('order'); puzzle = { i: 6, words: wordsOf(6), pool: [], put: [] }; const n = puzzle.words.length; puzzle.pool = puzzle.words.map((w, k) => (k + 2) % n); puzzle.put = [0, 1]; drawOrder(''); }],
  ['Easy on the eyes at night', () => { at = 7; drawLearn(); }, 'dark'],
];

(async () => {
  const server = http.createServer((q, r) => {
    const f = path.join(A, path.normalize(decodeURI(q.url.split('?')[0])));
    if (!fs.existsSync(f)) { r.writeHead(404); return r.end(); }
    r.writeHead(200, { 'content-type': TYPES[path.extname(f)] || 'application/octet-stream' }); r.end(fs.readFileSync(f));
  }).listen(0, '127.0.0.1');
  await new Promise(done => server.once('listening', done));
  fs.mkdirSync(OUT, { recursive: true });
  const browser = await chromium.launch();
  const frame = await browser.newPage({ viewport: { width: 1080, height: 1920 } });
  for (const [i, [caption, show, scheme]] of SCREENS.entries()) {
    const page = await browser.newPage({ viewport: { width: 380, height: 640 }, deviceScaleFactor: 2.5, colorScheme: scheme || 'light', locale: 'en-GB' });
    await page.goto(`http://127.0.0.1:${server.address().port}/diarhebion.html`);
    await page.waitForFunction(() => document.getElementById('l-cy').textContent);
    await page.evaluate(show); await page.evaluate(() => document.activeElement.blur()); await page.waitForTimeout(400);
    const shot = (await page.screenshot()).toString('base64');
    await page.close();
    await frame.setContent(`<style>${FONT}*{margin:0;box-sizing:border-box}body{width:1080px;height:1920px;background:#1f6f5c;overflow:hidden;text-align:center}
h1{height:270px;display:flex;align-items:center;justify-content:center;padding:0 90px;color:#fff6dc;font:700 68px/1.12 F;text-wrap:balance}
img{width:950px;border-radius:44px;border:8px solid #15493d;display:block;margin:0 auto}</style><h1>${caption}</h1><img src="data:image/png;base64,${shot}">`);
    await frame.evaluate(() => document.fonts.ready);
    await frame.screenshot({ path: path.join(OUT, `screen_${i + 1}.png`) });
  }
  const wide = await browser.newPage({ viewport: { width: 1024, height: 500 } });
  await wide.setContent(`<style>${FONT}*{margin:0;box-sizing:border-box}body{width:1024px;height:500px;background:#1f6f5c;display:flex;align-items:center;gap:44px;padding:0 64px;color:#fff6dc;overflow:hidden}
svg{width:350px;height:350px;flex:none}h1{font:900 84px/1 F}p{font:500 38px/1.25 N;margin-top:22px}</style>${flower}<div><h1>Diarhebion</h1><p>Welsh proverbs to hear, understand and play with</p></div>`);
  await wide.evaluate(() => document.fonts.ready);
  await wide.screenshot({ path: path.join(OUT, 'feature_graphic_1024x500.png') });
  const icon = await browser.newPage({ viewport: { width: 512, height: 512 } });
  await icon.setContent(`<style>*{margin:0}svg{display:block}</style>${svg}`);
  await icon.screenshot({ path: path.join(OUT, 'icon_512.png') });
  await browser.close(); server.close();
})();
