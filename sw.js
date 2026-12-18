self.oninstall=e=>e.waitUntil(caches.open('sarisync-2').then(c=>c.addAll(['./','./index.html'])))
self.onfetch=e=>e.respondWith(caches.open('sarisync-2').then(c=>c.match(e.request)).then(hit=>hit||fetch(e.request)))

