package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/** Lee las cuentas de la tabla usuario; una cuenta inactiva no puede iniciar sesión. */
public class UsuariosDetailsService implements UserDetailsService {
    private final IRepositorioUsuarios usuarios;
    public UsuariosDetailsService(IRepositorioUsuarios usuarios) { this.usuarios = usuarios; }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return usuarios.buscarPorEmail(email.trim().toLowerCase())
                .map(u -> User.withUsername(u.email()).password(u.claveHash()).roles(u.rol().name()).disabled(!u.activo()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}
