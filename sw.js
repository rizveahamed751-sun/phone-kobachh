/* Phone Kobach service worker — keeps the app working without internet. Bump VERSION on every release. */
const VERSION='pk-v2';
const FILES=["/", "/index.html", "/favicon.svg", "/manifest.webmanifest", "/icons/icon-192.png", "/icons/icon-512.png", "/icons/icon-maskable-512.png", "/icons/apple-touch-icon.png", "/fonts/hind-siliguri-bengali-400-normal.woff2", "/fonts/hind-siliguri-bengali-500-normal.woff2", "/fonts/hind-siliguri-bengali-600-normal.woff2", "/fonts/hind-siliguri-bengali-700-normal.woff2", "/fonts/hind-siliguri-latin-400-normal.woff2", "/fonts/hind-siliguri-latin-500-normal.woff2", "/fonts/hind-siliguri-latin-600-normal.woff2", "/fonts/hind-siliguri-latin-700-normal.woff2", "/fonts/poppins-latin-500-normal.woff2", "/fonts/poppins-latin-600-normal.woff2", "/fonts/poppins-latin-700-normal.woff2"];
self.addEventListener('install',e=>{e.waitUntil(caches.open(VERSION).then(c=>c.addAll(FILES)).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==VERSION).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{
  const r=e.request; if(r.method!=='GET')return;
  const u=new URL(r.url); if(u.origin!==location.origin)return;
  if(r.mode==='navigate'){
    // newest page when online, saved copy when offline
    e.respondWith(fetch(r).then(res=>{const c=res.clone();caches.open(VERSION).then(x=>x.put('/index.html',c));return res}).catch(()=>caches.match('/index.html')));
    return;
  }
  e.respondWith(caches.match(r).then(hit=>hit||fetch(r).then(res=>{if(res.ok){const c=res.clone();caches.open(VERSION).then(x=>x.put(r,c))}return res})));
});
