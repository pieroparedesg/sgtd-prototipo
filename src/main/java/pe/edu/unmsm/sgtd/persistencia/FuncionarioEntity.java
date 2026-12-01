package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;

@Entity @Table(name = "funcionario")
public class FuncionarioEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String nombres;
    @Column(nullable = false, length = 120) private String correo;
    @Column(nullable = false, length = 60) private String rol;
    @ManyToOne(optional = false) @JoinColumn(name = "area_id") private AreaEntity area;
    @Column(nullable = false) private boolean responsable;
    protected FuncionarioEntity() { }
    public FuncionarioEntity(String nombres, String correo, String rol, AreaEntity area, boolean responsable) {
        this.nombres = nombres; this.correo = correo; this.rol = rol; this.area = area; this.responsable = responsable;
    }
    public Long getId() { return id; }
    public String getNombres() { return nombres; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public AreaEntity getArea() { return area; }
    public boolean isResponsable() { return responsable; }
}
