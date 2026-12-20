// Service worker minimal : nécessaire pour que l'application soit installable.
// Pas de gestionnaire « fetch » : les requêtes vont directement au réseau, sans détour par ce fichier
// (un relais qui ne fait que recopier chaque requête ralentissait le chargement).
self.addEventListener('install', () => self.skipWaiting());
self.addEventListener('activate', event => event.waitUntil(self.clients.claim()));
