package pe.edu.unmsm.sgtd.observador;

import pe.edu.unmsm.sgtd.dominio.EstadoEnvio;
import pe.edu.unmsm.sgtd.dominio.EventoDerivacion;
import pe.edu.unmsm.sgtd.dominio.Notificacion;
import java.time.Clock;
import java.time.LocalDateTime;

/** Se ejecuta después de confirmar la transacción: un solo intento; si falla, va a la cola (FA02). */
public class NotificadorDestinatario implements ObservadorDerivacion {
    private final CanalNotificacion canal;
    private final ColaNotificaciones cola;
    private final Clock reloj;

    public NotificadorDestinatario(CanalNotificacion canal, ColaNotificaciones cola, Clock reloj) {
        this.canal = canal; this.cola = cola; this.reloj = reloj;
    }
    @Override public Momento momento() { return Momento.DESPUES_DE_CONFIRMAR; }

    @Override
    public void alDerivar(EventoDerivacion ev) {
        Notificacion n = new Notificacion(ev.getAreaDestino().getResponsable(), ev.getExpediente().getNumero(),
                "Se le derivó el expediente " + ev.getExpediente().getNumero() + " (" + ev.getExpediente().getAsunto() + ")",
                LocalDateTime.now(reloj));                                   // crearNotificacion()
        n.registrarIntento();
        boolean enviada;
        try { enviada = canal.enviar(n); } catch (RuntimeException ex) { enviada = false; }
        if (enviada) {
            n.setEstadoEnvio(EstadoEnvio.ENVIADA);
            cola.registrarEnviada(n);
        } else {
            cola.encolar(n);                                                 // FA02: PENDIENTE
            ev.marcarNotificacionPendiente();
        }
    }
}
