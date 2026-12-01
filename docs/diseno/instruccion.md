# Rediseño de interfaz del SGTD (solo presentación)

Quiero que la interfaz web quede **igual al diseño aprobado** que está en `disenio-referencia/` (5 archivos `.dc.html`: Main = login, Expedientes, Detalle, Notificaciones, Usuarios). Ábrelos y léelos como especificación: contienen el HTML, los estilos en línea, los SVG de los iconos y el comportamiento esperado. Los datos que aparecen ahí son de ejemplo; usa siempre los datos reales del modelo.

## Alcance
- SÍ: plantillas Thymeleaf (`src/main/resources/templates`), `static/css/estilo.css`, JS estático nuevo en `static/js/`, imágenes en `static/img/`.
- NO: dominio, servicios, repositorios, patrones State/Strategy/Observer, seguridad, rutas ni reglas de negocio. No cambies nombres de campos, `th:action`, `name` de inputs ni tokens CSRF de los formularios existentes.
- Si algo del diseño solo se puede lograr tocando lógica, NO lo hagas: déjalo fuera y lo reportas al final.
- Los 87 tests deben seguir en verde. Si algún test depende de un texto del HTML que cambió, ajusta solo ese texto en el test.
- Trabaja en una rama nueva `ui-rediseno`.

## Recursos
Copia `recursos-img/*` a `src/main/resources/static/img/` (logo horizontal, escudo, foto de la sede, `avatar-mujer.svg`, `avatar-hombre.svg`). Usa `th:src="@{/img/...}"`.

## Sistema de diseño
- Colores: azul `#0B4F9F`, azul oscuro `#0A4285`, naranja `#EE7621` (solo acentos), fondo de página `#F4F6F9`, tarjetas `#FFFFFF`, franja de título `#E8F0FA` con borde `#C3D3E8`, bordes `#D5DCE6`, texto `#1E293B`, texto secundario `#475569`. Texto naranja sobre blanco: `#B45309`.
- Estados (fondo, texto, punto, borde): Registrado `#EEF1F5/#1E293B/#64748B/#CBD5E1`; En trámite `#E3EEFB/#0A3D80/#0B4F9F/#B7CDEC`; Observado y PENDIENTE `#FFF1D6/#6B3300/#D97706/#EFC77A`; Resuelto, ENVIADA y Activo `#DDF3E4/#0F5132/#1E9E57/#A6D9B9`; Inactivo `#EEF1F5/#334155/#94A3B8/#CBD5E1`.
- Tipografías (Google Fonts): Bricolage Grotesque 600/800 para títulos y la clase `.t`; Nunito 400/600/700/800 para el cuerpo. Números con `font-variant-numeric: tabular-nums`.
- Esquinas: `border-radius: 2px` en todo (botones, campos, tarjetas, badges, chips, avatares). Prohibidos círculos y píldoras.
- Iconos: copia los SVG exactos del diseño (trazo 1.75, `stroke-linecap: square`, `stroke-linejoin: miter`, relleno suave) a un fragmento Thymeleaf reutilizable (por ejemplo `fragments/iconos.html`). No uses librerías de iconos.
- Foco visible: `outline: 3px solid #F59E0B`. Transiciones cortas de color y borde (.15 s) y `@media (prefers-reduced-motion: reduce)` que las anule. Sin animaciones en bucle.
- Ningún pie de página en ninguna pantalla.

## Estructura común (todas menos el login)
Fragmento de cabecera: logo horizontal 64 px, separador, "Sistema de Trámite Documentario" en una sola línea (Bricolage 30 px, 800), a la derecha el chip del usuario (avatar 40 px + nombre + rol) y el botón Salir (el logout existente). Debajo, la barra azul con pestañas: Expedientes, Notificaciones y, solo para ADMIN, Usuarios; pestaña activa con borde inferior naranja de 4 px. Luego la franja de título (eyebrow naranja en mayúsculas, título de 46 px, subtítulo y, a la derecha, estadísticas y acciones), y después el contenido.
- Avatar: `avatar-mujer.svg` o `avatar-hombre.svg`. El modelo no tiene sexo, así que usa una regla simple solo en la plantilla: si el primer nombre termina en "a" → mujer; si no → hombre. Déjala en un único lugar para poder cambiarla.
- Contador naranja en la pestaña Notificaciones: úsalo solo si ya tienes el dato en el modelo de cada vista; si hace falta un `@ControllerAdvice` de solo lectura para obtenerlo, créalo y repórtalo.

## Pantallas
1. **Login**: mitad izquierda con la foto de la sede (cubre todo el alto) y degradado azul arriba; sobre el cielo, "MUNICIPALIDAD DISTRITAL DE LOS OLIVOS" (17 px), el título en blanco y una línea de descripción. Mitad derecha con tarjeta (borde superior naranja), escudo, formulario existente y las 3 ventajas debajo. Conserva el aviso "Su sesión expiró por inactividad" con la condición que ya usa el login.
2. **Expedientes**: 4 tarjetas de estado (número grande, nombre, frase corta, barra de proporción, borde superior del color del estado) que funcionan como filtro al hacer clic; barra de búsqueda por N.º o trámite, filtro por área y por estado, botón Limpiar y contador "Mostrando X de N". Implementa búsqueda y filtros en JS del lado del cliente (`static/js/expedientes.js`) sobre la tabla ya renderizada, sin cambiar el controlador. Aviso de plazo, badge "Vence en N días" y campana en la fila solo si el modelo ya trae esos datos.
3. **Detalle**: franja con número, estado y datos clave; tarjeta de datos, tarjeta "Derivar expediente" y línea de tiempo del historial. Al pulsar Derivar, mostrar un modal de confirmación (`<dialog>` o equivalente accesible, con Cancelar y Confirmar); al confirmar se envía el formulario existente sin cambios. El área sigue decidiéndola la Strategy: no añadas selector.
4. **Notificaciones**: cola y alertas de plazo lado a lado; botones "Reintentar pendientes" (desactivado si no hay pendientes) y "Revisar plazos" con las acciones existentes. Muestra los mensajes de resultado existentes con el estilo de aviso del diseño.
5. **Usuarios**: formulario "Nuevo usuario" en una fila, tabla con selector de rol + botón Aplicar y botón Activar/Desactivar, y avisos de éxito y de error con el estilo del diseño. Mantén los endpoints y validaciones actuales.
6. **403 y errores**: aplícales la misma cabecera, tipografía y colores.

## Accesibilidad
Etiquetas `label` asociadas, `aria-label` en iconos sin texto, `role="status"` y `role="alert"` en avisos, contraste AA, tablas con `<th scope="col">`, modal con foco atrapado y cierre con Esc.

## Al terminar
1. Ejecuta `mvn test` y dime el total de tests y la cobertura JaCoCo.
2. Arranca la aplicación (con `DB_PASSWORD`) y confirma que cada pantalla carga con las 3 cuentas.
3. Lista los archivos creados y modificados, lo que quedó fuera por requerir cambios de lógica y los puntos donde el resultado difiere del diseño.
4. Haz commit en la rama con un mensaje claro.
