package pe.edu.unmsm.sgtd.dominio;

import pe.edu.unmsm.sgtd.estado.EstadoExpediente;
import pe.edu.unmsm.sgtd.estado.EstadoRegistrado;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Contexto del patrón State: guarda su estado actual y le delega cada operación. */
public class Expediente {
    private final String numero;
    private final String asunto;
    private final String interesado;
    private final LocalDate fechaRecepcion;
    private final TipoTramite tipoTramite;
    private final boolean requiereOpinionLegal;
    private Area areaActual;
    private EstadoExpediente estado;
    private final List<Movimiento> historial = new ArrayList<>();
    private final List<Observacion> observaciones = new ArrayList<>();

    public Expediente(String numero, String asunto, String interesado, LocalDate fechaRecepcion,
                      TipoTramite tipoTramite, Area areaActual, boolean requiereOpinionLegal) {
        this.numero = numero; this.asunto = asunto; this.interesado = interesado;
        this.fechaRecepcion = fechaRecepcion; this.tipoTramite = tipoTramite;
        this.areaActual = areaActual; this.requiereOpinionLegal = requiereOpinionLegal;
        this.estado = new EstadoRegistrado();
    }

    // ---- operaciones delegadas al estado (State) ----
    // Cada operación que cambia el expediente deja su Movimiento en el historial (RNF01). Expediente crea sus
    // movimientos porque los contiene por composición (GRASP Creador); si el estado rechaza la operación,
    // se lanza la excepción antes de registrar nada.
    public boolean permiteDerivacion() { return estado.permiteDerivar(); }

    public void derivar(Area destino, String realizadoPor, LocalDateTime fechaHora) {
        ejecutarYRegistrar("Derivación", realizadoPor, fechaHora, () -> estado.derivar(this, destino));
    }
    public void observar(String motivo, String realizadoPor, LocalDateTime fechaHora) {
        ejecutarYRegistrar("Observación: " + motivo, realizadoPor, fechaHora, () -> estado.observar(this, motivo));
    }
    public void subsanar(String descripcion, String realizadoPor, LocalDateTime fechaHora) {
        ejecutarYRegistrar("Subsanación: " + descripcion, realizadoPor, fechaHora, () -> estado.subsanar(this, descripcion));
    }
    public void resolver(String realizadoPor, LocalDateTime fechaHora) {
        ejecutarYRegistrar("Resolución", realizadoPor, fechaHora, () -> estado.resolver(this));
    }

    /** Recepción física del expediente en la ventanilla de su área (extensión IoT): no cambia estado ni área. */
    public void registrarRecepcionFisica(String accion, String dispositivo, LocalDateTime fechaHora) {
        ejecutarYRegistrar(accion, dispositivo, fechaHora, () -> { });
    }

    private void ejecutarYRegistrar(String accion, String realizadoPor, LocalDateTime fechaHora, Runnable operacion) {
        Area origen = areaActual;
        String anterior = estado.getNombre();
        operacion.run();
        historial.add(new Movimiento(fechaHora, accion, anterior, estado.getNombre(), origen, areaActual, realizadoPor));
    }

    // ---- usados por los estados concretos ----
    public void asignarArea(Area area) { this.areaActual = area; }
    public void cambiarEstado(EstadoExpediente nuevo) { this.estado = nuevo; }
    public void agregarObservacion(Observacion o) { observaciones.add(o); }

    // ---- plazos ----
    public LocalDate calcularFechaLimite() { return fechaRecepcion.plusDays(tipoTramite.getPlazoDias()); }
    public long calcularDiasRestantes(LocalDate hoy) { return ChronoUnit.DAYS.between(hoy, calcularFechaLimite()); }

    /** Reconstruye el estado interno al cargar el expediente desde la base de datos. */
    public void restaurar(EstadoExpediente estado, List<Movimiento> movimientos, List<Observacion> observaciones) {
        this.estado = estado;
        this.historial.clear(); this.historial.addAll(movimientos);
        this.observaciones.clear(); this.observaciones.addAll(observaciones);
    }

    /** Copia profunda: el repositorio en memoria entrega copias para poder revertir transacciones. */
    public Expediente copiar() {
        Expediente c = new Expediente(numero, asunto, interesado, fechaRecepcion, tipoTramite, areaActual, requiereOpinionLegal);
        c.estado = estado; // los estados no guardan datos: se comparten
        c.historial.addAll(historial);
        for (Observacion o : observaciones) {
            Observacion n = new Observacion(o.getMotivo(), o.getFecha());
            n.subsanar(o.getSubsanacion());
            c.observaciones.add(n);
        }
        return c;
    }

    public String getNumero() { return numero; }
    public String getAsunto() { return asunto; }
    public String getInteresado() { return interesado; }
    public LocalDate getFechaRecepcion() { return fechaRecepcion; }
    public TipoTramite getTipoTramite() { return tipoTramite; }
    public boolean requiereOpinionLegal() { return requiereOpinionLegal; }
    public Area getAreaActual() { return areaActual; }
    public EstadoExpediente getEstado() { return estado; }
    public List<Movimiento> getHistorial() { return Collections.unmodifiableList(historial); }
    public List<Observacion> getObservaciones() { return Collections.unmodifiableList(observaciones); }
}
