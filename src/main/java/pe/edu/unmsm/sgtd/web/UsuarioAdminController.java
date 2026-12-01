package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.dominio.RolUsuario;
import pe.edu.unmsm.sgtd.dominio.Usuario;
import pe.edu.unmsm.sgtd.servicio.ErrorUsuarioException;
import pe.edu.unmsm.sgtd.servicio.ServicioUsuarios;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** RF14: gestión de usuarios (solo ADMIN; ver SeguridadConfig). */
@Controller
public class UsuarioAdminController {
    private final ServicioUsuarios servicio;
    public UsuarioAdminController(ServicioUsuarios servicio) { this.servicio = servicio; }

    @GetMapping("/admin/usuarios")
    public String listar(Model model) {
        model.addAttribute("usuarios", servicio.listar());
        model.addAttribute("roles", RolUsuario.values());
        return "usuarios";
    }

    @PostMapping("/admin/usuarios")
    public String crear(@RequestParam(defaultValue = "") String email, @RequestParam(defaultValue = "") String nombre,
                        @RequestParam(defaultValue = "") String clave, @RequestParam(defaultValue = "") String rol,
                        RedirectAttributes ra) {
        try {
            Usuario u = servicio.crear(email, nombre, clave, rol);
            ra.addFlashAttribute("ok", "Usuario " + u.email() + " creado con rol " + u.rol() + ".");
        } catch (ErrorUsuarioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/admin/usuarios/{id}/rol")
    public String cambiarRol(@PathVariable Long id, @RequestParam(defaultValue = "") String rol, Authentication auth, RedirectAttributes ra) {
        try {
            Usuario u = servicio.cambiarRol(id, rol, auth.getName());
            ra.addFlashAttribute("ok", "Rol de " + u.email() + " cambiado a " + u.rol() + ". Se aplica en su próximo inicio de sesión.");
        } catch (ErrorUsuarioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/admin/usuarios/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo, Authentication auth, RedirectAttributes ra) {
        try {
            Usuario u = servicio.cambiarEstado(id, activo, auth.getName());
            ra.addFlashAttribute("ok", "Usuario " + u.email() + (u.activo() ? " activado." : " desactivado."));
        } catch (ErrorUsuarioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
