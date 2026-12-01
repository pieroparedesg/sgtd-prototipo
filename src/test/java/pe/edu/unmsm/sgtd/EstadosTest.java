package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.estado.*;
import pe.edu.unmsm.sgtd.infraestructura.EscenarioDemo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Caja blanca del patrón State: cada transición del diagrama de estados (sección 4.4). */
class EstadosTest {
    EscenarioDemo s; Expediente e;

    @BeforeEach void preparar() { s = new EscenarioDemo(); e = s.nuevoExpediente("EXP-100", s.reclamo, false); }

    @Test @DisplayName("CB01 Registrado → derivar → En trámite")
    void registradoDeriva() { e.derivar(s.serviciosPublicos); assertEquals("En trámite", e.getEstado().getNombre()); assertEquals(s.serviciosPublicos, e.getAreaActual()); }

    @Test @DisplayName("CB02 Registrado rechaza observar, subsanar y resolver")
    void registradoRechaza() {
        assertThrows(TransicionNoValidaException.class, () -> e.observar("x"));
        assertThrows(TransicionNoValidaException.class, () -> e.subsanar("x"));
        assertThrows(TransicionNoValidaException.class, () -> e.resolver());
    }

    @Test @DisplayName("CB03 En trámite → derivar → En trámite (cambia solo el área)")
    void enTramiteDeriva() { e.derivar(s.serviciosPublicos); e.derivar(s.secretaria); assertEquals("En trámite", e.getEstado().getNombre()); assertEquals(s.secretaria, e.getAreaActual()); }

    @Test @DisplayName("CB04 En trámite → observar → Observado, con la observación registrada")
    void enTramiteObserva() { e.derivar(s.serviciosPublicos); e.observar("Falta DNI"); assertEquals("Observado", e.getEstado().getNombre()); assertEquals(1, e.getObservaciones().size()); assertFalse(e.getObservaciones().get(0).estaSubsanada()); }

    @Test @DisplayName("CB05 En trámite → resolver → Resuelto")
    void enTramiteResuelve() { e.derivar(s.serviciosPublicos); e.resolver(); assertEquals("Resuelto", e.getEstado().getNombre()); }

    @Test @DisplayName("CB06 Observado → subsanar → En trámite, con la subsanación registrada")
    void observadoSubsana() { e.derivar(s.serviciosPublicos); e.observar("Falta DNI"); e.subsanar("Se adjuntó DNI"); assertEquals("En trámite", e.getEstado().getNombre()); assertTrue(e.getObservaciones().get(0).estaSubsanada()); }

    @Test @DisplayName("CB07 Observado rechaza derivar y resolver")
    void observadoRechaza() {
        e.derivar(s.serviciosPublicos); e.observar("x");
        assertFalse(e.permiteDerivacion());
        assertThrows(TransicionNoValidaException.class, () -> e.derivar(s.secretaria));
        assertThrows(TransicionNoValidaException.class, () -> e.resolver());
    }

    @Test @DisplayName("CB08 Resuelto es final: rechaza toda operación")
    void resueltoFinal() {
        e.derivar(s.serviciosPublicos); e.resolver();
        assertFalse(e.permiteDerivacion());
        assertThrows(TransicionNoValidaException.class, () -> e.derivar(s.secretaria));
        assertThrows(TransicionNoValidaException.class, () -> e.observar("x"));
        assertThrows(TransicionNoValidaException.class, () -> e.subsanar("x"));
        assertThrows(TransicionNoValidaException.class, () -> e.resolver());
    }

    @Test @DisplayName("CB09 fechaLímite = recepción + plazo del trámite; días restantes")
    void plazos() {
        assertEquals(LocalDate_of(2026, 12, 25), e.calcularFechaLimite());
        assertEquals(15, e.calcularDiasRestantes(java.time.LocalDate.of(2026, 12, 10)));
        assertEquals(-2, e.calcularDiasRestantes(java.time.LocalDate.of(2026, 12, 27)));
    }
    private static java.time.LocalDate LocalDate_of(int a, int m, int d) { return java.time.LocalDate.of(a, m, d); }
}
