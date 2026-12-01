package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.infraestructura.EscenarioDemo;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas del CU "Controlar plazo y generar alerta". Hoy = 10/12/2026; el umbral es de 3 días. */
class TimerSchedulerTest {
    EscenarioDemo s;
    @BeforeEach void preparar() { s = new EscenarioDemo(); }

    private void enTramite(String num, TipoTramite t, LocalDate recepcion) {
        Expediente e = s.nuevoExpediente(num, t, false, recepcion);
        e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); s.expedientes.guardar(e);
    }

    @Test @DisplayName("CP20 Plazo próximo a vencer (2 días): genera alerta y la entrega al responsable del área")
    void proximo() {
        enTramite("EXP-400", s.reclamo, LocalDate.of(2026, 11, 27));   // límite 12/12 → 2 días
        List<AlertaPlazo> a = s.timer.verificarPlazos();
        assertEquals(1, a.size());
        assertEquals(2, a.get(0).diasRestantes());
        assertTrue(s.canal.getEntregados().get(0).contains("Jorge Salazar Díaz"));
    }

    @Test @DisplayName("CP21 Plazo vencido: genera alerta con días negativos")
    void vencido() {
        enTramite("EXP-401", s.reclamo, LocalDate.of(2026, 11, 20));   // límite 05/12 → -5
        assertEquals(-5, s.timer.verificarPlazos().get(0).diasRestantes());
    }

    @Test @DisplayName("CP22 Plazo holgado (15 días): no genera alerta")
    void holgado() {
        enTramite("EXP-402", s.reclamo, LocalDate.of(2026, 12, 10));
        assertTrue(s.timer.verificarPlazos().isEmpty());
        assertEquals(0, s.canal.getEntregados().size());
    }

    @Test @DisplayName("CP23 No repite la alerta del mismo expediente el mismo día")
    void sinDuplicados() {
        enTramite("EXP-403", s.reclamo, LocalDate.of(2026, 11, 27));
        assertEquals(1, s.timer.verificarPlazos().size());
        assertEquals(0, s.timer.verificarPlazos().size());
        assertEquals(1, s.alertas.todas().size());
    }

    @Test @DisplayName("CP24 Solo revisa expedientes En trámite (ignora Registrados)")
    void soloEnTramite() {
        s.nuevoExpediente("EXP-404", s.reclamo, false, LocalDate.of(2026, 11, 20));  // Registrado y vencido
        assertTrue(s.timer.verificarPlazos().isEmpty());
    }
}
