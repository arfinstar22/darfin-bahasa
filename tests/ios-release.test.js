import test from 'node:test';
import assert from 'node:assert/strict';
import {parseIOSRelease} from '../public/ios-download.js';
const names=['DarfinLingo-iOS-Xcode.zip','DarfinLingo-iOS-unsigned.ipa','DarfinLingo-iOS-Simulator.zip'];
const sample={tag_name:'ios-latest',draft:false,prerelease:true,assets:names.map(name=>({name,state:'uploaded',size:1024,digest:'sha256:'+'f'.repeat(64),browser_download_url:'https://github.com/arfinstar22/darfin-bahasa/releases/download/ios-latest/'+name}))};
test('iOS release is separate from Android and uses exactly three known official artifacts',()=>{assert.equal(Object.keys(parseIOSRelease(sample)).length,3);assert.equal(parseIOSRelease({...sample,tag_name:'v4.4.0-b22'}),null);assert.equal(parseIOSRelease({...sample,draft:true}),null);assert.equal(parseIOSRelease({...sample,assets:sample.assets.slice(1)}),null);assert.equal(Object.keys(parseIOSRelease({...sample,assets:sample.assets.slice(0,1)})).length,1)});
test('untrusted URL or missing digest cannot be a download',()=>{const a=structuredClone(sample);a.assets[0].browser_download_url='https://example.com/evil.zip';assert.equal(parseIOSRelease(a),null);const b=structuredClone(sample);delete b.assets[1].digest;assert.equal(parseIOSRelease(b)['DarfinLingo-iOS-unsigned.ipa'],undefined)});
