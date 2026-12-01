package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.Funcionario;
import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import pe.edu.unmsm.sgtd.dominio.TipoTramite;
import pe.edu.unmsm.sgtd.infraestructura.CanalSimulado;
import pe.edu.unmsm.sgtd.dominio.EstadoEnvio;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioFuncionarios;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;
import pe.edu.unmsm.sgtd.servicio.CodigoError;
import pe.edu.unmsm.sgtd.servicio.ErrorDerivacionException;
import pe.edu.unmsm.sgtd.servicio.ResultadoDerivacion;
import pe.edu.unmsm.sgtd.servicio.ServicioDerivacion;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador del caso de uso "Derivar expediente" (GRASP Controlador): recibe la solicitud de la vista y la
 * delega al servicio. Solo depende de servicios y de puertos (interfaces de repositorio), no de la persistencia.
 */
@Controller
public class ExpedienteController {
    private final IRepositorioExpedientes expedientes;
    private final IRepositorioFuncionarios funcionarios;
    private final IRepositorioReglas reglas;
    private final IRepositorioAlertas alertas;
    private final IRepositorioNotificaciones notificaciones;
    private final ServicioDerivacion servicio;
    private final CanalSimulado canal;
    private final AuditoriaAccesos auditoria;
    private final Clock reloj;

    public ExpedienteController(IRepositorioExpedientes expedientes, IRepositorioFuncionarios funcionarios,
                                IRepositorioReglas reglas, IRepositorioAlertas alertas, IRepositorioNotificaciones notificaciones,
                                ServicioDerivacion servicio, CanalSimulado canal, AuditoriaAccesos auditoria, Clock reloj) {
        this.expedientes = expedientes; this.funcionarios = funcionarios; this.reglas = reglas;
        this.alertas = alertas; this.notificaciones = notificaciones; this.servicio = servicio;
        this.canal = canal; this.auditoria = auditoria; this.reloj = reloj;
    }

    @GetMapping("/")
    public String inicio(Authentication auth, Model model) {
        model.addAttribute("expedientes", expedientes.listarTodos());
        model.addAttribute("hoy", LocalDate.now(reloj));
        model.addAttribute("canalDisponible", canal.isDisponible());
        model.addAttribute("rutas", rutasVigentes());
        // Solo lectura, para el saludo de la bandeja: el área del funcionario que inició sesión (si tiene una)
        model.addAttribute("miArea", auth == null ? null : funcionarios.buscarPorCorreo(auth.getName())
                .map(f -> f.getArea() == null ? null : f.getArea().getNombre()).orElse(null));
        model.addAttribute("avisos", avisosRecientes());
        return "index";
    }

    /** Aviso de la bandeja (solo lectura): alertas de plazo y estado de las notificaciones, lo más reciente primero. */
    public record Aviso(String tipo, String titulo, String texto, String numero, LocalDateTime fechaHora) { }

    private List<Aviso> avisosRecientes() {
        List<Aviso> lista = new ArrayList<>();
        alertas.todas().forEach(a -> lista.add(new Aviso("plazo", "Plazo por vencer en " + a.numeroExpediente(),
                a.area().getNombre() + " · " + (a.diasRestantes() == 1 ? "queda 1 día" : "quedan " + a.diasRestantes() + " días"),
                a.numeroExpediente(), a.fechaHora())));
        notificaciones.todas().forEach(n -> {
            boolean enviada = n.getEstadoEnvio() == EstadoEnvio.ENVIADA;
            String para = n.getDestinatario() == null ? "el área" : n.getDestinatario().getNombres();
            lista.add(new Aviso(enviada ? "enviada" : (n.getEstadoEnvio() == EstadoEnvio.FALLIDA ? "fallida" : "pendiente"),
                    (enviada ? "Aviso enviado a " : (n.getEstadoEnvio() == EstadoEnvio.FALLIDA ? "Aviso no entregado a " : "Aviso pendiente para ")) + para,
                    n.getMensaje(), n.getNumeroExpediente(), n.getFechaHora()));
        });
        lista.sort(Comparator.comparing(Aviso::fechaHora, Comparator.nullsLast(Comparator.reverseOrder())));
        return lista.size() > 4 ? lista.subList(0, 4) : lista;
    }

