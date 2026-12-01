package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.AlertaPlazo;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** CU "Controlar plazo y generar alerta": revisión periódica de los plazos. */
public class TimerScheduler {
    public static final int UMBRAL_DIAS = 3;

    private final IRepositorioExpedientes expedientes;
    private final IRepositorioAlertas alertas;
    private final ServicioNotificaciones notificaciones;
    private final Clock reloj;

    public TimerScheduler(IRepositorioExpedientes expedientes, IRepositorioAlertas alertas,
                          ServicioNotificaciones notificaciones, Clock reloj) {
        this.expedientes = expedientes; this.alertas = alertas; this.notificaciones = notificaciones; this.reloj = reloj;
    }

    /** Devuelve las alertas generadas en esta ejecución (una por expediente y por día). */
    public List<AlertaPlazo> verificarPlazos() {
        List<AlertaPlazo> generadas = new ArrayList<>();
        LocalDate hoy = LocalDate.now(reloj);
        for (Expediente e : expedientes.obtenerExpedientesEnTramite()) {
            long dias = e.calcularDiasRestantes(hoy);
            if (dias <= UMBRAL_DIAS && !alertas.existeDelDia(e.getNumero(), hoy)) {
                AlertaPlazo a = new AlertaPlazo(e.getNumero(), e.getAreaActual(), dias, LocalDateTime.now(reloj));
                alertas.guardar(a);
                notificaciones.enviarAlerta(a);
                generadas.add(a);
            }
        }
        return generadas;
    }
}
