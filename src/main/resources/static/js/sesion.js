/* Contador de sesión. Refleja la sesión real del servidor: solo se reinicia cuando hay una petición al servidor
   (cargar una pantalla, enviar un formulario o "Extender sesión"). Filtros, búsqueda y modales no la reinician. */
(function () {
  'use strict';
  var cont = document.getElementById('sesion');
  if (!cont) { return; }
  var minutos = parseInt(cont.getAttribute('data-minutos'), 10);
  if (!minutos || minutos < 1) { return; }

  var TOTAL = minutos * 60;          // segundos de inactividad permitidos (sgtd.sesion.inactividad-minutos)
  var AVISO = 120;                   // segundos: a partir de aquí se avisa y se ofrece extender
  var tiempo = document.getElementById('sesion-tiempo');
  var extender = document.getElementById('sesion-extender');
  var aviso = document.getElementById('sesion-aviso');
  var loginUrl = cont.getAttribute('data-login') + '?expirada';
  var renovarUrl = cont.getAttribute('data-renovar');
  var vence = Date.now() + TOTAL * 1000;   // cargar la pantalla fue una petición: la sesión está completa
  var critico = false;
  var redirigiendo = false;

  function dos(n) { return (n < 10 ? '0' : '') + n; }

  function pintar() {
    var restan = Math.max(0, Math.ceil((vence - Date.now()) / 1000));
    tiempo.textContent = dos(Math.floor(restan / 60)) + ':' + dos(restan % 60);
    var ahoraCritico = restan <= AVISO;
    if (ahoraCritico && !critico) {
      critico = true;
      cont.classList.add('critico');
      extender.hidden = false;
      aviso.textContent = 'Su sesión se cerrará pronto por inactividad. Puede extenderla con el botón Extender sesión.';
    } else if (!ahoraCritico && critico) {
      critico = false;
      cont.classList.remove('critico');
      extender.hidden = true;
      aviso.textContent = '';
    }
    if (restan === 0 && !redirigiendo) {
      redirigiendo = true;
      window.location.replace(loginUrl);
    }
  }

  function reiniciar() { vence = Date.now() + TOTAL * 1000; pintar(); }

  // Enviar un formulario es una petición al servidor.
  document.addEventListener('submit', function (ev) {
    window.setTimeout(function () { if (!ev.defaultPrevented) { reiniciar(); } }, 0);
  });

  extender.addEventListener('click', function () {
    extender.disabled = true;
    // GET a una ruta autenticada existente (la bandeja de expedientes): renueva la sesión sin endpoints nuevos.
    fetch(renovarUrl, { credentials: 'same-origin', cache: 'no-store', headers: { 'X-Requested-With': 'fetch' } })
      .then(function (r) {
        if (!r.ok || (r.redirected && r.url.indexOf('/login') >= 0)) { throw new Error('sin sesión'); }
        reiniciar();
        aviso.textContent = 'Sesión extendida.';
      })
      .catch(function () { redirigiendo = true; window.location.replace(loginUrl); })
      .then(function () { extender.disabled = false; });
  });

  document.addEventListener('visibilitychange', pintar);
  window.addEventListener('pageshow', pintar);   // regreso desde la memoria del navegador: se recalcula con la hora real
  pintar();
  window.setInterval(pintar, 1000);
})();
