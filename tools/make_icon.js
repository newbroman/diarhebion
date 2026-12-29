// Draws the daffodil icon: the three Android drawables and store/icon.svg.   node tools/make_icon.js
const fs = require('fs'), path = require('path'), R = path.join(__dirname, '..'), D = path.join(R, 'android/app/src/main/res/drawable');
// Android shows the middle 72 of 108 units; the flower stays inside the middle 60.
const petal = 'M54 54C42 40 43 29 54 24C65 29 66 40 54 54Z', circle = r => `M${54 - r} 54a${r} ${r} 0 1 0 ${2 * r} 0a${r} ${r} 0 1 0 ${-2 * r} 0Z`;
const V = body => `<!-- Drawn by tools/make_icon.js: change it there. -->\n<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n${body}</vector>\n`;
const P = (d, c, x = '') => `    <path android:pathData="${d}" android:fillColor="${c}"${x} />\n`;
const petals = c => [0, 60, 120, 180, 240, 300].map(a => `    <group android:rotation="${a}" android:pivotX="54" android:pivotY="54">\n    ${P(petal, c, ' android:strokeColor="#15493d" android:strokeWidth="1"')}    </group>\n`).join('');
fs.mkdirSync(D, { recursive: true });
fs.writeFileSync(D + '/ic_launcher_background.xml', V(P('M0 0H108V108H0Z', '#1f6f5c')));
fs.writeFileSync(D + '/ic_launcher_foreground.xml', V(petals('#f0c03c') + P(circle(10), '#e07b2a') + P(circle(5.5), '#a94a12')));
fs.writeFileSync(D + '/ic_launcher_monochrome.xml', V(petals('#ffffff') + `    <path android:pathData="${circle(10)}" android:strokeColor="#000000" android:strokeWidth="2" android:fillColor="#ffffff" />\n`));
fs.writeFileSync(R + '/store/icon.svg', `<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="18 18 72 72"><path fill="#1f6f5c" d="M0 0H108V108H0Z"/>${[0, 60, 120, 180, 240, 300].map(a => `<path d="${petal}" fill="#f0c03c" stroke="#15493d" transform="rotate(${a} 54 54)"/>`).join('')}<path d="${circle(10)}" fill="#e07b2a"/><path d="${circle(5.5)}" fill="#a94a12"/></svg>\n`);
