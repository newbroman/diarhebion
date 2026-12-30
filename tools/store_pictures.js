// Frames the Play Store pictures from the tested screens: six captioned phone screens (1080 x 1920), the feature graphic
// (1024 x 500) and the Play icon, into store/graphics/. The screens come from the branch "claude/shots", which the
// workflow "Android check" fills.     node tools/store_pictures.js <folder with those pictures>    (needs Playwright with Chromium)
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
const ROOT = path.resolve(__dirname, '..'), OUT = path.join(ROOT, 'store/graphics'), SHOTS = process.argv[2];
const data = (file, type) => `data:${type};base64,${fs.readFileSync(file).toString('base64')}`;
const face = (name, f) => `@font-face{font-family:${name};src:url(${data(path.join(ROOT, 'android/app/src/main/res/font', f), 'font/ttf')})}`;
const FONT = face('F', 'fraunces_700.ttf') + face('N', 'newsreader_500.ttf');
const svg = fs.readFileSync(path.join(ROOT, 'store/icon.svg'), 'utf8');
const flower = svg.replace(/<path fill="#1f6f5c"[^>]*\/>/, '').replace('viewBox="18 18 72 72"', 'viewBox="22 22 64 64"');

const SCREENS = [
  ['63 Welsh proverbs, spoken for you', 'en-w411dp-learn4'],
  ['Record yourself beside the Welsh voice', 'en-w411dp-3-recorded'],
  ['Find any proverb, keep your favourites', 'en-w411dp-4-list'],
  ['A quiz to read or to hear', 'en-w411dp-11-quiz-hear'],
  ['Put the words in order', 'en-w411dp-14-order-tried'],
  ['Cards that bring back the hard ones', 'en-w360dp-dark-7-card-turned'],
];

(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const browser = await chromium.launch();
  const frame = await browser.newPage({ viewport: { width: 1080, height: 1920 } });
  for (const [i, [caption, shot]] of SCREENS.entries()) {
    await frame.setContent(`<style>${FONT}*{margin:0;box-sizing:border-box}body{width:1080px;height:1920px;background:#1f6f5c;overflow:hidden;text-align:center}
h1{height:250px;display:flex;align-items:center;justify-content:center;padding:0 90px;color:#fff6dc;font:700 66px/1.12 F;text-wrap:balance}
img{height:1620px;border-radius:44px;border:8px solid #15493d;display:block;margin:0 auto}</style><h1>${caption}</h1><img src="${data(path.join(SHOTS, shot + '.png'), 'image/png')}">`);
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
  await browser.close();
})();
