/* Transición de carga entre pantallas: barra naranja superior y, si tarda más de 150 ms, una pantallita de carga.
   No cambia el envío de los formularios ni deshabilita nada. Se desactiva con prefers-reduced-motion. */
(function () {
  'use strict';
  if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) { return; }

  var RETARDO_PANTALLA = 120;   // ms antes de mostrar la pantallita
  var LIMITE = 15000;           // ms: si la navegación no ocurre (cancelada, descarga), se apaga todo
  var barra, pantalla, tPantalla, tLimite;

  function crear() {
    if (barra) { return; }
    barra = document.createElement('div');
    barra.className = 'nav-barra';
    barra.setAttribute('aria-hidden', 'true');
    pantalla = document.createElement('div');
    pantalla.className = 'nav-carga';
    pantalla.setAttribute('aria-hidden', 'true');
    var logo = document.querySelector('.marca img, .login-tarjeta .logo img');
    if (logo) {
      var img = document.createElement('img');
      img.src = logo.currentSrc || logo.src;
      img.alt = '';
      pantalla.appendChild(img);
    }
    var texto = document.createElement('span');
    texto.className = 'nav-carga-texto';
    texto.textContent = 'Cargando…';
    // Silueta de la ciudad que se dibuja trazo a trazo (cada trazo con pathLength=1 para animar el dibujo)
    var ciudad = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    ciudad.setAttribute('class', 'nav-carga-ciudad');
    ciudad.setAttribute('viewBox', '0 0 260 80');
    ciudad.setAttribute('fill', 'none');
    var trazos = [
      ['M4 78 H256', ''],
      ['M16 78 V50 H44 V78 M22 58 h6 v6 h-6z M32 58 h6 v6 h-6z', ''],
      ['M54 78 V20 H84 V78 M60 20 V12 H78 V20 M61 30 h6 v6 h-6z M72 30 h6 v6 h-6z M61 44 h6 v6 h-6z M72 44 h6 v6 h-6z M64 78 v-10 h10 v10', ''],
      ['M66 12 V4 M62 4 h8', 'n'],
      ['M104 66 a10 10 0 1 1 .1 0 M104 66 V78', ''],
      ['M122 78 V52 L142 38 L162 52 V78 M132 58 h6 v6 h-6z M146 58 h6 v6 h-6z M137 78 v-9 h10 v9', ''],
      ['M176 78 V42 H212 V78 M184 50 h7 v6 h-7z M197 50 h7 v6 h-7z M184 63 h7 v6 h-7z', ''],
      ['M197 63 h7 v6 h-7z', 'n'],
      ['M232 68 a8 8 0 1 1 .1 0 M232 68 V78', '']
    ];
    trazos.forEach(function (t, i) {
      var p = document.createElementNS('http://www.w3.org/2000/svg', 'path');
      p.setAttribute('d', t[0]);
      p.setAttribute('pathLength', '1');
      p.setAttribute('class', 'tz' + (t[1] ? ' ' + t[1] : ''));
      p.style.animationDelay = (i * 0.12) + 's';
      ciudad.appendChild(p);
    });
    pantalla.appendChild(ciudad);
    pantalla.appendChild(texto);
    document.body.appendChild(barra);
    document.body.appendChild(pantalla);
  }

  function iniciar() {
    crear();
    window.clearTimeout(tPantalla); window.clearTimeout(tLimite);
    barra.classList.remove('lista');
    void barra.offsetWidth;                       // reinicia la transición
    barra.classList.add('activa');
    tPantalla = window.setTimeout(function () { pantalla.classList.add('visible'); }, RETARDO_PANTALLA);
    tLimite = window.setTimeout(detener, LIMITE);
  }

  function detener() {
    window.clearTimeout(tPantalla); window.clearTimeout(tLimite);
    if (!barra) { return; }
    barra.classList.remove('activa');
    pantalla.classList.remove('visible');
  }

  function esNavegacionInterna(a, ev) {
    if (ev.defaultPrevented || ev.button !== 0 || ev.metaKey || ev.ctrlKey || ev.shiftKey || ev.altKey) { return false; }
    if (a.target && a.target !== '_self') { return false; }
    if (a.hasAttribute('download')) { return false; }
    var url;
    try { url = new URL(a.href, window.location.href); } catch (e) { return false; }
    if (url.origin !== window.location.origin) { return false; }
    if (url.pathname === window.location.pathname && url.search === window.location.search && url.hash) { return false; }
    return /^https?:$/.test(url.protocol);
  }

  document.addEventListener('click', function (ev) {
    var a = ev.target.closest ? ev.target.closest('a[href]') : null;
    if (a && esNavegacionInterna(a, ev)) { iniciar(); }
  });
  document.addEventListener('submit', function (ev) {
    // Se espera al final del ciclo del evento por si otro script cancela el envío.
    window.setTimeout(function () { if (!ev.defaultPrevented) { iniciar(); } }, 0);
  });
  // Al volver con "Atrás" desde la memoria del navegador la página no se recarga: se apaga la transición.
  window.addEventListener('pageshow', detener);
})();