    @GetMapping("/expedientes/{numero}")
    public String detalle(@PathVariable String numero, Authentication auth, Model model) {
        Optional<Expediente> e = expedientes.buscarPorNumero(numero);
        if (e.isEmpty()) return "redirect:/";
        Optional<Funcionario> operador = funcionarios.buscarPorCorreo(auth.getName());
        model.addAttribute("e", e.get());
        model.addAttribute("hoy", LocalDate.now(reloj));
        model.addAttribute("canalDisponible", canal.isDisponible());
        model.addAttribute("esDeMiArea", operador.map(f -> e.get().getAreaActual().equals(f.getArea())).orElse(false));
        // Solo lectura: área del funcionario que consulta (para mostrar la derivación detenida por FE04)
        model.addAttribute("miArea", operador.map(f -> f.getArea() == null ? null : f.getArea().getNombre()).orElse(null));
        model.addAttribute("destinoPrevisto", destinoPrevisto(e.get()));
        // Solo lectura, para dibujar la ruta del trámite: sus reglas vigentes en orden
        model.addAttribute("rutaTramite", reglas.vigentesDe(e.get().getTipoTramite().getNombre()).stream()
                .sorted(Comparator.comparingInt(ReglaDerivacion::getOrden)).toList());
        return "expediente";
    }

    /**
     * Solo lectura, para la confirmación de la vista: el área a la que la estrategia del trámite derivaría el expediente
     * en este momento, o null si el estado no permite derivar o no hay regla vigente (FE02). No deriva ni guarda nada.
     */
    static String destinoPrevisto(Expediente e) {
        if (!e.permiteDerivacion() || e.getTipoTramite().getEstrategia() == null) return null;
        return e.getTipoTramite().getEstrategia().determinarAreaDestino(e).map(Area::getNombre).orElse(null);
    }

    /** Solo lectura, para el mapa de flujo de la bandeja: las reglas vigentes de los tres tipos de trámite, en orden. */
    private List<ReglaDerivacion> rutasVigentes() {
        return Stream.of(TipoTramite.LICENCIA, TipoTramite.RECLAMO, TipoTramite.ACCESO_INFORMACION)
                .flatMap(t -> reglas.vigentesDe(t).stream())
                .toList();
    }

    @PostMapping("/expedientes/{numero}/derivar")
    public String derivar(@PathVariable String numero, Authentication auth, RedirectAttributes ra) {
        Optional<Funcionario> operador = funcionarios.buscarPorCorreo(auth.getName());
        if (operador.isEmpty()) {
            auditoria.registrarDenegado(auth.getName(), "derivar " + numero, "cuenta sin funcionario asociado");
            ra.addFlashAttribute("error", "Su cuenta no está asociada a un funcionario de un área y no puede derivar expedientes.");
            return "redirect:/expedientes/" + numero;
        }
        try {
            ResultadoDerivacion r = servicio.derivarExpediente(numero, operador.get());
            String msg = "Expediente " + r.numeroExpediente() + " derivado a " + r.areaDestino() + " (estado: " + r.estadoNuevo() + ").";
            if (r.notificacionPendiente())
                msg += " Aviso: la notificación quedó pendiente y se reintentará automáticamente (hasta 3 veces, cada 5 minutos).";
            else msg += " Se notificó al funcionario destinatario.";
            ra.addFlashAttribute("ok", msg);
        } catch (ErrorDerivacionException ex) {
            if (ex.getCodigo() == CodigoError.AREA_NO_AUTORIZADA)
                auditoria.registrarDenegado(auth.getName(), "derivar " + numero, ex.getMessage());
            ra.addFlashAttribute("error", ex.getCodigo() + ": " + ex.getMessage());
        }
        return "redirect:/expedientes/" + numero;
    }
}
