/* Bandeja de expedientes: búsqueda, filtros, orden por columna, resaltado del texto buscado, fila que abre el detalle,
   atajo "/" y filtros recordados durante la sesión del navegador (sessionStorage). Todo del lado del cliente sobre la
   tabla ya renderizada: no cambia datos ni peticiones. */
(function () {
  'use strict';
  var tabla = document.getElementById('tabla-expedientes');
  var cuerpo = tabla ? tabla.tBodies[0] : null;
  var filas = Array.prototype.slice.call(document.querySelectorAll('tr[data-fila]'));
  var q = document.getElementById('filtro-q');
  var selArea = document.getElementById('filtro-area');
  var selEstado = document.getElementById('filtro-estado');
  var selPlazo = document.getElementById('filtro-plazo');
  var semaforos = Array.prototype.slice.call(document.querySelectorAll('.sem-it'));
  var chipsTipo = Array.prototype.slice.call(document.querySelectorAll('.chip-tipo'));
  var tipoSel = '';
  var limpiar = document.getElementById('filtro-limpiar');
  var vacioLimpiar = document.getElementById('vacio-limpiar');
  var conteo = document.getElementById('conteo');
  var vacio = document.getElementById('sin-resultados');
  var kpis = Array.prototype.slice.call(document.querySelectorAll('.kpi'));
  if (!q || !selArea) { return; }

  var CLAVE = 'sgtd.bandeja';
  var ORDEN_ESTADO = { 'Registrado': 0, 'En trámite': 1, 'Observado': 2, 'Resuelto': 3 };
  var orden = { col: null, dir: 1 };

  // Opciones del filtro de área: las áreas que realmente aparecen en la tabla.
  var areas = [];
  filas.forEach(function (f) { var a = f.getAttribute('data-area'); if (areas.indexOf(a) < 0) { areas.push(a); } });
  areas.sort(function (a, b) { return a.localeCompare(b, 'es'); });
  areas.forEach(function (a) {
    var o = document.createElement('option');
    o.textContent = a;
    selArea.appendChild(o);
  });

  // ---------- Resaltado del texto buscado ----------
  var resaltables = Array.prototype.slice.call(document.querySelectorAll('tr[data-fila] [data-resaltar]'));
  resaltables.forEach(function (el) { el.setAttribute('data-original', el.textContent); });
  function sinTildes(s) { return s.normalize ? s.normalize('NFD').replace(/[̀-ͯ]/g, '') : s; }
  function resaltar(texto) {
    resaltables.forEach(function (el) {
      var original = el.getAttribute('data-original');
      if (!texto) { el.textContent = original; return; }
      var base = sinTildes(original.toLowerCase());
      var buscado = sinTildes(texto);
      var i = base.indexOf(buscado);
      if (i < 0) { el.textContent = original; return; }
      var frag = document.createDocumentFragment();
      var desde = 0;
      while (i >= 0) {
        frag.appendChild(document.createTextNode(original.slice(desde, i)));
        var m = document.createElement('mark');
        m.className = 'resaltado';
        m.textContent = original.slice(i, i + buscado.length);
        frag.appendChild(m);
        desde = i + buscado.length;
        i = base.indexOf(buscado, desde);
      }
      frag.appendChild(document.createTextNode(original.slice(desde)));
      el.textContent = '';
      el.appendChild(frag);
    });
  }

  function guardar() {
    try {
      sessionStorage.setItem(CLAVE, JSON.stringify({ q: q.value, area: selArea.value, estado: selEstado.value, plazo: selPlazo ? selPlazo.value : '', tipo: tipoSel, col: orden.col, dir: orden.dir }));
    } catch (e) { /* almacenamiento no disponible: se ignora */ }
  }

  function aplicar() {
    var texto = q.value.trim().toLowerCase();
    var textoBase = sinTildes(texto);
    var visibles = 0;
    filas.forEach(function (f) {
      var coincide =
        (!selEstado.value || f.getAttribute('data-estado') === selEstado.value) &&
        (!selArea.value || f.getAttribute('data-area') === selArea.value) &&
        (!selPlazo || !selPlazo.value || f.getAttribute('data-semaforo') === selPlazo.value) &&
        (!tipoSel || f.getAttribute('data-tramite') === tipoSel) &&
        (!texto || sinTildes(f.textContent.toLowerCase()).indexOf(textoBase) >= 0);
      f.hidden = !coincide;
      if (coincide) { visibles++; }
    });
    resaltar(texto);
    conteo.textContent = 'Mostrando ' + visibles + ' de ' + filas.length;
    vacio.hidden = visibles !== 0 || filas.length === 0;
    var plazo = selPlazo ? selPlazo.value : '';
    limpiar.hidden = !(q.value || selEstado.value || selArea.value || plazo || tipoSel);
    chipsTipo.forEach(function (c) { c.setAttribute('aria-pressed', c.getAttribute('data-tipo') === tipoSel ? 'true' : 'false'); });
    kpis.forEach(function (k) {
      k.setAttribute('aria-pressed', k.getAttribute('data-estado') === selEstado.value ? 'true' : 'false');
    });
    semaforos.forEach(function (b) {
      b.setAttribute('aria-pressed', b.getAttribute('data-semaforo') === plazo ? 'true' : 'false');
    });
    guardar();
    // Las vistas "Por áreas" y "Flujo entre áreas" (tablero.js) se redibujan con las mismas filas visibles.
    document.dispatchEvent(new CustomEvent('bandeja:filtrada'));
  }

  function quitarFiltros() {
    q.value = ''; selArea.value = ''; selEstado.value = '';
    if (selPlazo) { selPlazo.value = ''; }
    tipoSel = '';
    aplicar();
    q.focus();
  }

  q.addEventListener('input', aplicar);
  selArea.addEventListener('change', aplicar);
  selEstado.addEventListener('change', aplicar);
  if (selPlazo) { selPlazo.addEventListener('change', aplicar); }
  chipsTipo.forEach(function (c) {
    c.addEventListener('click', function () {
      var t = c.getAttribute('data-tipo');
      tipoSel = tipoSel === t ? '' : t;
      aplicar();
    });
  });
  semaforos.forEach(function (b) {
    b.addEventListener('click', function () {
      var v = b.getAttribute('data-semaforo');
      selPlazo.value = selPlazo.value === v ? '' : v;
      aplicar();
    });
  });
  limpiar.addEventListener('click', quitarFiltros);
  if (vacioLimpiar) { vacioLimpiar.addEventListener('click', quitarFiltros); }
  q.addEventListener('keydown', function (ev) { if (ev.key === 'Escape' && q.value) { ev.preventDefault(); q.value = ''; aplicar(); } });
  kpis.forEach(function (k) {
    k.addEventListener('click', function () {
      var e = k.getAttribute('data-estado');
      selEstado.value = selEstado.value === e ? '' : e;
      aplicar();
    });
  });

  // ---------- Atajo "/" para enfocar el buscador ----------
  document.addEventListener('keydown', function (ev) {
    if (ev.key !== '/' || ev.ctrlKey || ev.metaKey || ev.altKey) { return; }
    var t = ev.target;
    if (t && (t.isContentEditable || /^(INPUT|TEXTAREA|SELECT)$/.test(t.tagName))) { return; }
    ev.preventDefault();
    q.focus();
    q.select();
  });

  // ---------- Orden por columna ----------
  var botonesOrden = Array.prototype.slice.call(document.querySelectorAll('#tabla-expedientes button.ordenar'));
  function valor(f, col) {
    switch (col) {
      case 'numero': return f.getAttribute('data-numero');
      case 'tramite': return f.getAttribute('data-tramite') || '';
      case 'estado': return ORDEN_ESTADO[f.getAttribute('data-estado')];
      case 'area': return f.getAttribute('data-area');
      case 'dias':   // los resueltos van al final: ya no corren plazo
        return f.getAttribute('data-estado') === 'Resuelto' ? 1e6 : parseInt(f.getAttribute('data-dias'), 10);
      default: return 0;
    }
  }
  function ordenar(col, dir) {
    orden.col = col; orden.dir = dir;
    var copia = filas.slice();
    copia.sort(function (a, b) {
      var va = valor(a, col), vb = valor(b, col);
      var r = (typeof va === 'number') ? va - vb : String(va).localeCompare(String(vb), 'es', { numeric: true });
      return r === 0 ? a.getAttribute('data-numero').localeCompare(b.getAttribute('data-numero')) : r * dir;
    });
    copia.forEach(function (f) { cuerpo.appendChild(f); });
    botonesOrden.forEach(function (b) {
      var th = b.parentNode;
      th.setAttribute('aria-sort', b.getAttribute('data-orden') === col ? (dir === 1 ? 'ascending' : 'descending') : 'none');
    });
    guardar();
  }
  botonesOrden.forEach(function (b) {
    b.addEventListener('click', function () {
      var col = b.getAttribute('data-orden');
      ordenar(col, orden.col === col ? -orden.dir : 1);
    });
  });

  // ---------- Clic en toda la fila abre el detalle (el enlace "Ver detalle" sigue siendo el acceso por teclado) ----------
  filas.forEach(function (f) {
    var enlace = f.querySelector('a.act');
    if (!enlace) { return; }
    f.addEventListener('click', function (ev) {
      if (ev.target.closest('a, button, input, select, label')) { return; }
      var sel = window.getSelection ? String(window.getSelection()) : '';
      if (sel) { return; }                              // la persona está seleccionando texto
      if (ev.ctrlKey || ev.metaKey) { window.open(enlace.href, '_blank'); return; }
      enlace.click();
    });
  });

  // ---------- Plazos críticos: 0 a 3 días restantes y expediente no resuelto ----------
  var criticos = filas.filter(function (f) {
    var d = parseInt(f.getAttribute('data-dias'), 10);
    return f.getAttribute('data-estado') !== 'Resuelto' && d >= 0 && d <= 3;
  });
  document.getElementById('por-vencer').textContent = criticos.length;
  if (criticos.length) {
    criticos.sort(function (a, b) { return a.getAttribute('data-dias') - b.getAttribute('data-dias'); });
    var f = criticos[0];
    var d = parseInt(f.getAttribute('data-dias'), 10);
    var span = document.getElementById('aviso-plazo-texto');
    var fuerte = document.createElement('strong');
    fuerte.className = 'num';
    fuerte.textContent = f.getAttribute('data-numero');
    var cuando = d === 0 ? 'vence hoy' : (d === 1 ? 'vence en 1 día' : 'vence en ' + d + ' días');
    var resto = ' ' + cuando + ' (' + f.getAttribute('data-limite') + '). Revise su atención.' +
      (criticos.length > 1 ? ' Hay ' + (criticos.length - 1) + ' más por vencer.' : '');
    span.appendChild(fuerte);
    span.appendChild(document.createTextNode(resto));
    document.getElementById('aviso-plazo-enlace').setAttribute('href', f.querySelector('a.act').getAttribute('href'));
    document.getElementById('aviso-plazo').hidden = false;
  }

  // ---------- Restaurar filtros y orden de esta sesión del navegador ----------
  try {
    var guardado = JSON.parse(sessionStorage.getItem(CLAVE) || 'null');
    if (guardado) {
      q.value = guardado.q || '';
      if (guardado.area && areas.indexOf(guardado.area) >= 0) { selArea.value = guardado.area; }
      if (guardado.estado) { selEstado.value = guardado.estado; }
      if (guardado.plazo && selPlazo) { selPlazo.value = guardado.plazo; }
      if (guardado.tipo) { tipoSel = guardado.tipo; }
      if (guardado.col) { ordenar(guardado.col, guardado.dir === -1 ? -1 : 1); }
    }
  } catch (e) { /* sin almacenamiento: se empieza sin filtros */ }
  // Búsqueda enviada desde Ctrl+K en otra pantalla: /?q=texto
  var desdeUrl = new URLSearchParams(location.search).get('q');
  if (desdeUrl) { q.value = desdeUrl; history.replaceState(null, '', location.pathname); }
  aplicar();
})();
