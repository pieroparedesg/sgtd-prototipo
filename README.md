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

### Inicio de sesión (RF13, usuarios de demostración)
| Usuario | Contraseña | Rol | Permisos |
|---|---|---|---|
| `rosa@muni-losolivos.example` | `Mesa2026!` | MESA_PARTES | Consulta y deriva |
| `carlos@muni-losolivos.example` | `Area2026!` | AREA | Solo consulta (derivar responde 403) |

Las contraseñas se guardan como hash BCrypt (`SeguridadConfig`). El campo "Realizado por" del historial usa al
funcionario autenticado (se busca por correo en la tabla `funcionario`). `/api/iot/**` no usa login: solo el token `X-Device-Token`.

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
Ejecuta las 71 pruebas (unitarias con repositorios en memoria e integración con H2; no se usa MySQL).
JaCoCo genera el reporte en `target/site/jacoco/index.html` (ábralo en el navegador).
Cobertura de líneas global ~89 %; `ServicioDerivacion` al 100 % de líneas y ramas.

## Estructura de paquetes (`pe.edu.unmsm.sgtd`) y capas

| Paquete | Capa | Contenido |
|---|---|---|
| `web` | Presentación | `ExpedienteController` (HTML/Thymeleaf), `IoTController` (API REST), `ConfiguracionSgtd` (beans), `SeguridadConfig` (Spring Security), `Formato` |
| `servicio` | Aplicación | `ServicioDerivacion` (caso de uso), `ServicioNotificaciones`, `ServicioRecepcion`, `TimerScheduler`, `IndicadorPlazos`, resultados y errores |
| `dominio` | Dominio | `Expediente`, `Area`, `Funcionario`, `Movimiento`, `Notificacion`, `ReglaDerivacion`, etc. |
| `estado` | Patrón State | `EstadoExpediente` y sus estados: Registrado, En trámite, Observado, Resuelto |
| `estrategia` | Patrón Strategy | `EstrategiaDerivacion`: por ruta, licencia, reclamo, acceso a información |
| `observador` | Patrón Observer | `ObservadorDerivacion`: `RegistroHistorial`, `NotificadorDestinatario`, `ColaNotificaciones`, `CanalNotificacion` |
| `repositorio` | Puertos | Interfaces `IRepositorio*` usadas por los servicios |
| `persistencia` | Adaptadores | Entidades JPA, repositorios Spring Data y adaptadores `Repositorio*Jpa`, `DatosIniciales` |
| `infraestructura` | Infraestructura | `CanalSimulado` (canal de notificación simulado) |

En `src/test/java/.../infraestructura` están los dobles de prueba (repositorios y transacción en memoria,
reloj manual y `EscenarioDemo`), que no forman parte de la aplicación.

## Alcance
Solo el caso de uso de derivación y la API IoT. Fuera del alcance: gestión de usuarios (solo hay dos de demostración), y registrar, observar o
resolver expedientes desde la interfaz.
