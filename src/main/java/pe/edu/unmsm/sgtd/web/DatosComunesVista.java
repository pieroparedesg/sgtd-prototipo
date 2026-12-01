package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Datos de solo lectura que comparte la cabecera de todas las pantallas autenticadas:
 * la cuenta que inició sesión (nombre y rol), el número de notificaciones pendientes y los minutos de inactividad
 * permitidos (sgtd.sesion.inactividad-minutos) para el contador de sesión.
 */
@ControllerAdvice
public class DatosComunesVista {
    private final IRepositorioUsuarios usuarios;
    private final IRepositorioNotificaciones notificaciones;
    private final int minutosSesion;

    public DatosComunesVista(IRepositorioUsuarios usuarios, IRepositorioNotificaciones notificaciones,
                             @Value("${sgtd.sesion.inactividad-minutos}") int minutosSesion) {
        this.usuarios = usuarios; this.notificaciones = notificaciones; this.minutosSesion = minutosSesion;
    }

    @ModelAttribute
    public void cabecera(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) return;
        usuarios.buscarPorEmail(auth.getName()).ifPresent(u -> model.addAttribute("usuarioActual", u));
        model.addAttribute("pendientes", notificaciones.pendientes().size());
        model.addAttribute("sesionMinutos", minutosSesion);   // solo lectura: lo usa el contador de la cabecera
    }
}
