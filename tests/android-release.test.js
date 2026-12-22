import test from 'node:test';
import assert from 'node:assert/strict';
import {parseRelease,latestRelease,REPOSITORY,API} from '../public/android-release.js';
const make=(tag='v4.4.0-b21',name='DarfinLingo.apk')=>({tag_name:tag,draft:false,prerelease:false,assets:[{state:'uploaded',name,size:873664,digest:'sha256:'+'a'.repeat(64),browser_download_url:'https://github.com/'+REPOSITORY+'/releases/download/'+tag+'/'+name}]});
test('stable release download and monotonically increasing Android version codes',()=>{
 assert.equal(parseRelease(make()).code,100021);
 assert.equal(parseRelease(make('v4.4.0-b22')).code,100022);
 assert.equal(parseRelease(make('v4.3.0','DarfinLingo-4.3.0.apk')).code,43000);
 assert.match(parseRelease(make()).url,/DarfinLingo\.apk$/);
});
test('reject incomplete, untrusted, preview, oversized and unsigned release metadata',()=>{
 for(const mutate of [x=>x.draft=true,x=>x.prerelease=true,x=>x.tag_name='latest',x=>x.assets[0].state='new',x=>x.assets[0].name='other.apk',x=>x.assets[0].digest='',x=>x.assets[0].size=1e10,x=>x.assets[0].browser_download_url='https://evil.test/a.apk',x=>x.assets=[]]){
 const x=make();mutate(x);assert.equal(parseRelease(x),null);
 }
});
test('fresh fetch changes download target and rejects network or asset failures',async()=>{
 let tag='v4.4.0-b21';
 const fetcher=async (url,options)=>{assert.equal(url,API);assert.equal(options.cache,'no-store');return {ok:true,json:async()=>make(tag)}};
 assert.equal((await latestRelease({fetcher})).version,'4.4.0-b21');
 tag='v4.4.0-b23';assert.equal((await latestRelease({fetcher})).version,'4.4.0-b23');
 await assert.rejects(latestRelease({fetcher:async()=>({ok:false})}));
});
