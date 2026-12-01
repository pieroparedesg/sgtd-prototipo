package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.AlertaPlazo;
import pe.edu.unmsm.sgtd.dominio.EstadoEnvio;
import pe.edu.unmsm.sgtd.dominio.Notificacion;
import pe.edu.unmsm.sgtd.observador.CanalNotificacion;
import java.time.Clock;
import java.time.LocalDateTime;

/** Entrega las alertas de plazo al responsable del área a través del canal. */
public class ServicioNotificaciones {
    private final CanalNotificacion canal;
    private final Clock reloj;
    public ServicioNotificaciones(CanalNotificacion canal, Clock reloj) { this.canal = canal; this.reloj = reloj; }

    public boolean enviarAlerta(AlertaPlazo alerta) {
        String estado = alerta.diasRestantes() < 0 ? "VENCIDO hace " + (-alerta.diasRestantes()) + " día(s)"
                : "vence en " + alerta.diasRestantes() + " día(s)";
        Notificacion n = new Notificacion(alerta.area().getResponsable(), alerta.numeroExpediente(),
                "Alerta de plazo: el expediente " + alerta.numeroExpediente() + " " + estado, LocalDateTime.now(reloj));
        n.registrarIntento();
        boolean ok = canal.enviar(n);
        n.setEstadoEnvio(ok ? EstadoEnvio.ENVIADA : EstadoEnvio.FALLIDA);
        return ok;
    }
}
