import test from 'node:test';
import assert from 'node:assert/strict';
import {readFile} from 'node:fs/promises';
import {isInstalled,isAppleMobile} from '../public/pwa-install.js';
test('iOS standalone and installed display mode hide install promotion',()=>{
  assert.equal(isInstalled({standalone:true},{}),true);
  assert.equal(isInstalled({}, {matchMedia:q=>({matches:q.includes('standalone')})}),true);
  assert.equal(isInstalled({}, {matchMedia:()=>({matches:false})}),false);
});
test('iPhone and desktop-mode iPad are recognized, Mac desktop is not',()=>{
  assert.equal(isAppleMobile({userAgent:'Mozilla iPhone'}),true);
  assert.equal(isAppleMobile({platform:'MacIntel',maxTouchPoints:5}),true);
  assert.equal(isAppleMobile({platform:'MacIntel',maxTouchPoints:0}),false);
});
test('standalone manifest, iOS icon, direct modal and legacy redirect are connected',async()=>{
 const manifest=JSON.parse(await readFile('public/manifest.webmanifest','utf8'));
 const html=await readFile('public/index.html','utf8'), app=await readFile('public/app.js','utf8'),sw=await readFile('public/sw.js','utf8'),legacy=await readFile('public/ios.html','utf8');
 assert.equal(manifest.display,'standalone');assert.equal(manifest.start_url,'./');
 assert.match(html,/apple-touch-icon[^>]+icon-192.png/);assert.match(html,/apple-mobile-web-app-capable[^>]+yes/);
 assert.match(html,/id="pwa-install-dialog"/);assert.match(app,/data-pwa-install/);assert.match(app,/initPwaInstall\(\)/);assert.match(sw,/pwa-install\.js/);assert.match(legacy,/url=\.\/\?install=ios/);assert.doesNotMatch(legacy,/unsigned\.ipa/);assert.doesNotMatch(app,/href="\.\/ios\.html"/);
});
