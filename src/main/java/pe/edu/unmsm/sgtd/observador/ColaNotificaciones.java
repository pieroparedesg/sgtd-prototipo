package pe.edu.unmsm.sgtd.observador;

import pe.edu.unmsm.sgtd.dominio.EstadoEnvio;
import pe.edu.unmsm.sgtd.dominio.Notificacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Cola de pendientes (RNF10): hasta 3 reintentos, uno cada 5 minutos. Una notificación que agota sus reintentos
 * pasa a FALLIDA y queda visible en la pantalla de notificaciones para su atención manual; no se borra.
 */
public class ColaNotificaciones {
    public static final int MAX_REINTENTOS = 3;
    public static final Duration INTERVALO = Duration.ofMinutes(5);

    private final IRepositorioNotificaciones repo;
    private final Clock reloj;

    public ColaNotificaciones(IRepositorioNotificaciones repo, Clock reloj) { this.repo = repo; this.reloj = reloj; }

    /** Marca como entregada una notificación que ya estaba guardada en la cola. */
    public void marcarEnviada(Notificacion n) {
        n.setEstadoEnvio(EstadoEnvio.ENVIADA);
        n.setProximoIntento(null);
        repo.guardar(n);
    }

    /** Guarda la notificación como PENDIENTE; si el primer intento falla, el reintento toca a los 5 minutos. */
    public void encolar(Notificacion n) {
        n.setEstadoEnvio(EstadoEnvio.PENDIENTE);
        n.setProximoIntento(LocalDateTime.now(reloj).plus(INTERVALO));
        repo.guardar(n);
    }

    /** Reintenta las notificaciones pendientes cuyo momento ya llegó. Devuelve cuántas se entregaron. */
    public int procesarPendientes(CanalNotificacion canal) {
        int entregadas = 0;
        LocalDateTime ahora = LocalDateTime.now(reloj);
        for (Notificacion n : repo.pendientes()) {
            if (n.getProximoIntento() != null && n.getProximoIntento().isAfter(ahora)) continue;
            n.registrarIntento(); n.registrarReintento();
            boolean ok;
            try { ok = canal.enviar(n); } catch (RuntimeException ex) { ok = false; }
            if (ok) { n.setEstadoEnvio(EstadoEnvio.ENVIADA); n.setProximoIntento(null); entregadas++; }
            else if (n.getReintentos() >= MAX_REINTENTOS) { n.setEstadoEnvio(EstadoEnvio.FALLIDA); n.setProximoIntento(null); }
            else { n.setProximoIntento(ahora.plus(INTERVALO)); }
            repo.guardar(n);
        }
        return entregadas;
    }
}
