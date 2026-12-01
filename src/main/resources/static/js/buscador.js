/* Buscador rápido (Ctrl+K o el botón "Buscar" de la cabecera): abre un expediente por número, trámite o asunto,
   o salta a otra pantalla. En la bandeja usa las filas de la tabla; en las demás pantallas lee la bandeja con una
   petición GET a "/" (solo lectura). */
(function () {
  'use strict';
  var boton = document.getElementById('abrir-buscador');
  if (!boton) { return; }   // login y error: sin cabecera, sin buscador

  var fondo, entrada, lista, volver, items = [], activo = 0, datos = null;

  function sinTildes(s) { return s.normalize ? s.normalize('NFD').replace(/[̀-ͯ]/g, '') : s; }
  function el(tag, cls, texto) {
    var n = document.createElement(tag);
    if (cls) { n.className = cls; }
    if (texto != null) { n.textContent = texto; }
    return n;
  }

  function leerFilas(raiz) {
    return Array.prototype.slice.call(raiz.querySelectorAll('tr[data-fila]')).map(function (f) {
      var enlace = f.querySelector('a.act');
      return {
        numero: f.getAttribute('data-numero'),
        asunto: f.getAttribute('data-asunto') || '',
        tramite: f.getAttribute('data-tramite') || '',
        estado: f.getAttribute('data-estado'),
        area: f.getAttribute('data-area'),
        dias: parseInt(f.getAttribute('data-dias'), 10),
        href: enlace ? enlace.getAttribute('href') : '/'
      };
    });
  }
  function cargar() {
    if (datos) { return Promise.resolve(datos); }
    if (document.querySelector('tr[data-fila]')) { datos = leerFilas(document); return Promise.resolve(datos); }
    return fetch(boton.getAttribute('data-bandeja') || '/', { credentials: 'same-origin' })
      .then(function (r) { return r.text(); })
      .then(function (html) { datos = leerFilas(new DOMParser().parseFromString(html, 'text/html')); return datos; })
      .catch(function () { datos = []; return datos; });
  }

  // Pantallas a las que se puede saltar: las pestañas de la cabecera.
  var paginas = Array.prototype.slice.call(document.querySelectorAll('nav.tabs a.tab')).map(function (a) {
    return { nombre: a.textContent.replace(/\d+$/, '').trim(), href: a.getAttribute('href') };
  });

  var TIPO = {
    'Licencia de funcionamiento': ['lic', 'Licencia'],
    'Reclamo por servicios públicos': ['rec', 'Reclamo'],
    'Solicitud de acceso a la información pública': ['acc', 'Acceso a la información']
  };

  function construir() {
    fondo = el('div', 'cmd-fondo');
    fondo.hidden = true;
    var caja = el('div', 'cmd');
    caja.setAttribute('role', 'dialog');
    caja.setAttribute('aria-modal', 'true');
    caja.setAttribute('aria-labelledby', 'cmd-titulo');
    var cab = el('div', 'cmd-cab');
    var sup = el('div', 'cmd-cab-sup');
    var tit = el('span', 'cmd-titulo', 'Buscar expediente');
    tit.id = 'cmd-titulo';
    sup.appendChild(tit);
    var cerrarBtn = el('button', 'cmd-cerrar');
    cerrarBtn.type = 'button';
    cerrarBtn.appendChild(el('kbd', null, 'Esc'));
    cerrarBtn.appendChild(document.createTextNode(' Cerrar'));
    cerrarBtn.addEventListener('click', function () { cerrar(); });
    sup.appendChild(cerrarBtn);
    cab.appendChild(sup);
    var fila = el('div', 'cmd-entrada');
    fila.innerHTML = '<svg class="ico" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="square" aria-hidden="true"><circle cx="10.5" cy="10.5" r="6.5"/><path d="M15.5 15.5l5 5"/></svg>';
    entrada = el('input');
    entrada.type = 'text';
    entrada.placeholder = 'N.º de expediente, trámite, asunto o área';
    entrada.setAttribute('aria-label', 'Buscar expediente');
    entrada.setAttribute('aria-controls', 'cmd-lista');
    entrada.setAttribute('autocomplete', 'off');
    fila.appendChild(entrada);
    cab.appendChild(fila);
    lista = el('ul', 'cmd-lista');
    lista.id = 'cmd-lista';
    lista.setAttribute('role', 'listbox');
    var pie = el('div', 'cmd-pie');
    pie.innerHTML = '<span><kbd>↑</kbd><kbd>↓</kbd> moverse</span><span><kbd>Enter</kbd> abrir</span><span class="cmd-pie-der">Sin texto se listan primero los que vencen antes</span>';
    caja.appendChild(cab); caja.appendChild(lista); caja.appendChild(pie);
    fondo.appendChild(caja);
    document.body.appendChild(fondo);

    fondo.addEventListener('mousedown', function (ev) { if (ev.target === fondo) { cerrar(); } });
    entrada.addEventListener('input', pintar);
    entrada.addEventListener('keydown', function (ev) {
      if (ev.key === 'ArrowDown') { ev.preventDefault(); marcar(activo + 1); }
      else if (ev.key === 'ArrowUp') { ev.preventDefault(); marcar(activo - 1); }
      else if (ev.key === 'Enter') { ev.preventDefault(); if (items[activo]) { location.href = items[activo].querySelector('a').href; } }
      else if (ev.key === 'Escape') { ev.preventDefault(); cerrar(); }
      else if (ev.key === 'Tab') { ev.preventDefault(); }
    });
  }

  // Texto con la parte buscada resaltada (como en la tabla de la bandeja)
  function conResaltado(texto, q) {
    var frag = document.createDocumentFragment();
    if (!q) { frag.appendChild(document.createTextNode(texto)); return frag; }
    var base = sinTildes(texto.toLowerCase()), desde = 0, i = base.indexOf(q);
    while (i >= 0) {
      frag.appendChild(document.createTextNode(texto.slice(desde, i)));
      frag.appendChild(el('mark', 'resaltado', texto.slice(i, i + q.length)));
      desde = i + q.length;
      i = base.indexOf(q, desde);
    }
    frag.appendChild(document.createTextNode(texto.slice(desde)));
    return frag;
  }

  function plazo(e) {
    if (e.estado === 'Resuelto') { return el('span', 'cmd-plazo res', 'Resuelto'); }
    if (e.dias < 0) { return el('span', 'cmd-plazo urg', 'Vencido'); }
    var t = e.dias === 0 ? 'Vence hoy' : (e.dias === 1 ? 'Vence en 1 día' : 'Vence en ' + e.dias + ' días');
    return el('span', 'cmd-plazo' + (e.dias <= 3 ? ' urg' : ''), t);
  }

  function filaExpediente(e, q) {
    var li = el('li', 'cmd-it');
    li.setAttribute('role', 'option');
    var tipo = TIPO[e.tramite] || ['', e.tramite];
    var a = el('a', 'cmd-exp ' + tipo[0]);
    a.href = e.href;
    var num = el('span', 'cmd-num num');
    num.appendChild(el('small', null, e.numero.slice(0, -4)));
    var fuerte = el('strong');
    fuerte.appendChild(conResaltado(e.numero.slice(-4), q.length <= 4 ? q : ''));
    num.appendChild(fuerte);
    a.appendChild(num);
    var txt = el('span', 'cmd-txt');
    var asunto = el('b');
    asunto.appendChild(conResaltado(e.asunto, q));
    txt.appendChild(asunto);
    var sub = el('small');
    sub.appendChild(document.createTextNode(tipo[1] + ' · '));
    sub.appendChild(conResaltado(e.area, q));
    txt.appendChild(sub);
    a.appendChild(txt);
    var der = el('span', 'cmd-der');
    der.appendChild(plazo(e));
    var b = el('span', 'badge', e.estado);
    b.setAttribute('data-estado', e.estado);
    der.appendChild(b);
    a.appendChild(der);
    li.appendChild(a);
    return li;
  }

  function marcar(i) {
    if (!items.length) { return; }
    activo = (i + items.length) % items.length;
    items.forEach(function (li, k) {
      li.classList.toggle('activo', k === activo);
      li.setAttribute('aria-selected', k === activo ? 'true' : 'false');
    });
    items[activo].scrollIntoView({ block: 'nearest' });
  }

  function pintar() {
    var q = sinTildes(entrada.value.trim().toLowerCase());
    lista.textContent = '';
    items = [];
    var exps = (datos || []).filter(function (e) {
      return !q || sinTildes((e.numero + ' ' + e.tramite + ' ' + e.asunto + ' ' + e.area).toLowerCase()).indexOf(q) >= 0;
    });
    if (!q) {   // sin texto: primero lo que vence antes; los resueltos al final
      exps.sort(function (x, y) { return (x.estado === 'Resuelto') - (y.estado === 'Resuelto') || x.dias - y.dias; });
    }
    exps = exps.slice(0, 6);
    if (exps.length) {
      lista.appendChild(el('li', 'cmd-grupo', q ? 'Expedientes que coinciden' : 'Vencen primero'));
      exps.forEach(function (e) { var li = filaExpediente(e, q); lista.appendChild(li); items.push(li); });
    }
    var pags = paginas.filter(function (p) { return !q || sinTildes(p.nombre.toLowerCase()).indexOf(q) >= 0; });
    if (pags.length) {
      lista.appendChild(el('li', 'cmd-grupo', 'Ir a'));
      pags.forEach(function (p) {
        var li = el('li', 'cmd-it cmd-pag');
        li.setAttribute('role', 'option');
        var a = el('a');
        a.href = p.href;
        a.appendChild(el('span', 'cmd-pag-ic', '›'));
        a.appendChild(el('b', null, p.nombre));
        li.appendChild(a);
        lista.appendChild(li);
        items.push(li);
      });
    }
    if (!items.length) {
      var nada = el('li', 'cmd-nada');
      nada.innerHTML = '<svg width="64" height="64" viewBox="0 0 72 72" aria-hidden="true"><rect x="8" y="18" width="46" height="38" fill="#E8F0FA" stroke="#9FB6D6" stroke-width="2"/><path d="M8 18h17l5 6h24" fill="none" stroke="#9FB6D6" stroke-width="2"/><circle cx="46" cy="44" r="11" fill="#fff" stroke="#0B4F9F" stroke-width="3"/><path d="M54 52l9 9" stroke="#0B4F9F" stroke-width="4" stroke-linecap="square"/><path d="M41 44h10" stroke="#EE7621" stroke-width="3"/></svg>';
      var t = el('div');
      if (datos === null) { t.appendChild(el('b', null, 'Cargando la bandeja…')); }
      else if (!datos.length) { t.appendChild(el('b', null, 'No se pudo leer la bandeja.')); t.appendChild(el('span', null, 'Recargue la página e intente de nuevo.')); }
      else { t.appendChild(el('b', null, 'Ningún expediente coincide con «' + entrada.value.trim() + '».')); t.appendChild(el('span', null, 'Pruebe con el número (por ejemplo, 0004), el tipo de trámite o el área.')); }
      nada.appendChild(t);
      lista.appendChild(nada);
    }
    activo = 0;
    marcar(0);
  }

  function abrir() {
    if (!fondo) { construir(); }
    volver = document.activeElement;
    fondo.hidden = false;
    entrada.value = '';
    pintar();
    entrada.focus();
    cargar().then(function () { if (!fondo.hidden) { pintar(); } });
  }
  function cerrar() {
    fondo.hidden = true;
    if (volver && volver.focus) { volver.focus(); }
  }

  boton.addEventListener('click', abrir);
  document.addEventListener('keydown', function (ev) {
    if ((ev.ctrlKey || ev.metaKey) && !ev.altKey && ev.key.toLowerCase() === 'k') {
      ev.preventDefault();
      if (fondo && !fondo.hidden) { cerrar(); } else { abrir(); }
    }
  });
})();
