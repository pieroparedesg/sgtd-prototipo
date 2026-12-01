package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name = "observacion")
public class ObservacionEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "expediente_id") private ExpedienteEntity expediente;
    @Column(nullable = false, length = 300) private String motivo;
    @Column(nullable = false) private LocalDate fecha;
    @Column(name = "subsanacion_descripcion", length = 300) private String subsanacionDescripcion;
    @Column(name = "subsanacion_fecha") private LocalDate subsanacionFecha;

    protected ObservacionEntity() { }
    public ObservacionEntity(ExpedienteEntity expediente, String motivo, LocalDate fecha, String subDescripcion, LocalDate subFecha) {
        this.expediente = expediente; this.motivo = motivo; this.fecha = fecha;
        this.subsanacionDescripcion = subDescripcion; this.subsanacionFecha = subFecha;
    }
    public String getMotivo() { return motivo; }
    public LocalDate getFecha() { return fecha; }
    public String getSubsanacionDescripcion() { return subsanacionDescripcion; }
    public LocalDate getSubsanacionFecha() { return subsanacionFecha; }
}
