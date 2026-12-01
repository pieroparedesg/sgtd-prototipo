/* Bandeja de expedientes: búsqueda y filtros del lado del cliente sobre la tabla ya renderizada. */
(function () {
  'use strict';
  var filas = Array.prototype.slice.call(document.querySelectorAll('tr[data-fila]'));
  var q = document.getElementById('filtro-q');
  var selArea = document.getElementById('filtro-area');
  var selEstado = document.getElementById('filtro-estado');
  var limpiar = document.getElementById('filtro-limpiar');
  var conteo = document.getElementById('conteo');
  var vacio = document.getElementById('sin-resultados');
  var kpis = Array.prototype.slice.call(document.querySelectorAll('.kpi'));
  if (!q || !selArea) { return; }

  // Opciones del filtro de área: las áreas que realmente aparecen en la tabla.
  var areas = [];
  filas.forEach(function (f) { var a = f.getAttribute('data-area'); if (areas.indexOf(a) < 0) { areas.push(a); } });
  areas.sort(function (a, b) { return a.localeCompare(b, 'es'); });
  areas.forEach(function (a) {
    var o = document.createElement('option');
    o.textContent = a;
    selArea.appendChild(o);
  });

  function aplicar() {
    var texto = q.value.trim().toLowerCase();
    var visibles = 0;
    filas.forEach(function (f) {
      var coincide =
        (!selEstado.value || f.getAttribute('data-estado') === selEstado.value) &&
        (!selArea.value || f.getAttribute('data-area') === selArea.value) &&
        (!texto || f.textContent.toLowerCase().indexOf(texto) >= 0);
      f.hidden = !coincide;
      if (coincide) { visibles++; }
    });
    conteo.textContent = 'Mostrando ' + visibles + ' de ' + filas.length;
    vacio.hidden = visibles !== 0 || filas.length === 0;
    limpiar.hidden = !(q.value || selEstado.value || selArea.value);
    kpis.forEach(function (k) {
      k.setAttribute('aria-pressed', k.getAttribute('data-estado') === selEstado.value ? 'true' : 'false');
    });
  }

  q.addEventListener('input', aplicar);
  selArea.addEventListener('change', aplicar);
  selEstado.addEventListener('change', aplicar);
  limpiar.addEventListener('click', function () {
    q.value = ''; selArea.value = ''; selEstado.value = '';
    aplicar();
    q.focus();
  });
  kpis.forEach(function (k) {
    k.addEventListener('click', function () {
      var e = k.getAttribute('data-estado');
      selEstado.value = selEstado.value === e ? '' : e;
      aplicar();
    });
  });

  // Plazos críticos: 0 a 3 días restantes y expediente no resuelto.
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
  aplicar();
})();
