/* Campana de avisos de la cabecera (solo lectura; los datos vienen del servidor en el HTML).
   - Abre y cierra el desplegable (clic, Escape, clic fuera); el foco vuelve al botón.
   - Contador: avisos con fecha posterior a la última vez que esta cuenta abrió la campana en este navegador
     (localStorage por correo). Sin almacenamiento disponible cuenta todos los avisos listados.
   - Marca "Nuevo" en esos avisos mientras el desplegable está abierto. */
(function () {
  'use strict';
  var raiz = document.getElementById('campana');
  if (!raiz) { return; }
  var btn = document.getElementById('campana-btn');
  var panel = document.getElementById('campana-panel');
  var cnt = document.getElementById('campana-cnt');
  var lector = document.getElementById('campana-lector');
  var cerrarBtn = document.getElementById('campana-cerrar');
  var items = Array.prototype.slice.call(panel.querySelectorAll('.campana-it'));
  var CLAVE = 'sgtd.campana.visto.' + (raiz.getAttribute('data-usuario') || '');
  // El panel se cuelga del body: la cabecera recorta lo que sobresale y las pestañas quedan por encima de ella
  document.body.appendChild(panel);

  function fecha(li) { var t = Date.parse(li.getAttribute('data-fecha') || ''); return isNaN(t) ? 0 : t; }
  function leerVisto() { try { return parseInt(localStorage.getItem(CLAVE) || '0', 10) || 0; } catch (e) { return 0; } }
  function guardarVisto(t) { try { localStorage.setItem(CLAVE, String(t)); } catch (e) { /* sin almacenamiento */ } }

  var visto = leerVisto();
  var nuevos = items.filter(function (li) { return fecha(li) > visto; });

  function pintarContador() {
    var n = nuevos.length;
    cnt.textContent = n > 9 ? '9+' : String(n);
    cnt.hidden = n === 0;
    raiz.classList.toggle('con-nuevos', n > 0);
    lector.textContent = 'Avisos y alertas' + (n ? ': ' + n + (n === 1 ? ' nuevo' : ' nuevos') : '');
  }
  pintarContador();

  // Posición: el panel es fijo (la cabecera recorta lo que sobresale) y se alinea con el borde derecho del botón
  function ubicar() {
    var r = btn.getBoundingClientRect();
    var ancho = document.documentElement.clientWidth;
    var arriba = Math.max(8, Math.round(r.bottom + 8));
    panel.style.top = arriba + 'px';
    panel.style.maxHeight = Math.max(240, window.innerHeight - arriba - 12) + 'px';
    if (ancho <= 600) { panel.style.left = '8px'; panel.style.right = '8px'; }
    else { panel.style.left = 'auto'; panel.style.right = Math.max(8, Math.round(ancho - r.right)) + 'px'; }
  }

  function abrir() {
    nuevos.forEach(function (li) { li.classList.add('es-nuevo'); var m = li.querySelector('.campana-nuevo'); if (m) { m.hidden = false; } });
    ubicar();
    panel.hidden = false;
    btn.setAttribute('aria-expanded', 'true');
    raiz.classList.add('abierta');
    raiz.classList.remove('con-nuevos');
    cnt.hidden = true;   // al abrir ya se están viendo; las marcas "Nuevo" quedan hasta cerrar
    cerrarBtn.focus();
    var ultimo = items.reduce(function (m, li) { return Math.max(m, fecha(li)); }, visto);
    guardarVisto(ultimo);
  }
  function cerrar(devolverFoco) {
    if (panel.hidden) { return; }
    panel.hidden = true;
    btn.setAttribute('aria-expanded', 'false');
    raiz.classList.remove('abierta');
    // Lo visto deja de contar como nuevo
    nuevos.forEach(function (li) { li.classList.remove('es-nuevo'); var m = li.querySelector('.campana-nuevo'); if (m) { m.hidden = true; } });
    nuevos = [];
    pintarContador();
    if (devolverFoco) { btn.focus(); }
  }

  btn.addEventListener('click', function () { if (panel.hidden) { abrir(); } else { cerrar(true); } });
  cerrarBtn.addEventListener('click', function () { cerrar(true); });
  document.addEventListener('keydown', function (ev) { if (ev.key === 'Escape' && !panel.hidden) { cerrar(true); } });
  document.addEventListener('click', function (ev) { if (!panel.hidden && !raiz.contains(ev.target) && !panel.contains(ev.target)) { cerrar(false); } });
  window.addEventListener('resize', function () { if (!panel.hidden) { ubicar(); } });
  window.addEventListener('scroll', function () { if (!panel.hidden) { ubicar(); } }, { passive: true });
})();
