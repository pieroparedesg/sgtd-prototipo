package pe.edu.unmsm.sgtd.dominio;

import java.time.LocalDateTime;

/** Evento que el sujeto (ServicioDerivacion) comunica a sus observadores. */
public class EventoDerivacion {
    private final Expediente expediente;
    private final Area areaOrigen;
    private final Area areaDestino;
    private final String estadoAnterior;
    private final String estadoNuevo;
    private final Funcionario realizadoPor;
    private final LocalDateTime fechaHora;
    private boolean notificacionPendiente;

    public EventoDerivacion(Expediente expediente, Area areaOrigen, Area areaDestino, String estadoAnterior,
                            String estadoNuevo, Funcionario realizadoPor, LocalDateTime fechaHora) {
        this.expediente = expediente; this.areaOrigen = areaOrigen; this.areaDestino = areaDestino;
        this.estadoAnterior = estadoAnterior; this.estadoNuevo = estadoNuevo;
        this.realizadoPor = realizadoPor; this.fechaHora = fechaHora;
    }
    public Expediente getExpediente() { return expediente; }
    public Area getAreaOrigen() { return areaOrigen; }
    public Area getAreaDestino() { return areaDestino; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public Funcionario getRealizadoPor() { return realizadoPor; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public boolean isNotificacionPendiente() { return notificacionPendiente; }
    public void marcarNotificacionPendiente() { this.notificacionPendiente = true; }
}
