/* Panel lateral de detalle (bandeja): al abrir un expediente desde el tablero, el flujo, el calendario, la línea de
   vencimientos, los avisos o la tabla, se muestra a la derecha su plazo, su ruta y su historial sin salir de la
   bandeja. Lee la página de detalle con un GET (solo lectura); derivar sigue haciéndose en esa página. */
(function () {
  'use strict';
  var bandeja = document.getElementById('bandeja');
  if (!bandeja || !window.fetch || !window.DOMParser) { return; }

  var velo, panel, cuerpo, numEl, badgeEl, tramiteEl, enlaceCompleto, enlaceDerivar, notaDerivar, volverA, pedido = 0;

  function el(tag, cls, texto) {
    var n = document.createElement(tag);
    if (cls) { n.className = cls; }
    if (texto != null) { n.textContent = texto; }
    return n;
  }

  function crear() {
    velo = el('div', 'panel-velo');
    velo.hidden = true;
    panel = el('aside', 'panel-det');
    panel.hidden = true;
    panel.setAttribute('role', 'dialog');
    panel.setAttribute('aria-modal', 'true');
    panel.setAttribute('aria-labelledby', 'panel-num');
    var cab = el('header', 'panel-cab');
    var sup = el('div', 'panel-sup');
    sup.appendChild(el('span', 'panel-eyebrow', 'Expediente'));
    var cerrarBtn = el('button', 'panel-cerrar');
    cerrarBtn.type = 'button';
    cerrarBtn.setAttribute('aria-label', 'Cerrar el panel');
    cerrarBtn.innerHTML = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>';
    cerrarBtn.addEventListener('click', cerrar);
    sup.appendChild(cerrarBtn);
    cab.appendChild(sup);
    var fila = el('div', 'panel-fila');
    numEl = el('h2', 'panel-num num');
    numEl.id = 'panel-num';
    badgeEl = el('span', 'badge');
    fila.appendChild(numEl);
    fila.appendChild(badgeEl);
    cab.appendChild(fila);
    tramiteEl = el('p', 'panel-tramite');
    cab.appendChild(tramiteEl);
    cuerpo = el('div', 'panel-cuerpo');
    var pie = el('footer', 'panel-pie');
    notaDerivar = el('p', 'panel-nota');
    enlaceDerivar = el('a', 'btn btn-primario', 'Derivar expediente');
    enlaceCompleto = el('a', 'btn btn-sec', 'Abrir expediente completo');
    pie.appendChild(notaDerivar);
    var botones = el('div', 'panel-botones');
    botones.appendChild(enlaceCompleto);
    botones.appendChild(enlaceDerivar);
    pie.appendChild(botones);
    panel.appendChild(cab);
    panel.appendChild(cuerpo);
    panel.appendChild(pie);
    document.body.appendChild(velo);
    document.body.appendChild(panel);
    velo.addEventListener('click', cerrar);
    panel.addEventListener('keydown', function (ev) {
      if (ev.key === 'Escape') { ev.preventDefault(); cerrar(); return; }
      if (ev.key !== 'Tab') { return; }
      var focos = panel.querySelectorAll('a[href], button:not([disabled])');
      if (!focos.length) { return; }
      var primero = focos[0], ultimo = focos[focos.length - 1];
      if (ev.shiftKey && document.activeElement === primero) { ev.preventDefault(); ultimo.focus(); }
      else if (!ev.shiftKey && document.activeElement === ultimo) { ev.preventDefault(); primero.focus(); }
    });
  }

  function seccion(titulo, contenido) {
    var s = el('section', 'panel-sec');
    s.appendChild(el('h3', null, titulo));
    s.appendChild(contenido);
    return s;
  }

  function abrir(href, numero) {
    if (!panel) { crear(); }
    volverA = document.activeElement;
    var id = ++pedido;
    numEl.textContent = numero || '';
    badgeEl.hidden = true;
    tramiteEl.textContent = '';
    cuerpo.textContent = '';
    cuerpo.appendChild(el('p', 'panel-cargando', 'Cargando el expediente…'));
    enlaceCompleto.href = href;
    enlaceDerivar.hidden = true;
    notaDerivar.textContent = '';
    velo.hidden = false;
    panel.hidden = false;
    document.body.classList.add('con-panel');
    void panel.offsetWidth;   // fuerza el estilo inicial para que la entrada se anime
    panel.classList.add('abierto');
    velo.classList.add('abierto');
    panel.querySelector('.panel-cerrar').focus();

    fetch(href, { credentials: 'same-origin', headers: { 'Accept': 'text/html' } })
      .then(function (r) { if (!r.ok) { throw new Error(r.status); } return r.text(); })
      .then(function (html) {
        if (id !== pedido) { return; }
        var doc = new DOMParser().parseFromString(html, 'text/html');
        var titulo = doc.querySelector('h1.titulo');
        if (!titulo) { throw new Error('sin detalle'); }
        numEl.textContent = titulo.textContent.trim();
        var badge = doc.querySelector('.fila-titulo .badge');
        if (badge) { badgeEl.textContent = badge.textContent; badgeEl.setAttribute('data-estado', badge.getAttribute('data-estado')); badgeEl.hidden = false; }
        var sub = doc.querySelector('.franja .sub');
        tramiteEl.textContent = sub ? sub.textContent.trim() : '';
        cuerpo.textContent = '';

        var datos = doc.querySelector('dl.datos');
        if (datos) { cuerpo.appendChild(seccion('Datos', document.importNode(datos, true))); }
        var plazo = doc.querySelector('.plazo-detalle');
        if (plazo) { cuerpo.appendChild(seccion('Plazo', document.importNode(plazo, true))); }
        var ruta = doc.querySelector('#ruta-exp');
        if (ruta) {
          var copia = document.importNode(ruta, true);
          copia.removeAttribute('id');
          copia.classList.add('compacta');
          var marco = el('div', 'ruta-tarjeta panel-ruta');
          marco.appendChild(copia);
          cuerpo.appendChild(seccion('Ruta del trámite', marco));
          if (window.SGTD && window.SGTD.pintarRuta) { window.SGTD.pintarRuta(copia, false); }
        }
        var hist = doc.querySelector('.linea-tiempo');
        if (hist) { cuerpo.appendChild(seccion('Historial', document.importNode(hist, true))); }

        var boton = doc.querySelector('#abrir-derivar');
        if (boton && !boton.disabled) {
          enlaceDerivar.href = href + '#derivar';
          enlaceDerivar.hidden = false;
        } else {
          var motivo = boton ? boton.parentNode.querySelector('p.nota') : null;
          notaDerivar.textContent = motivo ? motivo.textContent.trim() : 'Su rol no deriva este expediente.';
        }
      })
      .catch(function () {
        if (id !== pedido) { return; }
        cuerpo.textContent = '';
        cuerpo.appendChild(el('p', 'panel-cargando', 'No se pudo cargar el expediente. Ábralo en su página completa.'));
      });
  }

  function cerrar() {
    if (!panel || panel.hidden) { return; }
    pedido++;
    panel.classList.remove('abierto');
    velo.classList.remove('abierto');
    document.body.classList.remove('con-panel');
    window.setTimeout(function () { panel.hidden = true; velo.hidden = true; }, 200);
    if (volverA && volverA.focus) { volverA.focus(); }
  }

  // Enlaces a un expediente dentro de la bandeja: se abren en el panel (Ctrl/clic medio siguen abriendo la página)
  document.addEventListener('click', function (ev) {
    if (ev.defaultPrevented || ev.button !== 0 || ev.ctrlKey || ev.metaKey || ev.shiftKey || ev.altKey) { return; }
    var a = ev.target.closest ? ev.target.closest('a[href]') : null;
    if (!a || !a.closest('#bandeja') || a.closest('.panel-det') || a.closest('.cmd')) { return; }
    var m = a.getAttribute('href').match(/\/expedientes\/([^/#?]+)$/);
    if (!m) { return; }
    ev.preventDefault();
    abrir(a.getAttribute('href'), decodeURIComponent(m[1]));
  }, true);

  window.SGTD = window.SGTD || {};
  window.SGTD.abrirPanel = abrir;
})();
