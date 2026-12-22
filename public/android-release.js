// Read only the official public GitHub release. No token or stale hard-coded APK version.
export const REPOSITORY='arfinstar22/darfin-bahasa';
export const RELEASES='https://github.com/'+REPOSITORY+'/releases/latest';
export const API='https://api.github.com/repos/'+REPOSITORY+'/releases/latest';
export function parseRelease(payload){
  if(!payload||payload.draft||payload.prerelease)return null;
  const tag=String(payload.tag_name||'');
  const match=/^v(\d{1,2})\.(\d{1,2})\.(\d{1,2})(?:-b(\d{1,8}))?$/.exec(tag);
  if(!match)return null;
  const version=tag.slice(1),code=match[4]?100000+Number(match[4]):10000*Number(match[1])+1000*Number(match[2])+100*Number(match[3]);
  if(!Number.isSafeInteger(code)||code<=0)return null;
  const base='https://github.com/'+REPOSITORY+'/releases/download/'+tag+'/';
  const asset=(Array.isArray(payload.assets)?payload.assets:[]).find(a=>
    (a.name==='DarfinLingo.apk'||a.name==='DarfinLingo-'+version+'.apk')&&a.state==='uploaded'&&
    a.browser_download_url===base+a.name&&Number.isSafeInteger(a.size)&&a.size>0&&a.size<=100*1024*1024&&
    /^sha256:[a-f0-9]{64}$/i.test(a.digest||''));
  if(!asset)return null;
  return {version,code,url:asset.browser_download_url,size:asset.size,sha256:asset.digest.slice(7).toLowerCase()};
}
export async function latestRelease({fetcher=fetch,signal}={}){
 const res=await fetcher(API,{headers:{Accept:'application/vnd.github+json'},cache:'no-store',signal});
 if(!res.ok)throw Error('Rilis tidak tersedia');
 const release=parseRelease(await res.json());
 if(!release)throw Error('APK rilis tidak tersedia');
 return release;
}
