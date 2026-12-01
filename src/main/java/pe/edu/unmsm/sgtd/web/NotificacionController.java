package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.infraestructura.CanalSimulado;
import pe.edu.unmsm.sgtd.observador.ColaNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.servicio.TimerScheduler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador de notificaciones y alertas: consulta de la cola, ejecución manual del control de plazos y de los
 * reintentos (además de la ejecución programada) y simulación del canal para la demostración de FA02.
 */
@Controller
public class NotificacionController {
    private final IRepositorioNotificaciones notificaciones;
    private final IRepositorioAlertas alertas;
    private final CanalSimulado canal;
    private final ColaNotificaciones cola;
    private final TimerScheduler timer;

    public NotificacionController(IRepositorioNotificaciones notificaciones, IRepositorioAlertas alertas, CanalSimulado canal,
                                  ColaNotificaciones cola, TimerScheduler timer) {
        this.notificaciones = notificaciones; this.alertas = alertas; this.canal = canal; this.cola = cola; this.timer = timer;
    }

    @GetMapping("/notificaciones")
    public String verNotificaciones(Model model) {
        model.addAttribute("notificaciones", notificaciones.todas());
        model.addAttribute("alertas", alertas.todas());
        model.addAttribute("canalDisponible", canal.isDisponible());
        model.addAttribute("entregados", canal.getEntregados());
        return "notificaciones";
    }

    @PostMapping("/canal")
    public String cambiarCanal(@RequestParam boolean disponible, @RequestParam(defaultValue = "/") String volver, RedirectAttributes ra) {
        canal.setDisponible(disponible);
        ra.addFlashAttribute("ok", "Canal de notificación " + (disponible ? "disponible" : "NO disponible") + " (simulado).");
        return "redirect:" + (volver.startsWith("/") && !volver.startsWith("//") ? volver : "/");
    }

    @PostMapping("/notificaciones/reintentar")
    public String reintentar(RedirectAttributes ra) {
        int n = cola.procesarPendientes(canal);
        ra.addFlashAttribute("ok", "Reintento de pendientes: " + n + " notificación(es) entregada(s).");
        return "redirect:/notificaciones";
    }

    @PostMapping("/plazos/verificar")
    public String verificarPlazos(RedirectAttributes ra) {
        int n = timer.verificarPlazos().size();
        ra.addFlashAttribute("ok", "Revisión de plazos: " + n + " alerta(s) generada(s).");
        return "redirect:/notificaciones";
    }
}
