package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;

@Entity @Table(name = "area")
public class AreaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 100) private String nombre;
    protected AreaEntity() { }
    public AreaEntity(String nombre) { this.nombre = nombre; }
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}
