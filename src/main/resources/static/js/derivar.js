/* Modal de confirmación para derivar un expediente. <dialog> atrapa el foco y se cierra con Esc.
   Al confirmar, el botón pasa a "Derivando…" y se bloquea para evitar un doble envío. */
(function () {
  'use strict';
  var abrir = document.getElementById('abrir-derivar');
  var dialogo = document.getElementById('dialogo-derivar');
  var cancelar = document.getElementById('cancelar-derivar');
  var form = document.getElementById('form-derivar');
  var confirmar = document.getElementById('confirmar-derivar');
  if (!abrir || !dialogo || typeof dialogo.showModal !== 'function') { return; }
  var enviando = false;

  abrir.addEventListener('click', function () {
    dialogo.showModal();
    if (cancelar) { cancelar.focus(); }       // foco en la opción segura
  });
  // Desde el panel lateral de la bandeja: /expedientes/N#derivar abre directamente la confirmación
  if (location.hash === '#derivar' && !abrir.disabled) {
    history.replaceState(null, '', location.pathname);
    window.setTimeout(function () { abrir.click(); }, 300);
  }
  cancelar.addEventListener('click', function () { if (!enviando) { dialogo.close(); } });
  // Clic en el fondo oscurecido (fuera de la caja) también cancela.
  dialogo.addEventListener('click', function (ev) {
    if (ev.target === dialogo && !enviando) { dialogo.close(); }
  });
  // Mientras se envía, Esc no cierra el modal.
  dialogo.addEventListener('cancel', function (ev) { if (enviando) { ev.preventDefault(); } });

  if (form && confirmar) {
    form.addEventListener('submit', function (ev) {
      if (enviando) { ev.preventDefault(); return; }
      enviando = true;
      // Se bloquea después de que el navegador tome el envío (un botón deshabilitado antes no se enviaría).
      window.setTimeout(function () {
        confirmar.disabled = true;
        cancelar.disabled = true;
        confirmar.classList.add('cargando');
        confirmar.setAttribute('aria-busy', 'true');
        var t = confirmar.querySelector('.btn-txt');
        if (t) { t.textContent = 'Derivando…'; }
      }, 0);
    });
  }
})();
