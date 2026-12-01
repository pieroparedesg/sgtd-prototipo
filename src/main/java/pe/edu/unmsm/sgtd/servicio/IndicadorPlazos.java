package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import java.time.Clock;
import java.time.LocalDate;

/** Calcula el estado del LED de alerta de plazos que consulta el dispositivo IoT. */
public class IndicadorPlazos {
    public record Estado(boolean encender, int porVencer, int vencidos, String masUrgente, Long diasMasUrgente) { }

    private final IRepositorioExpedientes repo;
    private final Clock reloj;

    public IndicadorPlazos(IRepositorioExpedientes repo, Clock reloj) { this.repo = repo; this.reloj = reloj; }

    /** @param area nombre del área a vigilar; null para todas. */
    public Estado consultar(String areaConsulta) {
        String area = (areaConsulta == null || areaConsulta.isBlank()) ? null : areaConsulta.trim();   // en blanco = todas
        LocalDate hoy = LocalDate.now(reloj);
        int porVencer = 0, vencidos = 0;
        String urgente = null; Long diasUrgente = null;
        for (Expediente e : repo.obtenerExpedientesEnTramite()) {
            if (area != null && !e.getAreaActual().getNombre().equals(area)) continue;
            long dias = e.calcularDiasRestantes(hoy);
            if (dias > TimerScheduler.UMBRAL_DIAS) continue;
            if (dias < 0) vencidos++; else porVencer++;
            if (diasUrgente == null || dias < diasUrgente) { diasUrgente = dias; urgente = e.getNumero(); }
        }
        return new Estado(porVencer + vencidos > 0, porVencer, vencidos, urgente, diasUrgente);
    }
}
