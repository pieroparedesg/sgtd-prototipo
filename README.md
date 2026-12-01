# SGTD - Prototipo vertical (Caso A, Grupo 6, DSI - FISI UNMSM)

Sistema de Gestión de Trámite Documentario de la Municipalidad Distrital de Los Olivos.
Implementa un único caso de uso: **Derivar expediente y notificar al destinatario**, con los patrones State,
Strategy y Observer (RNF05 y RNF10), más una API IoT de recepción.

Stack: Java 21, Spring Boot 3.3, Spring Data JPA, Thymeleaf, MySQL. Pruebas: JUnit 5 + H2 en memoria.

## Requisitos
- JDK 21
- Maven 3.9+
- MySQL 8 en ejecución (por ejemplo, el de MySQL Workbench)

## Crear la base de datos
Las tablas las crea Hibernate (`ddl-auto=update`). Solo hace falta la base:

```sql
CREATE DATABASE IF NOT EXISTS sgtd CHARACTER SET utf8mb4;
```

(También se crea sola: la URL incluye `createDatabaseIfNotExist=true`.)

## Configuración y ejecución
La contraseña **no** está en el repositorio; se lee de variables de entorno (usuario por defecto: `root`).

```powershell
# Windows (PowerShell)
$env:DB_PASSWORD="tu_clave"
$env:IOT_TOKEN="token_del_dispositivo"   # opcional; ver application.properties
mvn spring-boot:run
```

```bash
# Linux / macOS
export DB_PASSWORD=tu_clave
mvn spring-boot:run
```

Abrir <http://localhost:8080>. En el primer arranque se cargan áreas, tipos de trámite, reglas de derivación y
expedientes de ejemplo.

### Inicio de sesión y usuarios (RF13, RF14)
Los usuarios viven en la tabla `usuario` (`id`, `email` único, `nombre_completo`, `clave_hash` BCrypt, `rol`, `activo`).
Se crean al arrancar si la tabla está vacía:

| Usuario | Contraseña | Rol | Permisos |
|---|---|---|---|
| `rosa@muni-losolivos.example` | `Mesa2026!` | MESA_PARTES | Consulta y deriva |
| `carlos@muni-losolivos.example` | `Area2026!` | AREA | Solo consulta (derivar responde 403) |
| `admin@muni-losolivos.example` | `Admin2026!` | ADMIN | Gestiona usuarios en `/admin/usuarios` (no deriva: 403) |

- `/admin/usuarios` (solo ADMIN, enlace "Usuarios" en la barra): listar, crear (email, nombre, contraseña, rol) y
  activar/desactivar. No hay borrado ni edición; el administrador no puede desactivarse a sí mismo. Un usuario inactivo no inicia sesión.
- **Cambio de rol:** en cada fila hay un selector (MESA_PARTES, AREA, ADMIN) y el botón "Cambiar". Se valida el rol y el administrador
  no puede quitarse a sí mismo el rol ADMIN. El nuevo rol rige desde el siguiente inicio de sesión de esa cuenta.
- Los demás roles reciben 403 en `/admin/**`.
- "Realizado por" del historial usa al funcionario autenticado (por correo en `funcionario`; si no existe, el nombre completo de su cuenta).
- `/api/iot/**` no usa login ni sesión: solo el token `X-Device-Token`.

### Cierre de sesión por inactividad (RNF03)
Se configura en `application.properties` (por defecto 15 minutos):

```properties
sgtd.sesion.inactividad-minutos=15
server.servlet.session.timeout=${sgtd.sesion.inactividad-minutos}m
```

Para cambiarlo basta modificar el valor o arrancar con `--sgtd.sesion.inactividad-minutos=5` (Tomcat trabaja en minutos enteros, mínimo 1).
Al vencer la sesión, cualquier petición redirige a `/login?expirada`, que muestra "Su sesión expiró por inactividad".
Las pruebas usan 1 minuto (`application-test.properties`).

### Escenarios de prueba manual
- Derivar `EXP-2026-0001` (flujo básico, notifica al destinatario).
- "Simular canal NO disponible" y derivar `EXP-2026-0002`: la notificación queda `PENDIENTE`; luego
  "Restablecer canal" y "Reintentar pendientes" (pasa a `ENVIADA`).
- `EXP-2026-0005` (Observado) no permite derivar (`ESTADO_NO_VALIDO`).
- `EXP-2026-0007` (fin de ruta) devuelve `REGLA_NO_DISPONIBLE`.
- Notificaciones y alertas > "Revisar plazos ahora" (`EXP-2026-0004` vence en 2 días).

## Pruebas y cobertura
```bash
mvn test
```
Ejecuta las 87 pruebas (unitarias con repositorios en memoria e integración con H2; no se usa MySQL).
JaCoCo genera el reporte en `target/site/jacoco/index.html` (ábralo en el navegador).
Cobertura de líneas global ~89 %; `ServicioDerivacion` al 100 % de líneas y ramas.

## Estructura de paquetes (`pe.edu.unmsm.sgtd`) y capas

| Paquete | Capa | Contenido |
|---|---|---|
| `web` | Presentación | `ExpedienteController` (HTML/Thymeleaf), `IoTController` (API REST), `ConfiguracionSgtd` (beans), `UsuarioAdminController`, `LoginController`, `SeguridadConfig` y `UsuariosDetailsService` (Spring Security), `Formato` |
| `servicio` | Aplicación | `ServicioDerivacion` (caso de uso), `ServicioNotificaciones`, `ServicioRecepcion`, `ServicioUsuarios`, `TimerScheduler`, `IndicadorPlazos`, resultados y errores |
| `dominio` | Dominio | `Expediente`, `Area`, `Funcionario`, `Movimiento`, `Notificacion`, `ReglaDerivacion`, `Usuario`, `RolUsuario`, etc. |
| `estado` | Patrón State | `EstadoExpediente` y sus estados: Registrado, En trámite, Observado, Resuelto |
| `estrategia` | Patrón Strategy | `EstrategiaDerivacion`: por ruta, licencia, reclamo, acceso a información |
| `observador` | Patrón Observer | `ObservadorDerivacion`: `RegistroHistorial`, `NotificadorDestinatario`, `ColaNotificaciones`, `CanalNotificacion` |
| `repositorio` | Puertos | Interfaces `IRepositorio*` (incluye `IRepositorioUsuarios`) usadas por los servicios |
| `persistencia` | Adaptadores | Entidades JPA, repositorios Spring Data y adaptadores `Repositorio*Jpa`, `DatosIniciales`, `UsuariosIniciales` |
| `infraestructura` | Infraestructura | `CanalSimulado` (canal de notificación simulado) |

En `src/test/java/.../infraestructura` están los dobles de prueba (repositorios y transacción en memoria,
reloj manual y `EscenarioDemo`), que no forman parte de la aplicación.

## Interfaz (rediseño)
Plantillas Thymeleaf en `src/main/resources/templates` (con `fragments/cabecera.html` e `fragments/iconos.html`), estilos en
`static/css/estilo.css`, scripts en `static/js` (`expedientes.js`: búsqueda y filtros; `derivar.js`: modal de confirmación) e imágenes en
`static/img`. `DatosComunesVista` aporta a la cabecera la cuenta autenticada y el número de notificaciones pendientes. Las etiquetas de
rol están en `messages.properties`. El diseño de referencia está en `src/docs/diseno`.

## Alcance
Solo el caso de uso de derivación y la API IoT. Fuera del alcance: recuperar o cambiar contraseñas, editar otros datos de los usuarios, borrar usuarios, y registrar, observar o
resolver expedientes desde la interfaz.
