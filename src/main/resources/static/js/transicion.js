/* Transición de carga entre pantallas: barra naranja superior y, si tarda más de 150 ms, una pantallita de carga.
   No cambia el envío de los formularios ni deshabilita nada. Se desactiva con prefers-reduced-motion. */
(function () {
  'use strict';
  if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) { return; }

  var RETARDO_PANTALLA = 150;   // ms antes de mostrar la pantallita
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
    var pista = document.createElement('div');
    pista.className = 'nav-carga-pista';
    pista.appendChild(document.createElement('span'));
    pantalla.appendChild(texto);
    pantalla.appendChild(pista);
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
