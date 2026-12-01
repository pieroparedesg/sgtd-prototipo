package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "movimiento")
public class MovimientoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "expediente_id") private ExpedienteEntity expediente;
    @Column(name = "fecha_hora", nullable = false) private LocalDateTime fechaHora;
    @Column(nullable = false, length = 60) private String accion;
    @Column(name = "estado_anterior", length = 20) private String estadoAnterior;
    @Column(name = "estado_nuevo", length = 20) private String estadoNuevo;
    @ManyToOne @JoinColumn(name = "area_origen_id") private AreaEntity areaOrigen;
    @ManyToOne @JoinColumn(name = "area_destino_id") private AreaEntity areaDestino;
    @Column(name = "realizado_por", length = 120) private String realizadoPor;

    protected MovimientoEntity() { }
    public MovimientoEntity(ExpedienteEntity expediente, LocalDateTime fechaHora, String accion, String estadoAnterior,
                            String estadoNuevo, AreaEntity origen, AreaEntity destino, String realizadoPor) {
        this.expediente = expediente; this.fechaHora = fechaHora; this.accion = accion; this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo; this.areaOrigen = origen; this.areaDestino = destino; this.realizadoPor = realizadoPor;
    }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getAccion() { return accion; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public AreaEntity getAreaOrigen() { return areaOrigen; }
    public AreaEntity getAreaDestino() { return areaDestino; }
    public String getRealizadoPor() { return realizadoPor; }
}
