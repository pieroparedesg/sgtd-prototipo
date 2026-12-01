package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.AlertaPlazo;
import pe.edu.unmsm.sgtd.dominio.Notificacion;
import pe.edu.unmsm.sgtd.observador.CanalNotificacion;
import pe.edu.unmsm.sgtd.observador.ColaNotificaciones;
import java.time.Clock;
import java.time.LocalDateTime;

/** Entrega las alertas de plazo al responsable del área; si el canal falla, la alerta queda en la cola (RNF10). */
public class ServicioNotificaciones {
    private final CanalNotificacion canal;
    private final ColaNotificaciones cola;
    private final Clock reloj;

    public ServicioNotificaciones(CanalNotificacion canal, ColaNotificaciones cola, Clock reloj) {
        this.canal = canal; this.cola = cola; this.reloj = reloj;
    }

    public boolean enviarAlerta(AlertaPlazo alerta) {
        String estado = alerta.diasRestantes() < 0 ? "VENCIDO hace " + (-alerta.diasRestantes()) + " día(s)"
                : "vence en " + alerta.diasRestantes() + " día(s)";
        Notificacion n = new Notificacion(alerta.area().getResponsable(), alerta.numeroExpediente(),
                "Alerta de plazo: el expediente " + alerta.numeroExpediente() + " " + estado, LocalDateTime.now(reloj));
        n.registrarIntento();
        cola.encolar(n);
        boolean ok;
        try { ok = canal.enviar(n); } catch (RuntimeException ex) { ok = false; }
        if (ok) cola.marcarEnviada(n);
        return ok;
    }
}
