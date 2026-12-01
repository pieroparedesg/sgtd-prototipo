package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.infraestructura.EscenarioDemo;
import pe.edu.unmsm.sgtd.servicio.CodigoError;
import pe.edu.unmsm.sgtd.servicio.ErrorDerivacionException;
import pe.edu.unmsm.sgtd.servicio.IndicadorPlazos;
import pe.edu.unmsm.sgtd.servicio.ResultadoRecepcion.Estado;
import pe.edu.unmsm.sgtd.servicio.ServicioRecepcion;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Caja negra: valores límite y particiones de equivalencia.
 * Hoy = 10/12/2026. Plazos: reclamo y licencia 15 días, acceso a la información 10 días. Umbral de alerta: 3 días.
 */
class LimitesTest {
    EscenarioDemo s;
    ServicioRecepcion recepcion;
    IndicadorPlazos indicador;

    @BeforeEach void preparar() {
        s = new EscenarioDemo();
        recepcion = new ServicioRecepcion(s.expedientes, s.reloj);
        indicador = new IndicadorPlazos(s.expedientes, s.reloj);
    }

    /** Crea un expediente En trámite en Servicios Públicos con exactamente 'dias' días restantes (trámite de 15 días). */
    private void conDiasRestantes(String num, int dias) {
        LocalDate recepcionFecha = LocalDate.of(2026, 12, 10).plusDays(dias - 15);
        Expediente e = s.nuevoExpediente(num, s.reclamo, false, recepcionFecha);
        e.derivar(s.serviciosPublicos, "Prueba", s.ahora()); s.expedientes.guardar(e);
    }

    // ---- Umbral de alerta de plazo (3 días): valores 4 | 3 | 0 | -1
    @Test @DisplayName("VL01 Plazo en el límite del umbral (3 días): genera alerta")
    void umbralExacto() { conDiasRestantes("EXP-600", 3); assertEquals(1, s.timer.verificarPlazos().size()); }

    @Test @DisplayName("VL02 Un día por encima del umbral (4 días): no genera alerta")
    void sobreElUmbral() { conDiasRestantes("EXP-601", 4); assertTrue(s.timer.verificarPlazos().isEmpty()); }

    @Test @DisplayName("VL03 Vence hoy (0 días): genera alerta")
    void venceHoy() {
        conDiasRestantes("EXP-602", 0);
        assertEquals(0, s.timer.verificarPlazos().get(0).diasRestantes());
    }

    @Test @DisplayName("VL04 Venció ayer (-1 día): genera alerta con -1")
    void venceAyer() {
        conDiasRestantes("EXP-603", -1);
        assertEquals(-1, s.timer.verificarPlazos().get(0).diasRestantes());
    }

    @Test @DisplayName("VL05 El LED usa el mismo umbral: 3 días enciende, 4 días no")
    void ledUmbral() {
        conDiasRestantes("EXP-604", 4);
        assertFalse(indicador.consultar(null).encender());
        conDiasRestantes("EXP-605", 3);
        assertTrue(indicador.consultar(null).encender());
    }

    // ---- Partición por tipo de trámite: fecha límite = recepción + plazo propio
    @Test @DisplayName("VL06 Cada tipo de trámite tiene su plazo: licencia 15, reclamo 15, acceso 10 días")
    void plazoPorTipo() {
        LocalDate hoy = LocalDate.of(2026, 12, 10);
        assertEquals(15, s.nuevoExpediente("EXP-610", s.licencia, false, hoy).calcularDiasRestantes(hoy));
        assertEquals(15, s.nuevoExpediente("EXP-611", s.reclamo, false, hoy).calcularDiasRestantes(hoy));
        assertEquals(10, s.nuevoExpediente("EXP-612", s.acceso, false, hoy).calcularDiasRestantes(hoy));
    }

    // ---- Cola de reintentos: 4:59 | 5:00 | tercer reintento
    @Test @DisplayName("VL07 Reintento a los 4 min 59 s: no; a los 5 min exactos: sí")
    void limiteCincoMinutos() {
        s.canal.setDisponible(false);
        s.nuevoExpediente("EXP-620", s.reclamo, false);
        s.servicio.derivarExpediente("EXP-620", s.operador);
        s.reloj.avanzar(Duration.ofSeconds(299));
        assertEquals(0, s.notificaciones.todas().get(0).getReintentos() + s.cola.procesarPendientes(s.canal));
        s.reloj.avanzar(Duration.ofSeconds(1));
        s.cola.procesarPendientes(s.canal);
        assertEquals(1, s.notificaciones.todas().get(0).getReintentos());
    }

    @Test @DisplayName("VL08 Tras el segundo reintento fallido sigue PENDIENTE; tras el tercero pasa a FALLIDA")
    void limiteReintentos() {
        s.canal.setDisponible(false);
        s.nuevoExpediente("EXP-621", s.reclamo, false);
        s.servicio.derivarExpediente("EXP-621", s.operador);
        for (int i = 0; i < 2; i++) { s.reloj.avanzar(Duration.ofMinutes(5)); s.cola.procesarPendientes(s.canal); }
        assertEquals(EstadoEnvio.PENDIENTE, s.notificaciones.todas().get(0).getEstadoEnvio());
        s.reloj.avanzar(Duration.ofMinutes(5)); s.cola.procesarPendientes(s.canal);
        assertEquals(EstadoEnvio.FALLIDA, s.notificaciones.todas().get(0).getEstadoEnvio());
    }

    // ---- Entradas inválidas (partición: número vacío, solo espacios, mal formado)
    @Test @DisplayName("VL09 Número de expediente vacío, en blanco o inexistente: EXPEDIENTE_NO_ENCONTRADO")
    void numerosInvalidos() {
        for (String n : new String[] {"", "   ", "EXP-9999"}) {
            ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente(n, s.operador));
            assertEquals(CodigoError.EXPEDIENTE_NO_ENCONTRADO, ex.getCodigo());
        }
    }

    // ---- Lectura del QR: el lector puede devolver espacios o salto de línea
    @Test @DisplayName("VL10 QR con espacio o salto de línea al final se reconoce")
    void qrConEspacios() {
        conDiasRestantes("EXP-630", 10);
        assertEquals(Estado.REGISTRADA, recepcion.registrarRecepcion(" EXP-630\n", "Servicios Públicos", "ESP32-CAM-01").estado());
    }

    @Test @DisplayName("VL11 QR nulo o vacío: no encontrado, sin errores")
    void qrNuloVacio() {
        assertEquals(Estado.NO_ENCONTRADO, recepcion.registrarRecepcion(null, "Servicios Públicos", "ESP32-CAM-01").estado());
        assertEquals(Estado.NO_ENCONTRADO, recepcion.registrarRecepcion("", "Servicios Públicos", "ESP32-CAM-01").estado());
    }

    @Test @DisplayName("VL12 LED con área en blanco equivale a todas las áreas")
    void areaEnBlanco() {
        conDiasRestantes("EXP-631", 2);
        assertTrue(indicador.consultar("").encender());
        assertTrue(indicador.consultar("  ").encender());
    }
}
