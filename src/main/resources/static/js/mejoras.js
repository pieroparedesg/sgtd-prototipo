/* Mejoras de experiencia comunes a todas las pantallas. Solo presentación: no cambia datos, rutas ni formularios.
   - Toast breve para los avisos de éxito (además del aviso fijo).
   - Botón "Volver arriba" en páginas largas.
   - Copiar al portapapeles ([data-copiar]).
   - Fechas relativas ("hace 2 h") con la fecha exacta en title ([data-relativo]).
   - Cuenta regresiva hasta el próximo reintento ([data-cuenta-atras]).
   - Filtro por chips sobre una tabla ([data-filtro-tabla]) y buscador de tabla ([data-buscar-tabla]).
   - Confirmación antes de enviar formularios sensibles (form[data-confirmar]).
   - Mostrar/ocultar contraseña, aviso de Bloq Mayús e indicador de fortaleza.
   - Estado de carga en botones de envío (form[data-cargando]). */
(function () {
  'use strict';
  var reducido = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  function todos(sel, raiz) { return Array.prototype.slice.call((raiz || document).querySelectorAll(sel)); }

  // ---------- Toasts ----------
  var zona = null;
  function toast(mensaje, tipo, ms) {
    if (!zona) {
      zona = document.createElement('div');
      zona.className = 'toasts';
      zona.setAttribute('aria-hidden', 'true');      // el aviso fijo o la región de estado ya lo anuncian
      document.body.appendChild(zona);
    }
    var t = document.createElement('div');
    t.className = 'toast toast-' + (tipo || 'ok');
    var txt = document.createElement('span');
    txt.className = 'toast-txt';
    txt.textContent = mensaje;
    var x = document.createElement('button');
    x.type = 'button'; x.className = 'toast-x'; x.tabIndex = -1; x.textContent = '×';
    var barra = document.createElement('span');
    barra.className = 'toast-tiempo';
    t.appendChild(txt); t.appendChild(x); t.appendChild(barra);
    zona.appendChild(t);
    var duracion = ms || 5000, restante = duracion, inicio = Date.now(), temporizador = null;
    barra.style.animationDuration = duracion + 'ms';
    function quitar() {
      window.clearTimeout(temporizador);
      t.classList.add('saliendo');
      window.setTimeout(function () { if (t.parentNode) { t.parentNode.removeChild(t); } }, reducido ? 0 : 250);
    }
    function correr() { inicio = Date.now(); temporizador = window.setTimeout(quitar, restante); }
    t.addEventListener('mouseenter', function () { window.clearTimeout(temporizador); restante -= Date.now() - inicio; t.classList.add('pausado'); });
    t.addEventListener('mouseleave', function () { t.classList.remove('pausado'); correr(); });
    x.addEventListener('click', quitar);
    correr();
    return t;
  }
  window.SGTD = window.SGTD || {};
  window.SGTD.toast = toast;

  // ---------- Fechas relativas ----------
  var MESES = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre'];
  function leerFecha(iso) {
    var m = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::(\d{2}))?/.exec(iso || '');
    if (!m) { return null; }
    return new Date(+m[1], +m[2] - 1, +m[3], +m[4], +m[5], +(m[6] || 0));
  }
  function exacta(d) {
    var h = d.getHours(), min = d.getMinutes();
    return d.getDate() + ' de ' + MESES[d.getMonth()] + ' de ' + d.getFullYear() + ', ' + (h < 10 ? '0' : '') + h + ':' + (min < 10 ? '0' : '') + min;
  }
  function relativa(d) {
    var s = Math.round((Date.now() - d.getTime()) / 1000);
    var futuro = s < 0; s = Math.abs(s);
    var t;
    if (s < 45) { return futuro ? 'en unos segundos' : 'hace un momento'; }
    if (s < 3600) { t = Math.round(s / 60); t = t + ' min'; }
    else if (s < 86400) { t = Math.round(s / 3600); t = t + (t === 1 ? ' hora' : ' horas'); }
    else if (s < 86400 * 30) { t = Math.round(s / 86400); if (!futuro && t === 1) { return 'ayer'; } t = t + (t === 1 ? ' día' : ' días'); }
    else { return ''; }
    return (futuro ? 'en ' : 'hace ') + t;
  }
  function pintarRelativas() {
    todos('[data-relativo]').forEach(function (el) {
      var d = leerFecha(el.getAttribute('data-relativo'));
      if (!d) { return; }
      el.setAttribute('title', exacta(d));
      var r = el.nextElementSibling && el.nextElementSibling.classList.contains('relativo') ? el.nextElementSibling : null;
      if (!r) {
        r = document.createElement('span');
        r.className = 'relativo';
        el.parentNode.insertBefore(r, el.nextSibling);
      }
      var txt = relativa(d);
      r.textContent = txt ? (el.closest('td') ? txt : ' · ' + txt) : '';
    });
  }

  // ---------- Cuenta regresiva del próximo reintento ----------
  function pintarCuentas() {
    todos('[data-cuenta-atras]').forEach(function (el) {
      var d = leerFecha(el.getAttribute('data-cuenta-atras'));
      if (!d) { return; }
      var s = Math.round((d.getTime() - Date.now()) / 1000);
      if (s <= 0) { el.textContent = 'Reintento en curso; actualice la página para ver el resultado.'; el.classList.add('vencida'); return; }
      var m = Math.floor(s / 60), r = s % 60;
      el.textContent = 'Reintento en ' + (m ? m + ' min ' : '') + (r < 10 && m ? '0' : '') + r + ' s';
    });
  }

  // ---------- Copiar ----------
  function copiar(texto) {
    if (navigator.clipboard && window.isSecureContext) { return navigator.clipboard.writeText(texto); }
    return new Promise(function (ok, mal) {
      var a = document.createElement('textarea');
      a.value = texto; a.setAttribute('readonly', ''); a.style.position = 'fixed'; a.style.opacity = '0';
      document.body.appendChild(a); a.select();
      try { document.execCommand('copy') ? ok() : mal(); } catch (e) { mal(e); }
      document.body.removeChild(a);
    });
  }
  function activarCopiar() {
    todos('[data-copiar]').forEach(function (b) {
      b.addEventListener('click', function () {
        var valor = b.getAttribute('data-copiar');
        var aviso = b.querySelector('.copiar-txt');
        copiar(valor).then(function () {
          b.classList.add('copiado');
          if (aviso) { aviso.textContent = 'Copiado'; }
          toast(valor + ' copiado al portapapeles', 'info', 2500);
          window.setTimeout(function () { b.classList.remove('copiado'); if (aviso) { aviso.textContent = ''; } }, 2000);
        }, function () { if (aviso) { aviso.textContent = 'No se pudo copiar'; } });
      });
    });
  }

  // ---------- Volver arriba ----------
  function activarArriba() {
    var b = document.createElement('button');
    b.type = 'button';
    b.className = 'arriba';
    b.hidden = true;
    b.setAttribute('aria-label', 'Volver al inicio de la página');
    b.setAttribute('data-tip', 'Volver arriba');
    b.innerHTML = '<svg class="ico" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="square" aria-hidden="true"><path d="M6 15l6-6 6 6"/></svg>';
    document.body.appendChild(b);
    var visible = false;
    function revisar() {
      var debe = window.scrollY > 480;
      if (debe !== visible) { visible = debe; b.hidden = !debe; }
    }
    window.addEventListener('scroll', revisar, { passive: true });
    b.addEventListener('click', function () {
      window.scrollTo({ top: 0, behavior: reducido ? 'auto' : 'smooth' });
      var h1 = document.querySelector('h1');
      if (h1) { h1.setAttribute('tabindex', '-1'); h1.focus({ preventScroll: true }); }
    });
    revisar();
  }

  // ---------- Filtro por chips sobre una tabla ----------
  function activarChips() {
    todos('[data-filtro-tabla]').forEach(function (grupo) {
      var tabla = document.getElementById(grupo.getAttribute('data-filtro-tabla'));
      if (!tabla) { return; }
      var chips = todos('.chip', grupo);
      var estado = grupo.querySelector('[data-filtro-estado]');
      var vacio = grupo.parentNode.querySelector('[data-filtro-vacio]');
      var filas = todos('tbody tr', tabla);
      chips.forEach(function (c) {
        c.addEventListener('click', function () {
          var v = c.getAttribute('data-valor');
          var n = 0;
          chips.forEach(function (o) { o.setAttribute('aria-pressed', o === c ? 'true' : 'false'); });
          filas.forEach(function (f) { var ok = !v || f.getAttribute('data-filtro') === v; f.hidden = !ok; if (ok) { n++; } });
          if (vacio) { vacio.hidden = n !== 0; }
          if (estado) { estado.textContent = 'Mostrando ' + n + ' de ' + filas.length + ' notificaciones'; }
        });
      });
    });
  }

  // ---------- Buscador de una tabla ----------
  function activarBuscadores() {
    todos('[data-buscar-tabla]').forEach(function (input) {
      var tabla = document.getElementById(input.getAttribute('data-buscar-tabla'));
      if (!tabla) { return; }
      var seccion = tabla.closest('section') || document;
      var conteo = seccion.querySelector('[data-buscar-conteo]');
      var vacio = seccion.querySelector('[data-buscar-vacio]');
      var filas = todos('tbody tr', tabla);
      function filtrar() {
        var t = input.value.trim().toLowerCase();
        var n = 0;
        filas.forEach(function (f) {
          var ok = !t || f.textContent.toLowerCase().indexOf(t) >= 0;
          f.hidden = !ok; if (ok) { n++; }
        });
        if (conteo) { conteo.textContent = t ? n + ' de ' + filas.length + ' cuentas' : filas.length + ' cuentas'; }
        if (vacio) { vacio.hidden = n !== 0; }
      }
      input.addEventListener('input', filtrar);
      input.addEventListener('keydown', function (ev) { if (ev.key === 'Escape' && input.value) { ev.preventDefault(); input.value = ''; filtrar(); } });
    });
  }

  // ---------- Confirmación antes de enviar ----------
  var dlgConfirmar = null;
  function pedirConfirmacion(titulo, detalle, textoBoton, alConfirmar) {
    if (!dlgConfirmar) {
      dlgConfirmar = document.createElement('dialog');
      dlgConfirmar.className = 'modal modal-confirmar';
      dlgConfirmar.setAttribute('aria-labelledby', 'confirmar-t');
      dlgConfirmar.setAttribute('aria-describedby', 'confirmar-d');
      dlgConfirmar.innerHTML = '<h2 id="confirmar-t"></h2><p id="confirmar-d"></p><div class="acciones">' +
        '<button type="button" class="btn btn-sec" data-accion="cancelar">Cancelar</button>' +
        '<button type="button" class="btn btn-peligro" data-accion="confirmar"></button></div>';
      document.body.appendChild(dlgConfirmar);
      dlgConfirmar.addEventListener('click', function (ev) { if (ev.target === dlgConfirmar) { dlgConfirmar.close(); } });
      dlgConfirmar.querySelector('[data-accion="cancelar"]').addEventListener('click', function () { dlgConfirmar.close(); });
    }
    dlgConfirmar.querySelector('#confirmar-t').textContent = titulo;
    dlgConfirmar.querySelector('#confirmar-d').textContent = detalle || '';
    var ok = dlgConfirmar.querySelector('[data-accion="confirmar"]');
    var nuevo = ok.cloneNode(false);
    nuevo.textContent = textoBoton;
    ok.parentNode.replaceChild(nuevo, ok);
    nuevo.addEventListener('click', function () { dlgConfirmar.close(); alConfirmar(); });
    dlgConfirmar.showModal();
    dlgConfirmar.querySelector('[data-accion="cancelar"]').focus();   // la opción segura primero
  }
  function activarConfirmaciones() {
    todos('form[data-confirmar]').forEach(function (form) {
      var confirmado = false;
      form.addEventListener('submit', function (ev) {
        if (confirmado || typeof HTMLDialogElement === 'undefined') { return; }
        ev.preventDefault();
        var boton = form.querySelector('button[type="submit"]');
        pedirConfirmacion(form.getAttribute('data-confirmar'), form.getAttribute('data-confirmar-detalle'),
          boton ? boton.textContent.trim() : 'Confirmar', function () {
            confirmado = true;
            if (typeof form.requestSubmit === 'function') { form.requestSubmit(); } else { form.submit(); }
          });
      });
    });
  }

  // ---------- Contraseñas ----------
  function activarClaves() {
    todos('[data-ver-clave]').forEach(function (b) {
      var input = document.getElementById(b.getAttribute('data-ver-clave'));
      if (!input) { return; }
      b.addEventListener('click', function () {
        var ver = input.type === 'password';
        input.type = ver ? 'text' : 'password';
        b.setAttribute('aria-pressed', ver ? 'true' : 'false');
        b.setAttribute('aria-label', ver ? 'Ocultar contraseña' : 'Mostrar contraseña');
        b.textContent = ver ? 'Ocultar' : 'Mostrar';
        input.focus();
      });
    });
    todos('[data-bloq-mayus]').forEach(function (input) {
      var aviso = document.getElementById(input.getAttribute('data-bloq-mayus'));
      if (!aviso) { return; }
      function revisar(ev) {
        if (!ev.getModifierState) { return; }
        var on = ev.getModifierState('CapsLock');
        aviso.textContent = on ? 'Bloq Mayús está activado.' : '';
        aviso.classList.toggle('activo', on);
      }
      input.addEventListener('keydown', revisar);
      input.addEventListener('keyup', revisar);
      input.addEventListener('blur', function () { aviso.textContent = ''; aviso.classList.remove('activo'); });
    });
    todos('[data-fuerza]').forEach(function (input) {
      var caja = document.getElementById(input.getAttribute('data-fuerza'));
      if (!caja) { return; }
      var txt = caja.querySelector('.fuerza-txt');
      var inicial = txt.textContent;
      var NIVELES = ['Muy débil', 'Muy débil', 'Débil', 'Aceptable', 'Fuerte', 'Muy fuerte'];
      input.addEventListener('input', function () {
        var v = input.value, p = 0;
        if (!v) { caja.className = 'fuerza'; txt.textContent = inicial; return; }
        if (v.length >= 8) { p++; }
        if (v.length >= 12) { p++; }
        if (/[a-z]/.test(v) && /[A-Z]/.test(v)) { p++; }
        if (/\d/.test(v)) { p++; }
        if (/[^A-Za-z0-9]/.test(v)) { p++; }
        var faltan = [];
        if (v.length < 8) { faltan.push('8 caracteres'); }
        if (!(/[a-z]/.test(v) && /[A-Z]/.test(v))) { faltan.push('mayúsculas y minúsculas'); }
        if (!/\d/.test(v)) { faltan.push('un número'); }
        if (!/[^A-Za-z0-9]/.test(v)) { faltan.push('un símbolo'); }
        caja.className = 'fuerza nivel-' + p;
        txt.textContent = 'Fortaleza: ' + NIVELES[p] + (faltan.length ? '. Sugerencia: agregue ' + faltan.join(', ') + '.' : '.');
      });
    });
  }

  // ---------- Estado de carga en envíos ----------
  function activarCargando() {
    todos('form[data-cargando]').forEach(function (form) {
      form.addEventListener('submit', function (ev) {
        window.setTimeout(function () {
          if (ev.defaultPrevented) { return; }
          var b = form.querySelector('button[type="submit"]');
          if (!b) { return; }
          b.disabled = true;
          b.classList.add('cargando');
          b.setAttribute('aria-busy', 'true');
          var t = b.querySelector('.btn-txt');
          if (t) { t.textContent = form.getAttribute('data-cargando'); }
        }, 0);
      });
    });
  }

  function iniciar() {
    // Toast para el aviso de éxito del servidor (el aviso fijo se mantiene para quien lo necesite leer con calma)
    todos('.aviso-ok:not([hidden])').forEach(function (a) {
      var texto = (a.textContent || '').replace('×', '').trim();
      if (texto) { window.setTimeout(function () { toast(texto, 'ok', 6000); }, 300); }
    });
    pintarRelativas(); pintarCuentas();
    window.setInterval(pintarRelativas, 30000);
    if (document.querySelector('[data-cuenta-atras]')) { window.setInterval(pintarCuentas, 1000); }
    activarCopiar(); activarArriba(); activarChips(); activarBuscadores();
    activarConfirmaciones(); activarClaves(); activarCargando();
  }
  if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', iniciar); } else { iniciar(); }
})();
