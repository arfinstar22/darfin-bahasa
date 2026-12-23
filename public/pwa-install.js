/** Safari does not expose a programmatic Add to Home Screen prompt. */
export const isInstalled=(nav=globalThis.navigator,win=globalThis.window)=>
  nav?.standalone===true||Boolean(win?.matchMedia?.('(display-mode: standalone)')?.matches)||Boolean(win?.matchMedia?.('(display-mode: fullscreen)')?.matches);
export const isAppleMobile=(nav=globalThis.navigator)=>
  /iPhone|iPad|iPod/i.test(nav?.userAgent||'')||(nav?.platform==='MacIntel'&&(nav?.maxTouchPoints||0)>1);
export function syncInstalledState(doc=document,nav=globalThis.navigator,win=globalThis.window){
  const installed=isInstalled(nav,win);
  doc.documentElement.toggleAttribute('data-installed',installed);
  return installed;
}
export function initPwaInstall(doc=document,nav=globalThis.navigator,win=globalThis.window){
  const dialog=doc.getElementById?.('pwa-install-dialog');
  if(!dialog)return;
  const sync=()=>syncInstalledState(doc,nav,win);
  sync();
  win.matchMedia?.('(display-mode: standalone)')?.addEventListener?.('change',sync);
  win.addEventListener('pageshow',sync);
  let trigger=null;
  const close=()=>{
    if(dialog.open&&typeof dialog.close==='function')dialog.close();
    else dialog.removeAttribute('open');
    doc.documentElement.classList.remove('pwa-dialog-open');
    if(trigger?.isConnected)trigger.focus({preventScroll:true});
    trigger=null;
  };
  const open=(button)=>{
    if(sync()||dialog.open)return;
    if(doc.getElementById('confirmation-dialog')?.open)return;
    trigger=button;
    doc.getElementById('pwa-desktop-note').hidden=isAppleMobile(nav);
    doc.documentElement.classList.add('pwa-dialog-open');
    if(typeof dialog.showModal==='function')dialog.showModal();
    else dialog.setAttribute('open','');
    doc.getElementById('pwa-install-close').focus({preventScroll:true});
  };
  doc.addEventListener('click',e=>{
    const button=e.target.closest?.('[data-pwa-install]');
    if(button){e.preventDefault();open(button);}
    else if(e.target.closest?.('[data-pwa-close]'))close();
    else if(e.target===dialog){
      const rect=dialog.getBoundingClientRect();
      if(e.clientX<rect.left||e.clientX>rect.right||e.clientY<rect.top||e.clientY>rect.bottom)close();
    }
  });
  dialog.addEventListener('cancel',e=>{e.preventDefault();close()});
  dialog.addEventListener('close',()=>{doc.documentElement.classList.remove('pwa-dialog-open')});
  const url=new URL(win.location.href);
  if(url.searchParams.get('install')==='ios'){
    url.searchParams.delete('install');
    win.history.replaceState(null,'',url.pathname+url.search+url.hash);
    open(null);
  }
  return {open,close};
}
