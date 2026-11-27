// Service worker minimal : nécessaire pour que l'application soit installable.
// Le planning reste toujours chargé en direct (pas de cache).
self.addEventListener('install', () => self.skipWaiting());
self.addEventListener('activate', event => event.waitUntil(self.clients.claim()));
self.addEventListener('fetch', event => event.respondWith(fetch(event.request)));
