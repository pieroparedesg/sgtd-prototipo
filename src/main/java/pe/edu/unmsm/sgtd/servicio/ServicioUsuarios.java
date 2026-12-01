package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.RolUsuario;
import pe.edu.unmsm.sgtd.dominio.Usuario;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import java.util.List;
import java.util.function.UnaryOperator;

/** RF14: gestión de usuarios por el administrador (listar, crear, activar/desactivar; sin borrado). */
public class ServicioUsuarios {
    private final IRepositorioUsuarios repo;
    private final UnaryOperator<String> codificador;   // aplica el hash BCrypt a la contraseña

    public ServicioUsuarios(IRepositorioUsuarios repo, UnaryOperator<String> codificador) {
        this.repo = repo; this.codificador = codificador;
    }

    public List<Usuario> listar() { return repo.listarTodos(); }

    public Usuario crear(String email, String nombre, String clave, String rol) {
        if (vacio(email) || vacio(nombre) || vacio(clave) || vacio(rol))
            throw new ErrorUsuarioException("Complete todos los campos: email, nombre completo, contraseña y rol.");
        String correo = email.trim().toLowerCase();
        if (!correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new ErrorUsuarioException("El email '" + email.trim() + "' no tiene un formato válido.");
        RolUsuario r = rolValido(rol);
        if (repo.buscarPorEmail(correo).isPresent())
            throw new ErrorUsuarioException("Ya existe un usuario con el email " + correo + ".");
        return repo.guardar(new Usuario(null, correo, nombre.trim(), codificador.apply(clave), r, true));
    }

    public Usuario cambiarEstado(Long id, boolean activo, String emailActual) {
        Usuario u = repo.buscarPorId(id).orElseThrow(() -> new ErrorUsuarioException("No existe el usuario solicitado."));
        if (!activo && u.email().equalsIgnoreCase(emailActual))
            throw new ErrorUsuarioException("No puede desactivar su propia cuenta.");
        return repo.guardar(u.conActivo(activo));
    }

    public Usuario cambiarRol(Long id, String rol, String emailActual) {
        RolUsuario nuevo = rolValido(rol);
        Usuario u = repo.buscarPorId(id).orElseThrow(() -> new ErrorUsuarioException("No existe el usuario solicitado."));
        if (u.email().equalsIgnoreCase(emailActual) && nuevo != RolUsuario.ADMIN)
            throw new ErrorUsuarioException("No puede quitarse a sí mismo el rol ADMIN.");
        return repo.guardar(u.conRol(nuevo));
    }

    private static RolUsuario rolValido(String rol) {
        try { return RolUsuario.valueOf(rol == null ? "" : rol.trim()); }
        catch (IllegalArgumentException ex) { throw new ErrorUsuarioException("El rol '" + rol + "' no es válido."); }
    }

    private static boolean vacio(String s) { return s == null || s.isBlank(); }
}
