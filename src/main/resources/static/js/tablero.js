/* Bandeja de expedientes: línea de vencimientos, semáforo de plazos y las vistas "Por áreas" y "Flujo entre áreas".
   Todo se dibuja en el navegador a partir de las filas que ya trae la tabla (data-*) y de las reglas de derivación
   vigentes (#datos-rutas). No cambia datos ni hace peticiones: es otra forma de leer la misma bandeja. */
(function () {
  'use strict';
  var bandeja = document.getElementById('bandeja');
  var filas = Array.prototype.slice.call(document.querySelectorAll('tr[data-fila]'));
  if (!bandeja || !filas.length) { return; }

  var DIAS_SEM = ['dom', 'lun', 'mar', 'mié', 'jue', 'vie', 'sáb'];
  // Feriados nacionales que caen en el periodo de la demo (día/mes). Solo se usan para sombrear la línea.
  var FERIADOS = { '8/12': 'Inmaculada Concepción', '9/12': 'Batalla de Ayacucho', '25/12': 'Navidad', '1/1': 'Año Nuevo' };
  var CORTO = {
    'Licencia de funcionamiento': 'Licencia',
    'Reclamo por servicios públicos': 'Reclamo',
    'Solicitud de acceso a la información pública': 'Acceso a la información'
  };
  var CLASE_TIPO = {
    'Licencia de funcionamiento': 'lic',
    'Reclamo por servicios públicos': 'rec',
    'Solicitud de acceso a la información pública': 'acc'
  };

  // Íconos de área: archivo común iconos-area.js
  function iconoArea(area) { return window.SGTD && window.SGTD.iconoArea ? window.SGTD.iconoArea(area) : document.createElement('span'); }

  function fechaIso(s) { var p = s.split('-'); return new Date(+p[0], +p[1] - 1, +p[2]); }
  var hoy = fechaIso(bandeja.getAttribute('data-hoy'));
  function masDias(n) { var d = new Date(hoy); d.setDate(d.getDate() + n); return d; }
  function dm(d) { return String(d.getDate()).padStart(2, '0') + '/' + String(d.getMonth() + 1).padStart(2, '0'); }
  function el(tag, cls, texto) {
    var n = document.createElement(tag);
    if (cls) { n.className = cls; }
    if (texto != null) { n.textContent = texto; }
    return n;
  }
  function svg(tag, attrs) {
    var n = document.createElementNS('http://www.w3.org/2000/svg', tag);
    Object.keys(attrs || {}).forEach(function (k) { n.setAttribute(k, attrs[k]); });
    return n;
  }

  // ---------- Datos de cada expediente (desde la fila) ----------
  var exps = filas.map(function (f) {
    var a = function (k) { return f.getAttribute('data-' + k); };
    return {
      fila: f,
      numero: a('numero'),
      corto: a('numero').slice(-4),
      tramite: a('tramite'),
      asunto: a('asunto'),
      estado: a('estado'),
      area: a('area'),
      dias: parseInt(a('dias'), 10),
      plazo: parseInt(a('plazo'), 10),
      vence: fechaIso(a('vence')),
      registro: fechaIso(a('registro')),
      opinion: a('opinion') === 'true',
      semaforo: a('semaforo'),
      observacion: a('observacion'),
      href: f.querySelector('a.act').getAttribute('href')
    };
  });
  function abierto(e) { return e.estado !== 'Resuelto'; }

  // Vista rápida al pasar el mouse o enfocar: número, estado, asunto, área, responsable y plazo
  var pop = el('div', 'pop-exp');
  pop.hidden = true;
  pop.setAttribute('role', 'tooltip');
  pop.id = 'pop-exp';
  document.body.appendChild(pop);
  function mostrarPop(ancla, e) {
    pop.textContent = '';
    var cab = el('div', 'pop-cab');
    cab.appendChild(el('b', 'num', e.numero));
    var b = el('span', 'badge', e.estado); b.setAttribute('data-estado', e.estado);
    cab.appendChild(b);
    pop.appendChild(cab);
    pop.appendChild(el('p', 'pop-asunto', e.asunto));
    pop.appendChild(el('p', 'pop-linea', (CORTO[e.tramite] || e.tramite) + ' · ' + e.area));
    if (RESP[e.area]) { pop.appendChild(el('p', 'pop-linea', 'Responsable: ' + RESP[e.area])); }
    var plazoTxt = !abierto(e) ? 'Atención concluida' : (e.dias < 0 ? 'Vencido el ' + dm(e.vence) : 'Vence el ' + dm(e.vence) + ' · ' + (e.dias === 0 ? 'hoy' : (e.dias === 1 ? 'queda 1 día' : 'quedan ' + e.dias + ' días')));
    pop.appendChild(el('p', 'pop-plazo' + (abierto(e) && e.dias <= 3 ? ' urg' : ''), plazoTxt));
    pop.appendChild(el('p', 'pop-ayuda', 'Clic para ver el detalle'));
    pop.hidden = false;
    var r = ancla.getBoundingClientRect(), w = pop.offsetWidth, h = pop.offsetHeight;
    var x = Math.min(Math.max(8, r.left + r.width / 2 - w / 2), window.innerWidth - w - 8);
    var y = r.bottom + 8 + h > window.innerHeight ? r.top - h - 8 : r.bottom + 8;
    pop.style.left = x + 'px';
    pop.style.top = Math.max(8, y) + 'px';
    ancla.setAttribute('aria-describedby', 'pop-exp');
  }
  function ocultarPop() { pop.hidden = true; }
  function conPop(nodo, e) {
    nodo.removeAttribute('title');
    nodo.addEventListener('mouseenter', function () { mostrarPop(nodo, e); });
    nodo.addEventListener('focus', function () { mostrarPop(nodo, e); });
    nodo.addEventListener('mouseleave', ocultarPop);
    nodo.addEventListener('blur', ocultarPop);
  }
  window.addEventListener('scroll', ocultarPop, { passive: true });
  function visibles() { return exps.filter(function (e) { return !e.fila.hidden; }); }

  // ---------- Rutas de derivación ----------
  var RESP = {};   // área -> nombre del responsable (lectura de las reglas)
  Array.prototype.forEach.call(document.querySelectorAll('#datos-rutas li'), function (li) {
    if (li.getAttribute('data-origen-resp')) { RESP[li.getAttribute('data-origen')] = li.getAttribute('data-origen-resp'); }
    if (li.getAttribute('data-destino-resp')) { RESP[li.getAttribute('data-destino')] = li.getAttribute('data-destino-resp'); }
  });
  function iniciales(n) { return n.split(' ').filter(Boolean).slice(0, 2).map(function (p) { return p.charAt(0); }).join('').toUpperCase(); }
  function filaResp(area, cls) {
    var nombre = RESP[area];
    var f = el('div', cls || 'resp');
    if (!nombre) { return f; }
    f.appendChild(el('span', 'resp-ini', iniciales(nombre)));
    f.appendChild(el('span', 'resp-nom', nombre));
    f.title = 'Responsable: ' + nombre;
    return f;
  }
  var rutas = Array.prototype.slice.call(document.querySelectorAll('#datos-rutas li')).map(function (li) {
    return {
      tipo: li.getAttribute('data-tipo'),
      origen: li.getAttribute('data-origen'),
      destino: li.getAttribute('data-destino'),
      orden: parseInt(li.getAttribute('data-orden'), 10),
      condicionada: li.getAttribute('data-condicionada') === 'true'
    };
  });
  // Áreas en el orden en que aparecen en las rutas (la de entrada primero); se suman las que solo están en la bandeja.
  var areas = [];
  rutas.forEach(function (r) {
    [r.origen, r.destino].forEach(function (a) { if (areas.indexOf(a) < 0) { areas.push(a); } });
  });
  exps.forEach(function (e) { if (areas.indexOf(e.area) < 0) { areas.push(e.area); } });

  // ======================================================================
  // Línea de vencimientos (próximos 15 días)
  // ======================================================================
  var N = 16;
  function pintarVencimientos() {
    var pista = document.getElementById('venc-pista');
    if (!pista) { return; }
    pista.textContent = '';
    var dias = el('div', 'vp-dias');
    for (var d = 0; d < N; d++) {
      var f = masDias(d);
      var fer = FERIADOS[f.getDate() + '/' + (f.getMonth() + 1)];
      var c = el('div', 'vp-dia' + ((f.getDay() === 0 || f.getDay() === 6 || fer) ? ' inh' : '') + (d === 0 ? ' hoy' : ''));
      c.appendChild(el('b', 'num', String(f.getDate())));
      c.appendChild(el('span', null, fer ? 'feriado' : DIAS_SEM[f.getDay()]));
      if (fer) { c.title = fer; }
      dias.appendChild(c);
    }
    pista.appendChild(dias);

    var lista = visibles().filter(function (e) { return abierto(e) && e.dias >= 0 && e.dias < N; })
      .sort(function (a, b) { return a.dias - b.dias || a.numero.localeCompare(b.numero); });
    var porDia = {};
    lista.forEach(function (e) { (porDia[e.dias] = porDia[e.dias] || []).push(e); });

    // Cada vencimiento va en el primer nivel libre: dos días seguidos no comparten nivel, así no se enciman.
    var NIVEL_TOP = [4, 50, 96], ALTO_NODO = 38, BASE = 158;
    var ultimo = [-9, -9, -9];
    lista.forEach(function (e) {
      var n = 0;
      while (n < NIVEL_TOP.length - 1 && e.dias - ultimo[n] < 2) { n++; }
      e._nivel = n;
      ultimo[n] = e.dias;
    });

    // Línea base con un punto por día: naranja si ese día vence algo a 3 días o menos, blanco si vence otro, tenue si nada.
    var ancho = pista.clientWidth || 1000;
    var X = function (d) { return (d + 0.5) / N * ancho; };
    var linea = svg('svg', { 'class': 'vp-linea', viewBox: '0 0 ' + ancho + ' 180', width: ancho, height: 180, 'aria-hidden': 'true' });
    lista.forEach(function (e) {   // tallo punteado del punto a su etiqueta
      var x = X(e.dias);
      linea.appendChild(svg('path', { d: 'M' + x + ' ' + (NIVEL_TOP[e._nivel] + ALTO_NODO) + ' V' + (BASE - 6), stroke: e.dias <= 3 ? '#EE7621' : '#9DB7DA', 'stroke-width': 1, 'stroke-dasharray': '3 3', fill: 'none' }));
    });
    linea.appendChild(svg('path', { d: 'M0 ' + BASE + ' H' + ancho, stroke: 'rgba(255,255,255,.55)', 'stroke-width': 1.5, fill: 'none' }));
    for (var k = 0; k < N; k++) {
      var hay = porDia[k];
      var urgente = hay && hay.some(function (e) { return e.dias <= 3; });
      linea.appendChild(svg('circle', {
        cx: X(k), cy: BASE, r: hay ? 5 : 3,
        fill: urgente ? '#EE7621' : (hay ? '#fff' : '#5F82B5'),
        stroke: hay ? '#0A4285' : 'none', 'stroke-width': 2
      }));
    }
    pista.appendChild(linea);

    lista.forEach(function (e) {
      var a = el('a', 'vp-nodo' + (e.estado === 'Observado' ? ' obs' : (e.dias <= 3 ? ' urg' : '')));
      a.href = e.href;
      a.style.left = ((e.dias + 0.5) / N * 100) + '%';
      a.style.top = NIVEL_TOP[e._nivel] + 'px';
      a.appendChild(el('b', 'num', e.corto));
      a.appendChild(el('span', null, e.estado === 'Observado' ? 'observado' : (e.dias === 0 ? 'hoy' : (e.dias === 1 ? '1 día' : e.dias + ' días'))));
      a.setAttribute('aria-label', e.numero + ', ' + e.asunto + '. Vence el ' + dm(e.vence) + '.');
      conPop(a, e);
      pista.appendChild(a);
    });
    var marca = el('div', 'vp-hoy');
    marca.style.left = (0.5 / N * 100) + '%';
    marca.appendChild(el('span', null, 'Hoy'));
    pista.appendChild(marca);

    var vencidos = visibles().filter(function (e) { return abierto(e) && e.dias < 0; }).length;
    var despues = visibles().filter(function (e) { return abierto(e) && e.dias >= N; }).length;
    var pie = document.getElementById('venc-pie');
    var partes = ['Del ' + dm(hoy) + ' al ' + dm(masDias(N - 1)) + '. Los plazos se cuentan en días calendario desde la recepción.'];
    if (vencidos) { partes.push(vencidos === 1 ? '1 expediente ya venció.' : vencidos + ' expedientes ya vencieron.'); }
    if (despues) { partes.push(despues === 1 ? '1 vence más adelante.' : despues + ' vencen más adelante.'); }
    if (!lista.length) { partes.unshift('Ningún expediente visible vence en estos días.'); }
    pie.textContent = partes.join(' ');
  }

  // ======================================================================
  // Semáforo de plazos (cuenta toda la bandeja; al pulsar una fila filtra)
  // ======================================================================
  var COLOR_SEM = { 'vencido': '#B42318', 'por-vencer': '#EE7621', 'proximo': '#D9A21B', 'en-plazo': '#1E9E57' };
  function pintarSemaforo() {
    var dona = document.getElementById('sem-dona');
    if (!dona) { return; }
    var orden = ['vencido', 'por-vencer', 'proximo', 'en-plazo'];
    var cuenta = {};
    orden.forEach(function (k) { cuenta[k] = exps.filter(function (e) { return e.semaforo === k; }).length; });
    var total = orden.reduce(function (s, k) { return s + cuenta[k]; }, 0);
    document.querySelectorAll('.sem-it').forEach(function (b) {
      b.querySelector('.n').textContent = cuenta[b.getAttribute('data-semaforo')];
      b.style.setProperty('--c', COLOR_SEM[b.getAttribute('data-semaforo')]);
    });
    dona.textContent = '';
    var r = 46, C = 2 * Math.PI * r, ini = 0;
    dona.appendChild(svg('circle', { cx: 60, cy: 60, r: r, fill: 'none', stroke: '#E6EBF2', 'stroke-width': 14 }));
    orden.forEach(function (k) {
      if (!cuenta[k]) { return; }
      var largo = cuenta[k] / total * C;
      dona.appendChild(svg('circle', {
        cx: 60, cy: 60, r: r, fill: 'none', stroke: COLOR_SEM[k], 'stroke-width': 14,
        'stroke-dasharray': Math.max(largo - 2, 0.5) + ' ' + C, 'stroke-dashoffset': -ini,
        transform: 'rotate(-90 60 60)'
      }));
      ini += largo;
    });
    var t = svg('text', { x: 60, y: 62, 'text-anchor': 'middle', 'class': 'sem-n', id: 'sem-total' });
    t.textContent = total;
    dona.appendChild(t);
    var s = svg('text', { x: 60, y: 80, 'text-anchor': 'middle', 'class': 'sem-s' });
    s.textContent = 'en curso';
    dona.appendChild(s);
  }

  // ======================================================================
  // Vista "Por áreas"
  // ======================================================================
  function anillo(e) {
    var caja = el('span', 'anillo');
    var r = 17, C = 2 * Math.PI * r;
    var g = svg('svg', { viewBox: '0 0 44 44', 'aria-hidden': 'true' });
    g.appendChild(svg('circle', { cx: 22, cy: 22, r: r, fill: 'none', stroke: '#E6EBF2', 'stroke-width': 4 }));
    if (!abierto(e)) {
      g.appendChild(svg('circle', { cx: 22, cy: 22, r: r, fill: 'none', stroke: '#1E9E57', 'stroke-width': 4 }));
      g.appendChild(svg('path', { d: 'M15 22.5l5 5 9-10', fill: 'none', stroke: '#1E9E57', 'stroke-width': 3 }));
      caja.appendChild(g);
      return caja;
    }
    var consumido = e.dias < 0 ? 1 : Math.min(1, Math.max(0, (e.plazo - e.dias) / e.plazo));
    g.appendChild(svg('circle', {
      cx: 22, cy: 22, r: r, fill: 'none', stroke: COLOR_SEM[e.semaforo], 'stroke-width': 4,
      'stroke-dasharray': (consumido * C) + ' ' + C, transform: 'rotate(-90 22 22)'
    }));
    caja.appendChild(g);
    var n = el('span', 'anillo-n');
    n.appendChild(el('b', 'num', String(Math.abs(e.dias))));
    n.appendChild(el('small', null, e.dias < 0 ? 'venc.' : (e.dias === 1 ? 'día' : 'días')));
    caja.appendChild(n);
    caja.title = 'Plazo consumido: ' + Math.round(consumido * 100) + ' %';
    return caja;
  }

  function tarjeta(e) {
    var a = el('a', 'exp-card ' + (e.estado === 'Resuelto' ? 'res' : (e.estado === 'Observado' ? 'obs' : (e.semaforo === 'por-vencer' || e.semaforo === 'vencido' ? 'urg' : ''))));
    a.href = e.href;
    a.setAttribute('data-numero', e.numero);
    if (e.semaforo === 'por-vencer' || e.semaforo === 'vencido') {
      a.appendChild(el('span', 'cinta', e.dias < 0 ? 'Vencido' : (e.dias === 0 ? 'Vence hoy' : 'Vence en ' + e.dias + (e.dias === 1 ? ' día' : ' días'))));
    }
    var sup = el('div', 'ec-sup');
    var izq = el('div');
    izq.appendChild(el('span', 'tipo ' + (CLASE_TIPO[e.tramite] || ''), CORTO[e.tramite] || e.tramite));
    var num = el('p', 'ec-num num');
    num.appendChild(el('small', null, e.numero.slice(0, -4)));
    num.appendChild(el('strong', null, e.corto));
    izq.appendChild(num);
    sup.appendChild(izq);
    sup.appendChild(anillo(e));
    a.appendChild(sup);
    a.appendChild(el('p', 'ec-asunto', e.asunto));
    if (e.estado === 'Observado' && e.observacion) { a.appendChild(el('p', 'ec-obs', 'Observación: ' + e.observacion)); }
    if (e.opinion && abierto(e)) { a.appendChild(el('span', 'ec-legal', 'Requiere opinión legal')); }
    var inf = el('div', 'ec-inf');
    var b = el('span', 'badge', e.estado);
    b.setAttribute('data-estado', e.estado);
    inf.appendChild(b);
    inf.appendChild(el('span', 'ec-vence num', abierto(e) ? 'Vence ' + dm(e.vence) : 'Atención concluida'));
    a.appendChild(inf);
    return a;
  }

  function textoLlegada(area) {
    var entran = rutas.filter(function (r) { return r.destino === area; });
    if (!entran.length) { return 'Aquí se registran los trámites que presenta el ciudadano.'; }
    return 'Aquí llegan: ' + entran.map(function (r) {
      return (CORTO[r.tipo] || r.tipo).toLowerCase() + ' desde ' + r.origen + (r.condicionada ? ' (solo con opinión legal)' : '');
    }).join('; ') + '.';
  }

  function pintarTablero() {
    var cont = document.getElementById('vista-tablero');
    cont.textContent = '';
    var vis = visibles();
    var hayFiltro = vis.length !== exps.length;
    areas.forEach(function (area) {
      var todos = vis.filter(function (e) { return e.area === area; })
        .sort(function (x, y) { return (!abierto(x)) - (!abierto(y)) || x.dias - y.dias; });
      var col = el('section', 'col-area');
      var cab = el('header', 'col-cab');
      var tit = el('div', 'col-tit');
      var nombre = el('div', 'col-nombre');
      nombre.appendChild(iconoArea(area));
      nombre.appendChild(el('h3', null, area));
      tit.appendChild(nombre);
      tit.appendChild(el('span', 'col-n num', String(todos.length)));
      cab.appendChild(tit);
      cab.appendChild(filaResp(area, 'resp col-resp'));
      // Carga del área: por vencer / en curso / resueltos
      var urg = todos.filter(function (e) { return e.semaforo === 'por-vencer' || e.semaforo === 'vencido'; }).length;
      var ab = todos.filter(abierto).length;
      var carga = el('div', 'col-carga');
      if (todos.length) {
        [[urg, 'var(--naranja)'], [ab - urg, 'var(--azul)'], [todos.length - ab, '#1E9E57']].forEach(function (p) {
          var i = el('i'); i.style.width = (p[0] / todos.length * 100) + '%'; i.style.background = p[1]; carga.appendChild(i);
        });
        carga.title = urg + ' por vencer, ' + (ab - urg) + ' con plazo en curso, ' + (todos.length - ab) + ' resueltos';
      }
      cab.appendChild(carga);
      col.appendChild(cab);
      if (todos.length) {
        todos.forEach(function (e) { col.appendChild(tarjeta(e)); });
      } else {
        var v = el('div', 'col-vacia');
        var dib = iconoArea(area);
        dib.setAttribute('class', 'ico-area grande');
        v.appendChild(dib);
        v.appendChild(el('b', null, hayFiltro ? 'Ningún expediente coincide' : 'Sin expedientes por ahora'));
        v.appendChild(el('span', null, hayFiltro ? 'Quite los filtros para ver todo lo que tiene el área.' : textoLlegada(area)));
        col.appendChild(v);
      }
      cont.appendChild(col);
    });
  }

  // ======================================================================
  // Vista "Flujo entre áreas": columnas según el orden de las reglas
  // ======================================================================
  var COLOR_RUTA = { lic: '#2F6FC4', rec: '#1B8A6B', acc: '#C98A12' };
  function columnasDeFlujo() {
    var col = {};
    rutas.forEach(function (r) { if (!(r.origen in col)) { col[r.origen] = 0; } });
    rutas.forEach(function (r) { col[r.destino] = Math.max(col[r.destino] || 0, r.orden); });
    rutas.forEach(function (r) { if (r.orden === 1) { col[r.origen] = 0; } });
    areas.forEach(function (a) { if (!(a in col)) { col[a] = 0; } });
    return col;
  }

  function pintarFlujo() {
    var cont = document.getElementById('vista-flujo');
    cont.textContent = '';
    var col = columnasDeFlujo();
    var maxCol = Math.max.apply(null, Object.keys(col).map(function (k) { return col[k]; }));
    var lienzo = el('div', 'fl-lienzo');
    lienzo.style.gridTemplateColumns = 'repeat(' + (maxCol + 1) + ', minmax(0, 1fr))';
    var capa = svg('svg', { 'class': 'fl-lineas', 'aria-hidden': 'true' });
    lienzo.appendChild(capa);
    var vis = visibles();
    var nodos = {};
    // Tres filas: la entrada va al centro; un área a la que se llega saltando una columna también va al centro
    // (así su línea pasa por el hueco de la columna intermedia); las demás arriba y abajo.
    for (var c = 0; c <= maxCol; c++) {
      var enCol = areas.filter(function (a) { return col[a] === c; });
      var centro = enCol.filter(function (a) {
        return c === 0 || rutas.some(function (r) { return r.destino === a && col[r.origen] < c - 1; });
      });
      var resto = enCol.filter(function (a) { return centro.indexOf(a) < 0; });
      var filasLibres = centro.length ? [1, 3] : (resto.length === 1 ? [2] : [1, 3, 2]);
      var asignacion = centro.map(function (a) { return [a, 2]; })
        .concat(resto.map(function (a, i) { return [a, filasLibres[i] || (i + 1)]; }));
      asignacion.forEach(function (par) {
        var area = par[0];
        var aqui = vis.filter(function (e) { return e.area === area; });
        var curso = aqui.filter(abierto);
        var caja = el('div', 'fl-area');
        caja.style.gridColumn = String(c + 1);
        caja.style.gridRow = String(par[1]);
        var cab = el('div', 'fl-cab');
        var t = el('div', 'fl-tit');
        t.appendChild(iconoArea(area));
        var tt = el('div');
        tt.appendChild(el('h3', null, area));
        tt.appendChild(el('small', null, c === 0 ? 'Punto de entrada' : textoRuta(area)));
        tt.appendChild(filaResp(area, 'resp fl-resp'));
        t.appendChild(tt);
        cab.appendChild(t);
        var n = el('div', 'fl-n');
        n.appendChild(el('b', 'num', String(curso.length)));
        n.appendChild(el('small', null, 'en curso'));
        cab.appendChild(n);
        caja.appendChild(cab);
        var fichas = el('div', 'fl-fichas');
        aqui.sort(function (x, y) { return x.dias - y.dias; }).forEach(function (e) {
          var f = el('a', 'ficha ' + e.semaforo, e.corto);
          f.href = e.href;
          f.setAttribute('aria-label', e.numero + ', ' + e.estado + (abierto(e) ? ', vence el ' + dm(e.vence) : ''));
          conPop(f, e);
          f.addEventListener('mouseenter', function () { cont._recorrido(e); });
          f.addEventListener('focus', function () { cont._recorrido(e); });
          f.addEventListener('mouseleave', function () { cont._recorrido(null); });
          f.addEventListener('blur', function () { cont._recorrido(null); });
          fichas.appendChild(f);
        });
        if (!aqui.length) { fichas.appendChild(el('span', 'fl-vacio', 'Sin expedientes')); }
        caja.appendChild(fichas);
        lienzo.appendChild(caja);
        nodos[area] = caja;
      });
    }
    cont.appendChild(lienzo);

    var ley = el('ul', 'fl-ley');
    Object.keys(CORTO).forEach(function (tipo) {
      if (!rutas.some(function (r) { return r.tipo === tipo; })) { return; }
      var li = el('li');
      var i = el('i', 'ruta'); i.style.background = COLOR_RUTA[CLASE_TIPO[tipo]];
      li.appendChild(i); li.appendChild(document.createTextNode('Ruta de ' + CORTO[tipo].toLowerCase()));
      ley.appendChild(li);
    });
    [['por-vencer', 'Por vencer'], ['proximo', 'Próximo'], ['en-plazo', 'En plazo'], ['resuelto', 'Resuelto']].forEach(function (p) {
      var li = el('li');
      li.appendChild(el('i', 'ficha-m ' + p[0]));
      li.appendChild(document.createTextNode(p[1]));
      ley.appendChild(li);
    });
    var li2 = el('li'); li2.appendChild(el('i', 'ruta cond')); li2.appendChild(document.createTextNode('Solo si requiere opinión legal'));
    ley.appendChild(li2);
    cont.appendChild(ley);

    function trazar() {
      capa.textContent = '';
      var base = lienzo.getBoundingClientRect();
      capa.setAttribute('viewBox', '0 0 ' + base.width + ' ' + base.height);
      capa.setAttribute('width', base.width);
      capa.setAttribute('height', base.height);
      var salidas = {};
      cont.querySelectorAll('.fl-etq').forEach(function (n) { n.remove(); });
      rutas.forEach(function (r) {
        var o = nodos[r.origen], d = nodos[r.destino];
        if (!o || !d) { return; }
        var ro = o.getBoundingClientRect(), rd = d.getBoundingClientRect();
        var k = salidas[r.origen] = (salidas[r.origen] || 0) + 1;
        var total = rutas.filter(function (x) { return x.origen === r.origen; }).length;
        var desf = (k - (total + 1) / 2) * 12;
        var x1 = ro.right - base.left, y1 = ro.top - base.top + ro.height / 2 + desf;
        var x2 = rd.left - base.left, y2 = rd.top - base.top + rd.height / 2;
        var codo = 22;
        var dpath = 'M' + x1 + ' ' + y1 + ' H' + (x1 + codo) + ' L' + (x2 - codo) + ' ' + y2 + ' H' + x2;
        var color = COLOR_RUTA[CLASE_TIPO[r.tipo]] || '#64748B';
        capa.appendChild(svg('path', {
          d: dpath, fill: 'none', stroke: color, 'stroke-width': 3,
          'stroke-dasharray': r.condicionada ? '7 5' : 'none',
          'class': 'fl-tramo', 'data-tipo': r.tipo, 'data-origen': r.origen, 'data-destino': r.destino
        }));
        capa.appendChild(svg('rect', { x: x1 - 3, y: y1 - 3, width: 6, height: 6, fill: color }));
        capa.appendChild(svg('rect', { x: x2 - 4, y: y2 - 4, width: 8, height: 8, fill: '#fff', stroke: color, 'stroke-width': 2 }));
        var etq = el('span', 'fl-etq', r.condicionada ? 'Opinión legal' : CORTO[r.tipo]);
        etq.setAttribute('data-tipo', r.tipo); etq.setAttribute('data-origen', r.origen); etq.setAttribute('data-destino', r.destino);
        etq.style.left = ((x1 + x2) / 2) + 'px';
        etq.style.top = ((y1 + y2) / 2) + 'px';
        etq.style.borderColor = color;
        etq.style.color = color;
        lienzo.appendChild(etq);
      });
    }
    trazar();
    cont._trazar = trazar;

    // Recorrido de un expediente: tramos de su trámite desde la entrada hasta el área donde está hoy
    function resaltarRecorrido(e) {
      cont.classList.toggle('con-recorrido', !!e);
      var tramos = {};
      if (e) {
        var propios = rutas.filter(function (r) { return r.tipo === e.tramite; }).sort(function (a, b) { return a.orden - b.orden; });
        for (var k = 0; k < propios.length; k++) {
          if (propios[k].origen === e.area) { break; }
          tramos[propios[k].origen + '>' + propios[k].destino] = true;
          if (propios[k].destino === e.area) { break; }
        }
      }
      cont.querySelectorAll('.fl-tramo, .fl-etq').forEach(function (n) {
        n.classList.toggle('en-recorrido', !!tramos[n.getAttribute('data-origen') + '>' + n.getAttribute('data-destino')]);
      });
      Object.keys(nodos).forEach(function (a) {
        nodos[a].classList.toggle('en-recorrido', !!e && (a === e.area || Object.keys(tramos).some(function (t) { return t.split('>').indexOf(a) >= 0; })));
      });
    }
    cont._recorrido = resaltarRecorrido;
  }
  function textoRuta(area) {
    var entran = rutas.filter(function (r) { return r.destino === area; });
    return entran.map(function (r) { return CORTO[r.tipo] + (r.condicionada ? ' con opinión legal' : ''); }).join(' · ');
  }

  // ======================================================================
  // Vista "Calendario": un mes con la carga de expedientes en curso por día y lo que vence cada día
  // ======================================================================
  var MESES = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto', 'setiembre', 'octubre', 'noviembre', 'diciembre'];
  var desfaseMes = 0;
  function mismoDia(x, y) { return x.getFullYear() === y.getFullYear() && x.getMonth() === y.getMonth() && x.getDate() === y.getDate(); }
  function tono(t) {   // papel azulado -> azul institucional
    var a = [238, 243, 250], b = [11, 79, 159];
    return 'rgb(' + a.map(function (v, i) { return Math.round(v + (b[i] - v) * t); }).join(',') + ')';
  }
  function pintarCalendario() {
    var cont = document.getElementById('vista-calendario');
    cont.textContent = '';
    var base = new Date(hoy.getFullYear(), hoy.getMonth() + desfaseMes, 1);
    var vis = visibles().filter(abierto);

    var cab = el('div', 'cal-cab');
    var nav = el('div', 'cal-nav');
    var ant = el('button', 'cal-btn', '‹'); ant.type = 'button'; ant.setAttribute('aria-label', 'Mes anterior');
    var sig = el('button', 'cal-btn', '›'); sig.type = 'button'; sig.setAttribute('aria-label', 'Mes siguiente');
    var tit = el('h3', 'cal-titulo', MESES[base.getMonth()].charAt(0).toUpperCase() + MESES[base.getMonth()].slice(1) + ' ' + base.getFullYear());
    tit.setAttribute('aria-live', 'polite');
    nav.appendChild(ant); nav.appendChild(tit); nav.appendChild(sig);
    if (desfaseMes !== 0) { var vol = el('button', 'cal-hoy', 'Volver a hoy'); vol.type = 'button'; vol.addEventListener('click', function () { desfaseMes = 0; pintarCalendario(); }); nav.appendChild(vol); }
    cab.appendChild(nav);
    var ley = el('div', 'cal-ley');
    ley.appendChild(el('span', null, 'Expedientes en curso por día:'));
    var escala = el('span', 'cal-escala');
    for (var k = 0; k <= 6; k++) { var i = el('i'); i.style.background = tono(k / 6 * .85); escala.appendChild(i); }
    ley.appendChild(el('small', null, 'menos'));
    ley.appendChild(escala);
    ley.appendChild(el('small', null, 'más'));
    var lv = el('span', 'cal-ley-v'); lv.appendChild(el('i', 'vchip-m')); lv.appendChild(document.createTextNode('vence ese día'));
    ley.appendChild(lv);
    cab.appendChild(ley);
    cont.appendChild(cab);
    ant.addEventListener('click', function () { desfaseMes--; pintarCalendario(); });
    sig.addEventListener('click', function () { desfaseMes++; pintarCalendario(); });

    var grid = el('div', 'cal-grid');
    ['lun', 'mar', 'mié', 'jue', 'vie', 'sáb', 'dom'].forEach(function (d) { grid.appendChild(el('div', 'cal-dsem', d)); });
    var primero = (base.getDay() + 6) % 7;                 // lunes = 0
    var diasMes = new Date(base.getFullYear(), base.getMonth() + 1, 0).getDate();
    var maxCarga = Math.max(1, vis.length);
    for (var v = 0; v < primero; v++) { grid.appendChild(el('div', 'cal-dia fuera')); }
    for (var d = 1; d <= diasMes; d++) {
      var f = new Date(base.getFullYear(), base.getMonth(), d);
      var fer = FERIADOS[d + '/' + (f.getMonth() + 1)];
      var enCurso = vis.filter(function (e) { return e.registro <= f && f <= e.vence; });
      var vencen = vis.filter(function (e) { return mismoDia(e.vence, f); });
      var t = enCurso.length / maxCarga * .85;
      var celda = el('div', 'cal-dia' + ((f.getDay() === 0 || f.getDay() === 6 || fer) ? ' inh' : '') + (mismoDia(f, hoy) ? ' hoy' : '') + (f < hoy && !mismoDia(f, hoy) ? ' pasado' : ''));
      celda.style.setProperty('--fondo', tono(t));
      celda.style.setProperty('--tinta', t > .45 ? '#fff' : 'var(--texto)');
      var sup = el('div', 'cal-sup');
      sup.appendChild(el('b', 'num', String(d)));
      if (mismoDia(f, hoy)) { sup.appendChild(el('span', 'cal-etq hoy', 'Hoy')); }
      else if (fer) { sup.appendChild(el('span', 'cal-etq', 'Feriado')); }
      celda.appendChild(sup);
      if (fer) { celda.title = fer; }
      if (enCurso.length) { celda.appendChild(el('span', 'cal-carga', enCurso.length + ' en curso')); }
      var chips = el('div', 'cal-chips');
      vencen.forEach(function (e) {
        var c = el('a', 'vchip' + (e.dias <= 3 ? ' urg' : ''), e.corto);
        c.href = e.href;
        conPop(c, e);
        chips.appendChild(c);
      });
      celda.appendChild(chips);
      celda.setAttribute('aria-label', d + ' de ' + MESES[f.getMonth()] + (fer ? ', feriado' : '') + '. ' + enCurso.length + ' en curso.' +
        (vencen.length ? ' Vence: ' + vencen.map(function (e) { return e.numero; }).join(', ') + '.' : ''));
      grid.appendChild(celda);
    }
    var cuerpoCal = el('div', 'cal-cuerpo');
    cuerpoCal.appendChild(grid);
    cuerpoCal.appendChild(agenda(base, vis));
    cont.appendChild(cuerpoCal);
  }

  // Agenda del mes mostrado: vencimientos agrupados por día y días hábiles que quedan
  function habil(f) { return f.getDay() !== 0 && f.getDay() !== 6 && !FERIADOS[f.getDate() + '/' + (f.getMonth() + 1)]; }
  function agenda(base, vis) {
    var a = el('aside', 'cal-agenda');
    a.appendChild(el('h4', null, 'Vencimientos de ' + MESES[base.getMonth()]));
    var delMes = vis.filter(function (e) { return e.vence.getFullYear() === base.getFullYear() && e.vence.getMonth() === base.getMonth(); })
      .sort(function (x, y) { return x.vence - y.vence; });
    var lista = el('ol', 'ag-lista');
    var grupos = {};
    delMes.forEach(function (e) { (grupos[e.vence.getDate()] = grupos[e.vence.getDate()] || []).push(e); });
    Object.keys(grupos).map(Number).sort(function (x, y) { return x - y; }).forEach(function (d) {
      var f = new Date(base.getFullYear(), base.getMonth(), d);
      var li = el('li', 'ag-dia' + (grupos[d].some(function (e) { return e.dias <= 3; }) ? ' urg' : ''));
      var fe = el('div', 'ag-fecha');
      fe.appendChild(el('b', 'num', String(d)));
      fe.appendChild(el('span', null, DIAS_SEM[f.getDay()]));
      li.appendChild(fe);
      var items = el('div', 'ag-items');
      grupos[d].forEach(function (e) {
        var it = el('a', 'ag-it');
        it.href = e.href;
        it.appendChild(el('b', 'num', e.numero));
        it.appendChild(el('span', null, e.asunto));
        it.appendChild(el('small', null, e.area + ' · ' + (e.dias < 0 ? 'vencido' : (e.dias === 0 ? 'vence hoy' : (e.dias === 1 ? 'queda 1 día' : 'quedan ' + e.dias + ' días')))));
        conPop(it, e);
        items.appendChild(it);
      });
      li.appendChild(items);
      lista.appendChild(li);
    });
    if (!delMes.length) { lista.appendChild(el('li', 'ag-vacio', 'Ningún expediente visible vence este mes.')); }
    a.appendChild(lista);
    // Días hábiles que quedan en el mes (desde hoy, o el mes entero si es futuro)
    var fin = new Date(base.getFullYear(), base.getMonth() + 1, 0);
    var desde = base > hoy ? base : hoy;
    var n = 0;
    for (var f = new Date(desde); f <= fin; f.setDate(f.getDate() + 1)) { if (habil(f)) { n++; } }
    var h = el('p', 'ag-habiles');
    if (fin < hoy) { h.textContent = 'Mes cerrado.'; }
    else {
      h.appendChild(el('b', 'num', String(n)));
      h.appendChild(document.createTextNode((n === 1 ? ' día hábil' : ' días hábiles') + ' quedan en ' + MESES[base.getMonth()] + (base > hoy ? '' : ' desde hoy') + '. No cuentan fines de semana ni feriados.'));
    }
    a.appendChild(h);
    return a;
  }

  // ======================================================================
  // Saludo de la franja: hora del día y resumen del área de quien inició sesión
  // ======================================================================
  function pintarSaludo() {
    var s = document.getElementById('saludo');
    if (!s) { return; }
    var h = new Date().getHours();
    var saludo = h < 12 ? 'Buenos días' : (h < 19 ? 'Buenas tardes' : 'Buenas noches');
    var nombre = (s.getAttribute('data-nombre') || '').split(' ')[0];
    var area = s.getAttribute('data-area');
    var lista = exps.filter(function (e) { return abierto(e) && (!area || e.area === area); });
    var urg = lista.filter(function (e) { return e.dias <= 3; }).length;
    s.textContent = '';
    if (area) { s.appendChild(iconoArea(area)); }
    var t = el('span');
    t.appendChild(el('b', null, saludo + (nombre ? ', ' + nombre : '') + '.'));
    var resumen = area
      ? (lista.length ? ' ' + area + ' tiene ' + lista.length + (lista.length === 1 ? ' expediente en curso' : ' expedientes en curso') : ' ' + area + ' no tiene expedientes en curso.')
      : ' La bandeja tiene ' + lista.length + ' expedientes en curso';
    t.appendChild(document.createTextNode(resumen));
    if (lista.length) {
      t.appendChild(document.createTextNode(urg ? (urg === 1 ? ', 1 vence en 3 días o menos.' : ', ' + urg + ' vencen en 3 días o menos.') : ', ninguno por vencer.'));
    }
    s.appendChild(t);
    if (area && lista.length) {
      var b = el('button', 'act saludo-ver', 'Ver solo los de mi área');
      b.type = 'button';
      b.addEventListener('click', function () {
        var sel = document.getElementById('filtro-area');
        sel.value = area;
        sel.dispatchEvent(new Event('change'));
        document.querySelector('.tarjeta-tabla').scrollIntoView({ behavior: 'smooth', block: 'start' });
      });
      s.appendChild(b);
    }
    s.hidden = false;
  }

  // ======================================================================
  // Cambio de vista
  // ======================================================================
  var CLAVE = 'sgtd.vista';
  var botones = Array.prototype.slice.call(document.querySelectorAll('.vista-btn'));
  var vistas = { lista: document.getElementById('vista-lista'), tablero: document.getElementById('vista-tablero'), flujo: document.getElementById('vista-flujo'), calendario: document.getElementById('vista-calendario') };
  var actual = 'lista';
  function mostrar(v) {
    actual = vistas[v] ? v : 'lista';
    Object.keys(vistas).forEach(function (k) { vistas[k].hidden = k !== actual; });
    botones.forEach(function (b) { b.setAttribute('aria-pressed', b.getAttribute('data-vista') === actual ? 'true' : 'false'); });
    var pieTabla = document.querySelector('.pie-tabla');
    if (pieTabla) { pieTabla.hidden = actual !== 'lista'; }
    redibujar();
    try { sessionStorage.setItem(CLAVE, actual); } catch (e) { /* sin almacenamiento */ }
  }
  function redibujar() {
    pintarVencimientos();
    if (actual === 'tablero') { pintarTablero(); }
    if (actual === 'flujo') { pintarFlujo(); }
    if (actual === 'calendario') { pintarCalendario(); }
  }
  botones.forEach(function (b) { b.addEventListener('click', function () { mostrar(b.getAttribute('data-vista')); }); });
  document.addEventListener('bandeja:filtrada', redibujar);
  var espera;
  window.addEventListener('resize', function () {
    clearTimeout(espera);
    espera = setTimeout(function () {
      pintarVencimientos();
      var f = vistas.flujo; if (actual === 'flujo' && f._trazar) { f._trazar(); }
    }, 120);
  });

  pintarSemaforo();
  pintarSaludo();

  // Pista de las vistas: una vez por sesión del navegador; se cierra sola, con la ✕ o al elegir una vista
  (function () {
    var CLAVE_PISTA = 'sgtd.pista-vistas';
    try { if (sessionStorage.getItem(CLAVE_PISTA)) { return; } } catch (e) { return; }
    var grupo = document.querySelector('.vistas');
    if (!grupo) { return; }
    var pista = el('div', 'pista-vistas');
    pista.setAttribute('role', 'status');
    pista.appendChild(el('span', null, 'Prueba las otras vistas: por áreas, flujo entre áreas o calendario.'));
    var x = el('button', 'pista-cerrar', '×');
    x.type = 'button';
    x.setAttribute('aria-label', 'Cerrar la pista');
    pista.appendChild(x);
    grupo.appendChild(pista);
    function cerrarPista() {
      if (!pista.parentNode) { return; }
      pista.classList.add('saliendo');
      window.setTimeout(function () { if (pista.parentNode) { pista.remove(); } }, 250);
      try { sessionStorage.setItem(CLAVE_PISTA, '1'); } catch (e) { /* sin almacenamiento */ }
    }
    x.addEventListener('click', cerrarPista);
    botones.forEach(function (b) { b.addEventListener('click', cerrarPista); });
    window.setTimeout(cerrarPista, 9000);
  })();
  var guardada = 'lista';
  try { guardada = sessionStorage.getItem(CLAVE) || 'lista'; } catch (e) { /* sin almacenamiento */ }
  mostrar(guardada);
})();
