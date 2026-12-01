package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Datos de solo lectura que comparte la cabecera de todas las pantallas autenticadas:
 * la cuenta que inició sesión (nombre y rol) y el número de notificaciones pendientes.
 */
@ControllerAdvice
public class DatosComunesVista {
    private final IRepositorioUsuarios usuarios;
    private final IRepositorioNotificaciones notificaciones;

    public DatosComunesVista(IRepositorioUsuarios usuarios, IRepositorioNotificaciones notificaciones) {
        this.usuarios = usuarios; this.notificaciones = notificaciones;
    }

    @ModelAttribute
    public void cabecera(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) return;
        usuarios.buscarPorEmail(auth.getName()).ifPresent(u -> model.addAttribute("usuarioActual", u));
        model.addAttribute("pendientes", notificaciones.pendientes().size());
    }
}
