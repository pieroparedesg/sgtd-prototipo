package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.repositorio.IRepositorioFuncionarios;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Datos de solo lectura que comparte la cabecera de todas las pantallas autenticadas:
 * la cuenta que inició sesión (nombre, rol y área), el número de notificaciones pendientes, los minutos de inactividad
 * permitidos (sgtd.sesion.inactividad-minutos) para el contador de sesión y los avisos recientes de la campana.
 */
@ControllerAdvice
public class DatosComunesVista {
    /** Cuántos avisos lista la campana de la cabecera (el resto se ve en Notificaciones). */
    static final int AVISOS_CAMPANA = 8;

    private final IRepositorioUsuarios usuarios;
    private final IRepositorioNotificaciones notificaciones;
    private final IRepositorioFuncionarios funcionarios;
    private final AvisosRecientes avisos;
    private final int minutosSesion;

    public DatosComunesVista(IRepositorioUsuarios usuarios, IRepositorioNotificaciones notificaciones,
                             IRepositorioFuncionarios funcionarios, AvisosRecientes avisos,
                             @Value("${sgtd.sesion.inactividad-minutos}") int minutosSesion) {
        this.usuarios = usuarios; this.notificaciones = notificaciones; this.funcionarios = funcionarios;
        this.avisos = avisos; this.minutosSesion = minutosSesion;
    }

    @ModelAttribute
    public void cabecera(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) return;
        usuarios.buscarPorEmail(auth.getName()).ifPresent(u -> model.addAttribute("usuarioActual", u));
        // Solo lectura: área del funcionario que inició sesión (null para el administrador), para el chip de usuario
        model.addAttribute("areaUsuario", funcionarios.buscarPorCorreo(auth.getName())
                .map(f -> f.getArea() == null ? null : f.getArea().getNombre()).orElse(null));
        model.addAttribute("pendientes", notificaciones.pendientes().size());
        model.addAttribute("sesionMinutos", minutosSesion);   // solo lectura: lo usa el contador de la cabecera
        List<AvisosRecientes.Aviso> todos = avisos.todos();
        model.addAttribute("avisosCampana", AvisosRecientes.primeros(todos, AVISOS_CAMPANA));
        model.addAttribute("avisosTotal", todos.size());
        model.addAttribute("avisosAtencion", todos.stream().filter(AvisosRecientes.Aviso::requiereAtencion).count());
    }
}
