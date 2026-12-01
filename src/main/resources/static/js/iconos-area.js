/* Íconos de trazo fino por área (mismo estilo que la silueta de ciudad). Un solo lugar para el tablero, el mapa de
   flujo, la ruta del detalle y la tabla de usuarios. Uso: SGTD.iconoArea('Mesa de Partes') devuelve un <svg>;
   en el HTML basta con <span data-icono-area="Mesa de Partes"></span> y se rellena al cargar. */
(function () {
  'use strict';
  var ICONOS = {
    'Mesa de Partes': '<path d="M5 41H43M9 41V17H39V41"/><path d="M7 17l3-7h28l3 7"/><path d="M15 41V29h18v12M15 29h18"/><path class="n" d="M21 22h6v5h-6z"/>',
    'Licencias y Fiscalización': '<path d="M5 41H43M9 41V20H39V41"/><path d="M7 20l2-8h30l2 8M7 20a4 4 0 0 0 8 0a4 4 0 0 0 9 0a4 4 0 0 0 8 0a4 4 0 0 0 9 0"/><path d="M14 41V28h8v13M27 28h8v7h-8z"/><path class="n" d="M27 31h8"/>',
    'Asesoría Legal': '<path d="M5 41H43M24 8V36M16 41l8-5 8 5"/><path d="M10 14H38"/><path d="M10 14l-5 12h10zM38 14l-5 12h10z"/><path class="n" d="M5 26a5 3 0 0 0 10 0M33 26a5 3 0 0 0 10 0"/><circle class="n" cx="24" cy="8" r="2"/>',
    'Servicios Públicos': '<path d="M5 41H43M14 41V11M14 11h9"/><path class="n" d="M20 11l3 5h-6z"/><circle cx="33" cy="27" r="8"/><path d="M33 35v6M33 38l-3-3"/>',
    'Secretaría General': '<path d="M5 41H43M8 41V36H40V41M10 36V22M17 36V22M24 36V22M31 36V22M38 36V22M7 22H41L24 12z"/><path d="M24 12V4"/><path class="n" d="M24 4h7v4h-7"/>',
    'Administración del sistema': '<path d="M5 41H43"/><path d="M24 6l14 5v10c0 9-6 15-14 18-8-3-14-9-14-18V11z"/><circle class="n" cx="21" cy="22" r="4"/><path class="n" d="M24 24l7 7M28 28l2-2"/>',
    '': '<path d="M5 41H43M10 41V14H38V41M16 22h6v6h-6zM26 22h6v6h-6zM20 41V32h8v9"/>'
  };
  function iconoArea(area, clase) {
    var s = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    s.setAttribute('viewBox', '0 0 48 48');
    s.setAttribute('class', 'ico-area' + (clase ? ' ' + clase : ''));
    s.setAttribute('aria-hidden', 'true');
    s.innerHTML = ICONOS[area] || ICONOS[''];
    return s;
  }
  window.SGTD = window.SGTD || {};
  window.SGTD.iconoArea = iconoArea;

  function rellenar() {
    Array.prototype.forEach.call(document.querySelectorAll('[data-icono-area]'), function (el) {
      if (el.firstChild) { return; }
      el.appendChild(iconoArea(el.getAttribute('data-icono-area'), el.getAttribute('data-icono-clase')));
    });
  }
  if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', rellenar); } else { rellenar(); }
})();
