package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.RolUsuario;
import jakarta.persistence.*;

@Entity @Table(name = "usuario")
public class UsuarioEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 120) private String email;
    @Column(name = "nombre_completo", nullable = false, length = 120) private String nombreCompleto;
    @Column(name = "clave_hash", nullable = false, length = 100) private String claveHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private RolUsuario rol;
    @Column(nullable = false) private boolean activo;
    protected UsuarioEntity() { }
    public UsuarioEntity(String email, String nombreCompleto, String claveHash, RolUsuario rol, boolean activo) {
        this.email = email; this.nombreCompleto = nombreCompleto; this.claveHash = claveHash; this.rol = rol; this.activo = activo;
    }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getClaveHash() { return claveHash; }
    public RolUsuario getRol() { return rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public void setRol(RolUsuario rol) { this.rol = rol; }
}
