package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "expediente")
public class ExpedienteEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String numero;
    @Column(nullable = false, length = 200) private String asunto;
    @Column(nullable = false, length = 120) private String interesado;
    @Column(name = "fecha_recepcion", nullable = false) private LocalDate fechaRecepcion;
    @ManyToOne(optional = false) @JoinColumn(name = "tipo_tramite_id") private TipoTramiteEntity tipoTramite;
    @ManyToOne(optional = false) @JoinColumn(name = "area_actual_id") private AreaEntity areaActual;
    @Column(nullable = false, length = 20) private String estado;
    @Column(name = "requiere_opinion_legal", nullable = false) private boolean requiereOpinionLegal;
    @OneToMany(mappedBy = "expediente", cascade = CascadeType.ALL, orphanRemoval = true) @OrderBy("id ASC")
    private List<MovimientoEntity> movimientos = new ArrayList<>();
    @OneToMany(mappedBy = "expediente", cascade = CascadeType.ALL, orphanRemoval = true) @OrderBy("id ASC")
    private List<ObservacionEntity> observaciones = new ArrayList<>();

    protected ExpedienteEntity() { }
    public ExpedienteEntity(String numero) { this.numero = numero; }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public String getAsunto() { return asunto; }
    public void setAsunto(String v) { this.asunto = v; }
    public String getInteresado() { return interesado; }
    public void setInteresado(String v) { this.interesado = v; }
    public LocalDate getFechaRecepcion() { return fechaRecepcion; }
    public void setFechaRecepcion(LocalDate v) { this.fechaRecepcion = v; }
    public TipoTramiteEntity getTipoTramite() { return tipoTramite; }
    public void setTipoTramite(TipoTramiteEntity v) { this.tipoTramite = v; }
    public AreaEntity getAreaActual() { return areaActual; }
    public void setAreaActual(AreaEntity v) { this.areaActual = v; }
    public String getEstado() { return estado; }
    public void setEstado(String v) { this.estado = v; }
    public boolean isRequiereOpinionLegal() { return requiereOpinionLegal; }
    public void setRequiereOpinionLegal(boolean v) { this.requiereOpinionLegal = v; }
    public List<MovimientoEntity> getMovimientos() { return movimientos; }
    public List<ObservacionEntity> getObservaciones() { return observaciones; }
}
