/* Modal de confirmación para derivar un expediente. <dialog> atrapa el foco y se cierra con Esc. */
(function () {
  'use strict';
  var abrir = document.getElementById('abrir-derivar');
  var dialogo = document.getElementById('dialogo-derivar');
  var cancelar = document.getElementById('cancelar-derivar');
  if (!abrir || !dialogo || typeof dialogo.showModal !== 'function') { return; }

  abrir.addEventListener('click', function () { dialogo.showModal(); });
  cancelar.addEventListener('click', function () { dialogo.close(); });
  // Clic en el fondo oscurecido (fuera de la caja) también cancela.
  dialogo.addEventListener('click', function (ev) {
    if (ev.target === dialogo) { dialogo.close(); }
  });
})();
