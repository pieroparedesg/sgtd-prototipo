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
    void registradoDeriva() { e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); assertEquals("En trámite", e.getEstado().getNombre()); assertEquals(s.serviciosPublicos, e.getAreaActual()); }

    @Test @DisplayName("CB02 Registrado rechaza observar, subsanar y resolver")
    void registradoRechaza() {
        assertThrows(TransicionNoValidaException.class, () -> e.observar("x", "Prueba", s.ahora()));
        assertThrows(TransicionNoValidaException.class, () -> e.subsanar("x", "Prueba", s.ahora()));
        assertThrows(TransicionNoValidaException.class, () -> e.resolver("Prueba", s.ahora()));
    }

    @Test @DisplayName("CB03 En trámite → derivar → En trámite (cambia solo el área)")
    void enTramiteDeriva() { e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); e.derivar(s.secretaria, "Prueba", s.ahora()); assertEquals("En trámite", e.getEstado().getNombre()); assertEquals(s.secretaria, e.getAreaActual()); }

    @Test @DisplayName("CB04 En trámite → observar → Observado, con la observación registrada")
    void enTramiteObserva() { e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); e.observar("Falta DNI", "Prueba", s.ahora()); assertEquals("Observado", e.getEstado().getNombre()); assertEquals(1, e.getObservaciones().size()); assertFalse(e.getObservaciones().get(0).estaSubsanada()); }

    @Test @DisplayName("CB05 En trámite → resolver → Resuelto")
    void enTramiteResuelve() { e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); e.resolver("Prueba", s.ahora()); assertEquals("Resuelto", e.getEstado().getNombre()); }

    @Test @DisplayName("CB06 Observado → subsanar → En trámite, con la subsanación registrada")
    void observadoSubsana() { e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); e.observar("Falta DNI", "Prueba", s.ahora()); e.subsanar("Se adjuntó DNI", "Prueba", s.ahora()); assertEquals("En trámite", e.getEstado().getNombre()); assertTrue(e.getObservaciones().get(0).estaSubsanada()); }

    @Test @DisplayName("CB07 Observado rechaza derivar y resolver")
    void observadoRechaza() {
        e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); e.observar("x", "Prueba", s.ahora());
        assertFalse(e.permiteDerivacion());
        assertThrows(TransicionNoValidaException.class, () -> e.derivar(s.secretaria, "Prueba", s.ahora()));
        assertThrows(TransicionNoValidaException.class, () -> e.resolver("Prueba", s.ahora()));
    }

    @Test @DisplayName("CB08 Resuelto es final: rechaza toda operación")
    void resueltoFinal() {
        e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); e.resolver("Prueba", s.ahora());
        assertFalse(e.permiteDerivacion());
        assertThrows(TransicionNoValidaException.class, () -> e.derivar(s.secretaria, "Prueba", s.ahora()));
        assertThrows(TransicionNoValidaException.class, () -> e.observar("x", "Prueba", s.ahora()));
        assertThrows(TransicionNoValidaException.class, () -> e.subsanar("x", "Prueba", s.ahora()));
        assertThrows(TransicionNoValidaException.class, () -> e.resolver("Prueba", s.ahora()));
    }

    @Test @DisplayName("CB09 fechaLímite = recepción + plazo del trámite; días restantes")
    void plazos() {
        assertEquals(LocalDate_of(2026, 12, 25), e.calcularFechaLimite());
        assertEquals(15, e.calcularDiasRestantes(java.time.LocalDate.of(2026, 12, 10)));
        assertEquals(-2, e.calcularDiasRestantes(java.time.LocalDate.of(2026, 12, 27)));
    }
    private static java.time.LocalDate LocalDate_of(int a, int m, int d) { return java.time.LocalDate.of(a, m, d); }

    @Test @DisplayName("CB18 RNF01 Cada operación deja su movimiento en el historial (derivar, observar, subsanar, resolver)")
    void cadaOperacionRegistraMovimiento() {
        e.derivar(s.serviciosPublicos, "Rosa", s.ahora());
        e.observar("Falta DNI", "Jorge", s.ahora());
        e.subsanar("Se adjuntó DNI", "Jorge", s.ahora());
        e.resolver("Jorge", s.ahora());
        assertEquals(4, e.getHistorial().size());
        assertEquals("Observado", e.getHistorial().get(1).estadoNuevo());
        assertEquals("En trámite", e.getHistorial().get(2).estadoNuevo());
        assertEquals("Resuelto", e.getHistorial().get(3).estadoNuevo());
        assertThrows(TransicionNoValidaException.class, () -> e.derivar(s.secretaria, "Jorge", s.ahora()));
        assertEquals(4, e.getHistorial().size());                    // una transición rechazada no deja movimiento
    }
}
