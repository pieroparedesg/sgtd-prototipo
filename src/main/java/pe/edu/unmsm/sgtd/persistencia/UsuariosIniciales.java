package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.RolUsuario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Crea los usuarios de demostración si la tabla usuario está vacía (contraseñas solo como hash BCrypt; ver README). */
@Component
public class UsuariosIniciales implements CommandLineRunner {
    private final UsuarioJpa usuarios;
    public UsuariosIniciales(UsuarioJpa usuarios) { this.usuarios = usuarios; }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) return;
        usuarios.save(new UsuarioEntity("rosa@muni-losolivos.example", "Rosa Quispe Huamán",
                "$2a$10$X8fHfGFFzrihCEW5Gbmr0uSU1YnZAGnMNtPwmtN7/1v5npFnsoP8C", RolUsuario.MESA_PARTES, true));
        usuarios.save(new UsuarioEntity("carlos@muni-losolivos.example", "Carlos Mendoza Rojas",
                "$2a$10$99HrINi/AyAIeBQxNX7M5..z0NeNP./GnhOqVznXEnz/OkvaEWq.G", RolUsuario.AREA, true));
        usuarios.save(new UsuarioEntity("admin@muni-losolivos.example", "Administrador del Sistema",
                "$2a$10$.CLj.vIKe/veougLw9fQte54VpUnAoa0OQrkkkGPeeQpe1ZVpTgpK", RolUsuario.ADMIN, true));
    }
}
