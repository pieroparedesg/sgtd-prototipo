package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;

@Entity @Table(name = "tipo_tramite")
public class TipoTramiteEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 120) private String nombre;
    @Column(name = "plazo_dias", nullable = false) private int plazoDias;
    protected TipoTramiteEntity() { }
    public TipoTramiteEntity(String nombre, int plazoDias) { this.nombre = nombre; this.plazoDias = plazoDias; }
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public int getPlazoDias() { return plazoDias; }
}
