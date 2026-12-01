package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.servicio.IndicadorPlazos;
import pe.edu.unmsm.sgtd.servicio.ResultadoRecepcion;
import pe.edu.unmsm.sgtd.servicio.ServicioRecepcion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API para el dispositivo IoT (ESP32-CAM). Cada petición lleva el token del dispositivo en la cabecera X-Device-Token. */
@RestController
@RequestMapping("/api/iot")
public class IoTController {
    public record SolicitudRecepcion(String numero, String area, String dispositivo) { }

    private final ServicioRecepcion recepcion;
    private final IndicadorPlazos indicador;
    private final String token;
    private final AuditoriaAccesos auditoria;

    public IoTController(ServicioRecepcion recepcion, IndicadorPlazos indicador, @Value("${sgtd.iot.token}") String token,
                         AuditoriaAccesos auditoria) {
        this.recepcion = recepcion; this.indicador = indicador; this.token = token; this.auditoria = auditoria;
    }

    /** RNF02: un token inválido se rechaza con 401 y queda registrado. */
    private boolean tokenInvalido(String t, String recurso) {
        if (token.equals(t)) return false;
        auditoria.registrarDenegado("dispositivo IoT", recurso, "token inválido");
        return true;
    }

    @PostMapping("/recepcion")
    public ResponseEntity<?> recepcion(@RequestHeader(value = "X-Device-Token", required = false) String t,
                                       @RequestBody SolicitudRecepcion s) {
        if (tokenInvalido(t, "POST /api/iot/recepcion")) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Dispositivo no autorizado");
        ResultadoRecepcion r = recepcion.registrarRecepcion(s.numero(), s.area(), s.dispositivo());
        HttpStatus http = switch (r.estado()) {
            case REGISTRADA -> HttpStatus.OK;
            case NO_ENCONTRADO -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.CONFLICT;
        };
        return ResponseEntity.status(http).body(r);
    }

    @GetMapping("/led")
    public ResponseEntity<?> led(@RequestHeader(value = "X-Device-Token", required = false) String t,
                                 @RequestParam(required = false) String area) {
        if (tokenInvalido(t, "GET /api/iot/led")) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Dispositivo no autorizado");
        return ResponseEntity.ok(indicador.consultar(area));
    }
}
