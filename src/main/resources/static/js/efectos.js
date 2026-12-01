/* Efectos de interfaz: orden de entrada escalonada, contadores animados, onda al hacer clic, cierre de avisos
   y cierre animado del modal. No cambia datos ni formularios. Se desactiva con prefers-reduced-motion. */
(function () {
  'use strict';
  var reducido = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // Índice para la entrada escalonada (lo usa movimiento.css con --i)
  function escalonar(selector) {
    document.querySelectorAll(selector).forEach(function (el, i) { el.style.setProperty('--i', i); });
  }

  // Números que suben desde 0 hasta su valor
  function contar(el) {
    var texto = (el.textContent || '').trim();
    if (!/^\d{1,4}$/.test(texto)) { return; }
    var fin = parseInt(texto, 10);
    if (fin === 0) { return; }
    var inicio = null, duracion = Math.min(900, 300 + fin * 60);
    function paso(t) {
      if (inicio === null) { inicio = t; }
      var p = Math.min(1, (t - inicio) / duracion);
      var suave = 1 - Math.pow(1 - p, 3);
      el.textContent = String(Math.round(fin * suave));
      if (p < 1) { window.requestAnimationFrame(paso); } else { el.textContent = String(fin); }
    }
    el.textContent = '0';
    window.requestAnimationFrame(paso);
  }

  // Onda en el punto del clic
  function onda(ev) {
    var b = ev.currentTarget;
    if (b.disabled) { return; }
    var r = b.getBoundingClientRect();
    var d = Math.max(r.width, r.height);
    var s = document.createElement('span');
    s.className = 'onda';
    s.style.width = s.style.height = d + 'px';
    s.style.left = (ev.clientX - r.left - d / 2) + 'px';
    s.style.top = (ev.clientY - r.top - d / 2) + 'px';
    b.appendChild(s);
    window.setTimeout(function () { if (s.parentNode) { s.parentNode.removeChild(s); } }, 600);
  }

  // Botón para cerrar los avisos de resultado (éxito/error), con salida animada
  function cerrable(aviso) {
    if (aviso.querySelector('.cerrar-aviso')) { return; }
    var x = document.createElement('button');
    x.type = 'button';
    x.className = 'cerrar-aviso';
    x.setAttribute('aria-label', 'Cerrar aviso');
    x.textContent = '×';
    x.addEventListener('click', function () {
      aviso.classList.add('cerrando');
      window.setTimeout(function () { aviso.hidden = true; aviso.classList.remove('cerrando'); }, reducido ? 0 : 300);
    });
    aviso.appendChild(x);
  }

  // Cierre animado del modal: se anima y luego se cierra de verdad
  function modalAnimado(dialogo) {
    var cerrarOriginal = dialogo.close.bind(dialogo);
    dialogo.close = function (valor) {
      if (reducido || !dialogo.open) { return cerrarOriginal(valor); }
      dialogo.classList.add('cerrando');
      window.setTimeout(function () { dialogo.classList.remove('cerrando'); cerrarOriginal(valor); }, 170);
    };
  }

  function iniciar() {
    escalonar('.kpis .kpi');
    escalonar('.franja .stat');
    escalonar('main .tarjeta');
    escalonar('ol.linea-tiempo li');
    document.querySelectorAll('table.tabla tbody').forEach(function (tb) {
      Array.prototype.forEach.call(tb.rows, function (tr, i) { tr.style.setProperty('--i', i); });
    });
    document.querySelectorAll('.aviso-ok, .aviso-error').forEach(cerrable);
    var dialogo = document.getElementById('dialogo-derivar');
    if (dialogo && typeof dialogo.close === 'function') { modalAnimado(dialogo); }
    if (reducido) { return; }
    document.querySelectorAll('.btn, .act').forEach(function (b) { b.addEventListener('pointerdown', onda); });
  }

  if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', iniciar); } else { iniciar(); }

  // Los contadores esperan a que los otros scripts terminen de calcular sus cifras
  window.addEventListener('load', function () {
    if (reducido) { return; }
    document.querySelectorAll('.franja .stat b.num, .kpi .n').forEach(contar);
  });
})();
