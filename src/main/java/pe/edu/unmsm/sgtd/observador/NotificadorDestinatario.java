package pe.edu.unmsm.sgtd.observador;

import pe.edu.unmsm.sgtd.dominio.EventoDerivacion;
import pe.edu.unmsm.sgtd.dominio.Notificacion;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Observador que avisa al funcionario destinatario después de confirmar la derivación.
 * Primero guarda la notificación en la cola como PENDIENTE (así ninguna se pierde, RNF10) y luego hace un
 * único intento de envío con tiempo límite (RNF09). Si el intento falla o no responde a tiempo, la
 * notificación queda pendiente para los reintentos (FA02).
 */
public class NotificadorDestinatario implements ObservadorDerivacion {
    private final CanalNotificacion canal;
    private final ColaNotificaciones cola;
    private final EnvioConLimite envio;
    private final Clock reloj;

    public NotificadorDestinatario(CanalNotificacion canal, ColaNotificaciones cola, EnvioConLimite envio, Clock reloj) {
        this.canal = canal; this.cola = cola; this.envio = envio; this.reloj = reloj;
    }

    @Override
    public void alDerivar(EventoDerivacion ev) {
        Notificacion n = new Notificacion(ev.getAreaDestino().getResponsable(), ev.getExpediente().getNumero(),
                "Se le derivó el expediente " + ev.getExpediente().getNumero() + " (" + ev.getExpediente().getAsunto() + ")",
                LocalDateTime.now(reloj));
        n.registrarIntento();                                // el primer intento ya cuenta al guardarla
        cola.encolar(n);                                     // queda guardada antes de intentar el envío
        if (envio.intentar(() -> canal.enviar(n))) cola.marcarEnviada(n);
        else ev.marcarNotificacionPendiente();              // FA02: sigue PENDIENTE
    }
}
