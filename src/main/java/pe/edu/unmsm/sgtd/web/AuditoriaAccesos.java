package pe.edu.unmsm.sgtd.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * RNF02: deja constancia de cada intento de operación no autorizada (quién, qué recurso y por qué),
 * en el registro "sgtd.auditoria" de la aplicación.
 */
@Component
public class AuditoriaAccesos {
    private static final Logger REGISTRO = LoggerFactory.getLogger("sgtd.auditoria");

    public void registrarDenegado(String usuario, String recurso, String motivo) {
        REGISTRO.warn("ACCESO_DENEGADO usuario={} recurso={} motivo={}", usuario, recurso, motivo);
    }
}
