package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;

@Entity @Table(name = "regla_derivacion")
public class ReglaDerivacionEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "tipo_tramite", nullable = false, length = 120) private String tipoTramite;
    @ManyToOne(optional = false) @JoinColumn(name = "area_origen_id") private AreaEntity areaOrigen;
    @ManyToOne(optional = false) @JoinColumn(name = "area_destino_id") private AreaEntity areaDestino;
    @Column(nullable = false) private int orden;
    @Column(nullable = false) private boolean vigente;
    /** Paso que solo se aplica si la estrategia del trámite lo habilita (p. ej. opinión legal). */
    @Column(nullable = false) private boolean condicionada;
    protected ReglaDerivacionEntity() { }
    public ReglaDerivacionEntity(String tipoTramite, AreaEntity origen, AreaEntity destino, int orden, boolean vigente, boolean condicionada) {
        this.tipoTramite = tipoTramite; this.areaOrigen = origen; this.areaDestino = destino; this.orden = orden;
        this.vigente = vigente; this.condicionada = condicionada;
    }
    public String getTipoTramite() { return tipoTramite; }
    public AreaEntity getAreaOrigen() { return areaOrigen; }
    public AreaEntity getAreaDestino() { return areaDestino; }
    public int getOrden() { return orden; }
    public boolean isVigente() { return vigente; }
    public boolean isCondicionada() { return condicionada; }
}
