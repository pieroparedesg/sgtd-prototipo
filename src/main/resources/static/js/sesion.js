/* Contador de sesión. Refleja la sesión real del servidor: solo se reinicia cuando hay una petición al servidor
   (cargar una pantalla, enviar un formulario o "Extender sesión"). Filtros, búsqueda y modales no la reinician.
   A 2 minutos del cierre se ofrece "Extender sesión" en la cabecera; a 1 minuto se abre un aviso modal con cuenta
   regresiva y las opciones "Seguir conectado" (GET ligero a una página existente) o "Cerrar sesión". */
(function () {
  'use strict';
  var cont = document.getElementById('sesion');
  if (!cont) { return; }
  var minutos = parseInt(cont.getAttribute('data-minutos'), 10);
  if (!minutos || minutos < 1) { return; }

  var TOTAL = minutos * 60;          // segundos de inactividad permitidos (sgtd.sesion.inactividad-minutos)
  var AVISO = 120;                   // segundos: a partir de aquí se avisa y se ofrece extender
  var MODAL = 60;                    // segundos: a partir de aquí se abre el aviso modal
  var tiempo = document.getElementById('sesion-tiempo');
  var extender = document.getElementById('sesion-extender');
  var aviso = document.getElementById('sesion-aviso');
  var loginUrl = cont.getAttribute('data-login') + '?expirada';
  var renovarUrl = cont.getAttribute('data-renovar');
  var vence = Date.now() + TOTAL * 1000;   // cargar la pantalla fue una petición: la sesión está completa
  var critico = false;
  var redirigiendo = false;
  var modalMostrado = false;
  var dialogo = null, dialogoTiempo = null, seguir = null;

  function dos(n) { return (n < 10 ? '0' : '') + n; }

  function crearDialogo() {
    if (dialogo || typeof HTMLDialogElement === 'undefined') { return; }
    dialogo = document.createElement('dialog');
    dialogo.className = 'modal modal-sesion';
    dialogo.id = 'dialogo-sesion';
    dialogo.setAttribute('aria-labelledby', 'dialogo-sesion-t');
    dialogo.setAttribute('aria-describedby', 'dialogo-sesion-d');
    dialogo.innerHTML =
      '<div class="sesion-reloj" aria-hidden="true"><span></span></div>' +
      '<h2 id="dialogo-sesion-t">Su sesión está por cerrarse</h2>' +
      '<p id="dialogo-sesion-d">Por seguridad, la sesión se cierra tras un periodo sin actividad. Se cerrará en ' +
      '<b class="num" id="dialogo-sesion-tiempo">01:00</b>. ¿Desea seguir conectado?</p>' +
      '<div class="acciones">' +
      '<button type="button" class="btn btn-sec" id="dialogo-sesion-salir">Cerrar sesión</button>' +
      '<button type="button" class="btn btn-primario" id="dialogo-sesion-seguir">Seguir conectado</button>' +
      '</div>';
    document.body.appendChild(dialogo);
    dialogoTiempo = dialogo.querySelector('#dialogo-sesion-tiempo');
    seguir = dialogo.querySelector('#dialogo-sesion-seguir');
    seguir.addEventListener('click', renovar);
    dialogo.querySelector('#dialogo-sesion-salir').addEventListener('click', function () {
      var salir = document.querySelector('form.salir');
      if (salir) { salir.submit(); } else { window.location.replace(loginUrl); }
    });
  }

  function pintar() {
    var restan = Math.max(0, Math.ceil((vence - Date.now()) / 1000));
    var txt = dos(Math.floor(restan / 60)) + ':' + dos(restan % 60);
    tiempo.textContent = txt;
    cont.style.setProperty('--resto', (restan / TOTAL).toFixed(4));   // barra de tiempo restante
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
    if (restan <= MODAL && restan > 0 && !modalMostrado) {
      modalMostrado = true;
      crearDialogo();
      if (dialogo && typeof dialogo.showModal === 'function' && !dialogo.open) {
        dialogo.showModal();
        seguir.focus();
      }
    }
    if (dialogoTiempo) { dialogoTiempo.textContent = txt; }
    if (restan === 0 && !redirigiendo) {
      redirigiendo = true;
      window.location.replace(loginUrl);
    }
  }

  function reiniciar() {
    vence = Date.now() + TOTAL * 1000;
    modalMostrado = false;
    if (dialogo && dialogo.open) { dialogo.close(); }
    pintar();
  }

  function renovar() {
    extender.disabled = true;
    if (seguir) { seguir.disabled = true; }
    // GET a una ruta autenticada existente (la bandeja de expedientes): renueva la sesión sin endpoints nuevos.
    fetch(renovarUrl, { credentials: 'same-origin', cache: 'no-store', headers: { 'X-Requested-With': 'fetch' } })
      .then(function (r) {
        if (!r.ok || (r.redirected && r.url.indexOf('/login') >= 0)) { throw new Error('sin sesión'); }
        reiniciar();
        aviso.textContent = 'Sesión extendida.';
        if (window.SGTD && window.SGTD.toast) { window.SGTD.toast('Sesión extendida por ' + minutos + ' minutos más.', 'ok'); }
      })
      .catch(function () { redirigiendo = true; window.location.replace(loginUrl); })
      .then(function () { extender.disabled = false; if (seguir) { seguir.disabled = false; } });
  }

  // Enviar un formulario es una petición al servidor.
  document.addEventListener('submit', function (ev) {
    window.setTimeout(function () { if (!ev.defaultPrevented) { reiniciar(); } }, 0);
  });

  extender.addEventListener('click', renovar);

  document.addEventListener('visibilitychange', pintar);
  window.addEventListener('pageshow', pintar);   // regreso desde la memoria del navegador: se recalcula con la hora real
  pintar();
  window.setInterval(pintar, 1000);
})();
