package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.Funcionario;
import pe.edu.unmsm.sgtd.infraestructura.CanalSimulado;
import pe.edu.unmsm.sgtd.observador.ColaNotificaciones;
import pe.edu.unmsm.sgtd.persistencia.Catalogo;
import pe.edu.unmsm.sgtd.persistencia.FuncionarioJpa;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import pe.edu.unmsm.sgtd.servicio.ErrorDerivacionException;
import pe.edu.unmsm.sgtd.servicio.ResultadoDerivacion;
import pe.edu.unmsm.sgtd.servicio.ServicioDerivacion;
import pe.edu.unmsm.sgtd.servicio.TimerScheduler;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Controlador del prototipo: recibe la solicitud de la vista y la delega al servicio (GRASP: Controlador). */
@Controller
public class ExpedienteController {
    private final IRepositorioExpedientes expedientes;
    private final ServicioDerivacion servicio;
    private final IRepositorioNotificaciones notificaciones;
    private final IRepositorioAlertas alertas;
    private final CanalSimulado canal;
    private final ColaNotificaciones cola;
    private final TimerScheduler timer;
    private final Catalogo catalogo;
    private final FuncionarioJpa funcionarios;
    private final IRepositorioUsuarios usuarios;
    private final Clock reloj;

    public ExpedienteController(IRepositorioExpedientes expedientes, ServicioDerivacion servicio,
                                IRepositorioNotificaciones notificaciones, IRepositorioAlertas alertas, CanalSimulado canal,
                                ColaNotificaciones cola, TimerScheduler timer, Catalogo catalogo, FuncionarioJpa funcionarios, IRepositorioUsuarios usuarios, Clock reloj) {
        this.expedientes = expedientes; this.servicio = servicio; this.notificaciones = notificaciones; this.alertas = alertas;
        this.canal = canal; this.cola = cola; this.timer = timer; this.catalogo = catalogo; this.funcionarios = funcionarios; this.usuarios = usuarios; this.reloj = reloj;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("expedientes", expedientes.listarTodos());
        model.addAttribute("hoy", LocalDate.now(reloj));
        model.addAttribute("canalDisponible", canal.isDisponible());
        return "index";
    }

    @GetMapping("/expedientes/{numero}")
    public String detalle(@PathVariable String numero, Model model) {
        Optional<Expediente> e = expedientes.buscarPorNumero(numero);
        if (e.isEmpty()) return "redirect:/";
        model.addAttribute("e", e.get());
        model.addAttribute("hoy", LocalDate.now(reloj));
        model.addAttribute("canalDisponible", canal.isDisponible());
        return "expediente";
    }

    @PostMapping("/expedientes/{numero}/derivar")
    public String derivar(@PathVariable String numero, Authentication auth, RedirectAttributes ra) {
        try {
            ResultadoDerivacion r = servicio.derivarExpediente(numero, operador(auth));
            String msg = "Expediente " + r.numeroExpediente() + " derivado a " + r.areaDestino() + " (estado: " + r.estadoNuevo() + ").";
            if (r.notificacionPendiente())
                msg += " Aviso: la notificación quedó pendiente y se reintentará automáticamente (hasta 3 veces, cada 5 minutos).";
            else msg += " Se notificó al funcionario destinatario.";
            ra.addFlashAttribute("ok", msg);
        } catch (ErrorDerivacionException ex) {
            ra.addFlashAttribute("error", ex.getCodigo() + ": " + ex.getMessage());
        }
        return "redirect:/expedientes/" + numero;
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
        return "redirect:" + volver;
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

    /** Funcionario autenticado: se busca por correo; si no existe en funcionario, se usa el nombre de su cuenta de usuario. */
    private Funcionario operador(Authentication auth) {
        return funcionarios.findByCorreo(auth.getName()).map(catalogo::funcionario)
                .orElseGet(() -> new Funcionario(usuarios.buscarPorEmail(auth.getName()).orElseThrow().nombreCompleto(),
                        auth.getName(), "Funcionario de Mesa de Partes", null));
    }
}
