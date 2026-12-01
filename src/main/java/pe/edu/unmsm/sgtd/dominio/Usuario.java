package pe.edu.unmsm.sgtd.dominio;

/** Cuenta de acceso al sistema. La contraseña se guarda solo como hash BCrypt. */
public record Usuario(Long id, String email, String nombreCompleto, String claveHash, RolUsuario rol, boolean activo) {
    public Usuario conActivo(boolean nuevoActivo) { return new Usuario(id, email, nombreCompleto, claveHash, rol, nuevoActivo); }
    public Usuario conRol(RolUsuario nuevoRol) { return new Usuario(id, email, nombreCompleto, claveHash, nuevoRol, activo); }
}
