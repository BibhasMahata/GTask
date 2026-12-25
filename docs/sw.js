const CACHE_NAME = 'gtask-pwa-v2.40';
const CORE_ASSETS = [
  './',
  './index.html',
  './privacy.html',
  './styles.css?v=2.39',
  './app.js?v=2.39',
  './manifest.webmanifest',
  './assets/icon-192.png',
  './assets/icon-512.png',
  './assets/icon-oled-192.png',
  './assets/icon-oled-512.png',
  './assets/icon-sky-192.png',
  './assets/icon-sky-512.png',
  './assets/icon-crimson-192.png',
  './assets/icon-crimson-512.png',
  './assets/icon-solstice-192.png',
  './assets/icon-solstice-512.png',
  './assets/icon-aurora-192.png',
  './assets/icon-aurora-512.png',
  './assets/icon-eternal-192.png',
  './assets/icon-eternal-512.png',
  './assets/badge_14.png',
  './assets/badge_28.png',
  './assets/badge_60.png',
  './assets/badge_180.png'
];

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE_NAME).then(cache => cache.addAll(CORE_ASSETS)).then(() => self.skipWaiting())
  );
});

self.addEventListener('message', event => {
  if (event.data && event.data.type === 'SKIP_WAITING') {
    self.skipWaiting();
  }
});

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys().then(keys =>
      Promise.all(keys.filter(k => k !== CACHE_NAME).map(k => caches.delete(k)))
    ).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', event => {
  const req = event.request;
  if (req.method !== 'GET') return;
  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;

  // Network-first with cache:'no-cache' so GitHub Pages 10-min HTTP cache never serves stale app.js
  event.respondWith(
    fetch(req, { cache: 'no-cache' }).then(networkRes => {
      if (networkRes && networkRes.status === 200 && networkRes.type === 'basic') {
        const clone = networkRes.clone();
        caches.open(CACHE_NAME).then(cache => cache.put(req, clone));
      }
      return networkRes;
    }).catch(() => caches.match(req))
  );
});
