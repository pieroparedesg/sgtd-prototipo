package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.Movimiento;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import pe.edu.unmsm.sgtd.servicio.ResultadoRecepcion.Estado;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Registra en el historial la recepción física de un expediente cuando un dispositivo IoT (ESP32-CAM)
 * lee su código QR en la ventanilla del área. No cambia el estado ni el área del expediente.
 */
public class ServicioRecepcion {
    public static final String ACCION = "Recepción física (QR)";

    private final IRepositorioExpedientes repo;
    private final Clock reloj;

    public ServicioRecepcion(IRepositorioExpedientes repo, Clock reloj) { this.repo = repo; this.reloj = reloj; }

    public ResultadoRecepcion registrarRecepcion(String numeroLeido, String nombreArea, String dispositivo) {
        String numero = numeroLeido == null ? "" : numeroLeido.trim();   // el lector puede añadir espacios o saltos de línea
        Optional<Expediente> opt = repo.buscarPorNumero(numero);
        if (opt.isEmpty())
            return new ResultadoRecepcion(Estado.NO_ENCONTRADO, numero, nombreArea, "El código QR no corresponde a un expediente registrado");
        Expediente e = opt.get();
        if (!"En trámite".equals(e.getEstado().getNombre()))
            return new ResultadoRecepcion(Estado.ESTADO_NO_VALIDO, numero, nombreArea,
                    "Solo se recibe un expediente En trámite; estado actual: " + e.getEstado().getNombre());
        if (!e.getAreaActual().getNombre().equals(nombreArea))
            return new ResultadoRecepcion(Estado.AREA_INCORRECTA, numero, nombreArea,
                    "El expediente está asignado a " + e.getAreaActual().getNombre() + ", no a " + nombreArea);
        if (!e.getHistorial().isEmpty()) {
            Movimiento ultimo = e.getHistorial().get(e.getHistorial().size() - 1);
            if (ACCION.equals(ultimo.accion()))
                return new ResultadoRecepcion(Estado.YA_REGISTRADA, numero, nombreArea, "La recepción ya estaba registrada");
        }
        String estado = e.getEstado().getNombre();
        e.agregarMovimiento(new Movimiento(LocalDateTime.now(reloj), ACCION, estado, estado,
                e.getAreaActual(), e.getAreaActual(), dispositivo));
        repo.guardar(e);
        return new ResultadoRecepcion(Estado.REGISTRADA, numero, nombreArea, "Recepción registrada");
    }
}
