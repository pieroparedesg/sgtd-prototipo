package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.infraestructura.EscenarioDemo;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Caja blanca de la cola de pendientes (RNF10): 3 reintentos, uno cada 5 minutos. */
class ColaNotificacionesTest {
    EscenarioDemo s;
    @BeforeEach void preparar() { s = new EscenarioDemo(); s.canal.setDisponible(false); s.nuevoExpediente("EXP-300", s.reclamo, false); s.servicio.derivarExpediente("EXP-300", s.operador); }

    private Notificacion pendiente() { return s.notificaciones.todas().get(0); }

    @Test @DisplayName("CB14 No se reintenta antes de los 5 minutos")
    void antesDeTiempo() {
        s.reloj.avanzar(Duration.ofMinutes(4));
        assertEquals(0, s.cola.procesarPendientes(s.canal));
        assertEquals(0, pendiente().getReintentos());
    }

    @Test @DisplayName("CB15 Si el canal vuelve en el reintento, la notificación pasa a ENVIADA")
    void reintentoExitoso() {
        s.canal.setDisponible(true);
        s.reloj.avanzar(Duration.ofMinutes(5));
        assertEquals(1, s.cola.procesarPendientes(s.canal));
        assertEquals(EstadoEnvio.ENVIADA, pendiente().getEstadoEnvio());
        assertEquals(2, pendiente().getIntentos());
    }

    @Test @DisplayName("CB16 Tras 3 reintentos fallidos (cada 5 min) pasa a FALLIDA")
    void tresReintentosFallan() {
        for (int i = 1; i <= 3; i++) {
            s.reloj.avanzar(Duration.ofMinutes(5));
            s.cola.procesarPendientes(s.canal);
            assertEquals(i, pendiente().getReintentos());
        }
        assertEquals(EstadoEnvio.FALLIDA, pendiente().getEstadoEnvio());
        assertEquals(4, pendiente().getIntentos());   // 1 intento inicial + 3 reintentos
        s.reloj.avanzar(Duration.ofMinutes(5));
        s.cola.procesarPendientes(s.canal);
        assertEquals(3, pendiente().getReintentos()); // ya no se reintenta
    }

    @Test @DisplayName("CB17 La derivación sigue vigente aunque la notificación falle")
    void derivacionNoSeRevierte() {
        assertEquals("En trámite", s.expedientes.buscarPorNumero("EXP-300").orElseThrow().getEstado().getNombre());
    }
}
