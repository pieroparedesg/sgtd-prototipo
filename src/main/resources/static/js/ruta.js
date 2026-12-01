/* Detalle del expediente: ruta del trámite (áreas por las que pasa según sus reglas vigentes) y, justo después de
   una derivación, la animación del documento que viaja del área de origen a la nueva. Solo lectura: no cambia datos. */
(function () {
  'use strict';
  // pintarRuta(lista, animar): también la usa el panel lateral de la bandeja (panel.js), sin animación
  function pintarRuta(lista, animar) {
  var pasos = Array.prototype.slice.call(lista.querySelectorAll('li[data-area]'));
  var actual = lista.getAttribute('data-actual');
  var estado = lista.getAttribute('data-estado');
  var opinion = lista.getAttribute('data-opinion') === 'true';
  var desde = lista.getAttribute('data-animar-desde');

  function el(tag, cls, texto) {
    var n = document.createElement(tag);
    if (cls) { n.className = cls; }
    if (texto != null) { n.textContent = texto; }
    return n;
  }

  // Posición actual: la última aparición del área actual en la ruta
  var iActual = -1;
  pasos.forEach(function (li, i) { if (li.getAttribute('data-area') === actual) { iActual = i; } });

  pasos.forEach(function (li, i) {
    var area = li.getAttribute('data-area');
    var condicionada = li.getAttribute('data-condicionada') === 'true';
    var clase, etiqueta;
    if (condicionada && !opinion && i > iActual) { clase = 'no-aplica'; etiqueta = 'No aplica: sin opinión legal'; }
    else if (i < iActual) { clase = 'hecho'; etiqueta = i === 0 ? 'Recibido' : 'Ya pasó'; }
    else if (i === iActual) {
      clase = 'actual' + (estado === 'Resuelto' ? ' final' : '');
      etiqueta = estado === 'Resuelto' ? 'Resuelto aquí' : (estado === 'Observado' ? 'Observado aquí' : 'Está aquí');
    }
    else { clase = 'pendiente'; etiqueta = condicionada ? 'Solo con opinión legal' : (i === iActual + 1 && estado !== 'Resuelto' ? 'Siguiente' : 'Pendiente'); }
    li.className = clase;
    if (i === iActual) { li.setAttribute('aria-current', 'step'); }
    li.textContent = '';
    var caja = el('span', 'ruta-ico');
    caja.appendChild(window.SGTD && window.SGTD.iconoArea ? window.SGTD.iconoArea(area) : el('span'));
    li.appendChild(caja);
    var txt = el('span', 'ruta-txt');
    txt.appendChild(el('b', null, area));
    txt.appendChild(el('small', null, etiqueta));
    li.appendChild(txt);
  });

  // ---------- Animación de la derivación ----------
  if (!animar || !desde || iActual < 0) { return; }
  if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) { return; }
  var iDesde = -1;
  pasos.forEach(function (li, i) { if (i < iActual && li.getAttribute('data-area') === desde) { iDesde = i; } });
  if (iDesde < 0) { return; }

  var origen = pasos[iDesde].querySelector('.ruta-ico');
  var destino = pasos[iActual].querySelector('.ruta-ico');
  var marco = lista.closest('.ruta-tarjeta');
  var doc = el('span', 'ruta-doc');
  doc.innerHTML = '<svg viewBox="0 0 24 28" aria-hidden="true"><path d="M3 2h12l6 6v18H3z" fill="#fff" stroke="#EE7621" stroke-width="2"/><path d="M15 2v6h6" fill="none" stroke="#EE7621" stroke-width="2"/><path d="M7 14h10M7 18h10M7 22h6" stroke="#EE7621" stroke-width="2"/></svg>';
  marco.appendChild(doc);
  pasos[iActual].classList.add('esperando');

  function centro(n) {
    var r = n.getBoundingClientRect(), m = marco.getBoundingClientRect();
    return { x: r.left - m.left + r.width / 2 - 14, y: r.top - m.top + r.height / 2 - 16 };
  }
  function terminar() {
    if (doc.parentNode) { doc.remove(); }
    if (pasos[iActual].classList.contains('esperando')) {
      pasos[iActual].classList.remove('esperando');
      pasos[iActual].classList.add('llega');
    }
  }
  window.setTimeout(terminar, 2500);   // seguro: si la animación no corre, la ruta queda en su estado final
  window.setTimeout(function () {
    var a = centro(origen), b = centro(destino);
    var alto = Math.min(70, Math.abs(b.x - a.x) / 3 + 30);
    // Trayectoria en arco: la animación es CSS (@keyframes ruta-vuelo) y lee estas variables
    doc.style.setProperty('--ax', a.x + 'px'); doc.style.setProperty('--ay', a.y + 'px');
    doc.style.setProperty('--mx', ((a.x + b.x) / 2) + 'px'); doc.style.setProperty('--my', (Math.min(a.y, b.y) - alto) + 'px');
    doc.style.setProperty('--bx', b.x + 'px'); doc.style.setProperty('--by', b.y + 'px');
    doc.addEventListener('animationend', terminar);
    doc.classList.add('volando');
  }, 450);
  }

  window.SGTD = window.SGTD || {};
  window.SGTD.pintarRuta = pintarRuta;
  var lista = document.getElementById('ruta-exp');
  if (lista) { pintarRuta(lista, true); }
})();
