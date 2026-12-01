package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "alerta_plazo")
public class AlertaPlazoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "numero_expediente", nullable = false, length = 30) private String numeroExpediente;
    @ManyToOne(optional = false) @JoinColumn(name = "area_id") private AreaEntity area;
    @Column(name = "dias_restantes", nullable = false) private long diasRestantes;
    @Column(name = "fecha_hora", nullable = false) private LocalDateTime fechaHora;

    protected AlertaPlazoEntity() { }
    public AlertaPlazoEntity(String numeroExpediente, AreaEntity area, long diasRestantes, LocalDateTime fechaHora) {
        this.numeroExpediente = numeroExpediente; this.area = area; this.diasRestantes = diasRestantes; this.fechaHora = fechaHora;
    }
    public String getNumeroExpediente() { return numeroExpediente; }
    public AreaEntity getArea() { return area; }
    public long getDiasRestantes() { return diasRestantes; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}
