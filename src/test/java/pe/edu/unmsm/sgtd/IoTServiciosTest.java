package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.infraestructura.EscenarioDemo;
import pe.edu.unmsm.sgtd.servicio.IndicadorPlazos;
import pe.edu.unmsm.sgtd.servicio.ResultadoRecepcion;
import pe.edu.unmsm.sgtd.servicio.ResultadoRecepcion.Estado;
import pe.edu.unmsm.sgtd.servicio.ServicioRecepcion;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de los servicios que consume el dispositivo IoT (ESP32-CAM). Hoy = 10/12/2026. */
class IoTServiciosTest {
    EscenarioDemo s;
    ServicioRecepcion recepcion;
    IndicadorPlazos indicador;

    @BeforeEach void preparar() {
        s = new EscenarioDemo();
        recepcion = new ServicioRecepcion(s.expedientes, s.reloj);
        indicador = new IndicadorPlazos(s.expedientes, s.reloj);
    }

    private Expediente enTramite(String num, LocalDate recepcionFecha) {
        Expediente e = s.nuevoExpediente(num, s.reclamo, false, recepcionFecha);
        e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); s.expedientes.guardar(e);
        return e;
    }

    @Test @DisplayName("IO01 Recepción por QR: registra el movimiento sin cambiar estado ni área")
    void recepcionOk() {
        enTramite("EXP-500", LocalDate.of(2026, 12, 9));
        ResultadoRecepcion r = recepcion.registrarRecepcion("EXP-500", "Servicios Públicos", "ESP32-CAM-01");
        assertEquals(Estado.REGISTRADA, r.estado());
        Expediente e = s.expedientes.buscarPorNumero("EXP-500").orElseThrow();
        assertEquals("En trámite", e.getEstado().getNombre());
        assertEquals("Servicios Públicos", e.getAreaActual().getNombre());
        assertEquals(ServicioRecepcion.ACCION, e.getHistorial().get(e.getHistorial().size() - 1).accion());
    }

    @Test @DisplayName("IO02 QR de un expediente inexistente")
    void noExiste() {
        assertEquals(Estado.NO_ENCONTRADO, recepcion.registrarRecepcion("EXP-999", "Servicios Públicos", "ESP32-CAM-01").estado());
    }

    @Test @DisplayName("IO03 QR leído en un área que no es la del expediente")
    void areaIncorrecta() {
        enTramite("EXP-501", LocalDate.of(2026, 12, 9));
        assertEquals(Estado.AREA_INCORRECTA, recepcion.registrarRecepcion("EXP-501", "Secretaría General", "ESP32-CAM-02").estado());
    }

    @Test @DisplayName("IO04 Solo se recibe un expediente En trámite")
    void estadoNoValido() {
        s.nuevoExpediente("EXP-502", s.reclamo, false, LocalDate.of(2026, 12, 9));   // Registrado, en Mesa de Partes
        assertEquals(Estado.ESTADO_NO_VALIDO, recepcion.registrarRecepcion("EXP-502", "Mesa de Partes", "ESP32-CAM-03").estado());
    }

    @Test @DisplayName("IO05 Una lectura repetida del mismo QR no duplica el movimiento")
    void lecturaRepetida() {
        enTramite("EXP-503", LocalDate.of(2026, 12, 9));
        recepcion.registrarRecepcion("EXP-503", "Servicios Públicos", "ESP32-CAM-01");
        assertEquals(Estado.YA_REGISTRADA, recepcion.registrarRecepcion("EXP-503", "Servicios Públicos", "ESP32-CAM-01").estado());
        assertEquals(1, s.expedientes.buscarPorNumero("EXP-503").orElseThrow().getHistorial().stream()
                .filter(m -> m.accion().equals(ServicioRecepcion.ACCION)).count());                     // solo la primera lectura
    }

    @Test @DisplayName("IO06 LED apagado cuando todos los plazos están holgados")
    void ledApagado() {
        enTramite("EXP-504", LocalDate.of(2026, 12, 10));
        IndicadorPlazos.Estado e = indicador.consultar(null);
        assertFalse(e.encender());
        assertEquals(0, e.porVencer());
    }

    @Test @DisplayName("IO07 LED encendido con un expediente por vencer; informa el más urgente")
    void ledEncendido() {
        enTramite("EXP-505", LocalDate.of(2026, 11, 27));   // límite 12/12 → 2 días
        enTramite("EXP-506", LocalDate.of(2026, 11, 26));   // límite 11/12 → 1 día
        IndicadorPlazos.Estado e = indicador.consultar(null);
        assertTrue(e.encender());
        assertEquals(2, e.porVencer());
        assertEquals("EXP-506", e.masUrgente());
        assertEquals(1L, e.diasMasUrgente().longValue());
    }

    @Test @DisplayName("IO08 Un expediente vencido cuenta como vencido y mantiene el LED encendido")
    void ledVencido() {
        enTramite("EXP-507", LocalDate.of(2026, 11, 20));   // límite 05/12 → -5
        IndicadorPlazos.Estado e = indicador.consultar(null);
        assertTrue(e.encender());
        assertEquals(1, e.vencidos());
        assertEquals(-5L, e.diasMasUrgente().longValue());
    }

    @Test @DisplayName("IO09 El LED de un área solo considera sus expedientes")
    void ledPorArea() {
        enTramite("EXP-508", LocalDate.of(2026, 11, 27));   // en Servicios Públicos
        assertTrue(indicador.consultar("Servicios Públicos").encender());
        assertFalse(indicador.consultar("Secretaría General").encender());
    }
}
