package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.infraestructura.CanalSimulado;
import pe.edu.unmsm.sgtd.observador.ColaNotificaciones;
import pe.edu.unmsm.sgtd.servicio.TimerScheduler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Ejecución programada, sin intervención de un usuario:
 * - Control de plazos (PN4, RF10): revisa los vencimientos según sgtd.plazos.cron (por defecto, cada hora en día hábil).
 * - Cola de pendientes (RNF10): cada minuto procesa las notificaciones cuyo reintento ya llegó (cada 5 minutos).
 * Los botones "Revisar plazos ahora" y "Reintentar pendientes" de la pantalla de notificaciones siguen disponibles
 * para la demostración. Las pruebas desactivan esta programación (sgtd.programacion.activa=false) y controlan el reloj.
 */
@Component
@ConditionalOnProperty(name = "sgtd.programacion.activa", havingValue = "true", matchIfMissing = true)
public class TareasProgramadas {
    private final TimerScheduler timer;
    private final ColaNotificaciones cola;
    private final CanalSimulado canal;

    public TareasProgramadas(TimerScheduler timer, ColaNotificaciones cola, CanalSimulado canal) {
        this.timer = timer; this.cola = cola; this.canal = canal;
    }

    @Scheduled(cron = "${sgtd.plazos.cron:0 0 8-18 * * MON-FRI}", zone = "America/Lima")
    public void revisarPlazos() { timer.verificarPlazos(); }

    @Scheduled(fixedDelayString = "${sgtd.cola.revision-ms:60000}", initialDelayString = "${sgtd.cola.revision-ms:60000}")
    public void reintentarPendientes() { cola.procesarPendientes(canal); }
}
