package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.estado.*;
import pe.edu.unmsm.sgtd.infraestructura.EscenarioDemo;
import pe.edu.unmsm.sgtd.servicio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de caja negra del CU "Derivar expediente y notificar al destinatario" (flujo básico, alternos y excepciones). */
class ServicioDerivacionTest {
    EscenarioDemo s;

    @BeforeEach void preparar() { s = new EscenarioDemo(); }

    private Expediente actual(String n) { return s.expedientes.buscarPorNumero(n).orElseThrow(); }

    @Test @DisplayName("CP01 Flujo básico: reclamo Registrado se deriva a Servicios Públicos y se notifica")
    void flujoBasico() {
        s.nuevoExpediente("EXP-001", s.reclamo, false);
        ResultadoDerivacion r = s.servicio.derivarExpediente("EXP-001", s.operador);
        assertEquals("Servicios Públicos", r.areaDestino().getNombre());
        assertEquals("En trámite", r.estadoNuevo());
        assertFalse(r.notificacionPendiente());
        Expediente e = actual("EXP-001");
        assertEquals("En trámite", e.getEstado().getNombre());
        assertEquals(s.serviciosPublicos, e.getAreaActual());
        assertEquals(1, e.getHistorial().size());
        assertEquals("Registrado", e.getHistorial().get(0).estadoAnterior());
        assertEquals("En trámite", e.getHistorial().get(0).estadoNuevo());
        assertEquals(1, s.canal.getEntregados().size());
        assertTrue(s.canal.getEntregados().get(0).contains("Jorge Salazar Díaz"));
    }

    @Test @DisplayName("CP02 Acceso a la información pública se deriva directo a Secretaría General")
    void accesoDirecto() {
        s.nuevoExpediente("EXP-002", s.acceso, false);
        assertEquals("Secretaría General", s.servicio.derivarExpediente("EXP-002", s.operador).areaDestino().getNombre());
    }

    @Test @DisplayName("CP03 Licencia sin opinión legal: Mesa de Partes → Licencias y Fiscalización")
    void licenciaSinOpinion() {
        s.nuevoExpediente("EXP-003", s.licencia, false);
        assertEquals("Licencias y Fiscalización", s.servicio.derivarExpediente("EXP-003", s.operador).areaDestino().getNombre());
    }

    @Test @DisplayName("CP04 FA01 Re-derivación: expediente En trámite conserva el estado y suma un movimiento")
    void reDerivacion() {
        s.nuevoExpediente("EXP-004", s.reclamo, false);
        s.servicio.derivarExpediente("EXP-004", s.operador);
        ResultadoDerivacion r = s.servicio.derivarExpediente("EXP-004", s.de(s.serviciosPublicos));   // la re-deriva su área
        assertEquals("Secretaría General", r.areaDestino().getNombre());
        Expediente e = actual("EXP-004");
        assertEquals("En trámite", e.getEstado().getNombre());
        assertEquals(2, e.getHistorial().size());
        assertEquals("En trámite", e.getHistorial().get(1).estadoAnterior());
    }

    @Test @DisplayName("CP05 FA02 Canal no disponible: la derivación se mantiene y la notificación queda pendiente")
    void canalNoDisponible() {
        s.canal.setDisponible(false);
        s.nuevoExpediente("EXP-005", s.reclamo, false);
        ResultadoDerivacion r = s.servicio.derivarExpediente("EXP-005", s.operador);
        assertTrue(r.notificacionPendiente());
        assertEquals("En trámite", actual("EXP-005").getEstado().getNombre());
        assertEquals(1, actual("EXP-005").getHistorial().size());
        assertEquals(1, s.notificaciones.pendientes().size());
        assertEquals(0, s.canal.getEntregados().size());
    }

    @Test @DisplayName("CP06 FE01 Expediente Observado no puede derivarse")
    void estadoObservado() {
        s.nuevoExpediente("EXP-006", s.reclamo, false);
        s.servicio.derivarExpediente("EXP-006", s.operador);
        Expediente e = actual("EXP-006"); e.observar("Falta copia del DNI", "Prueba", s.ahora()); s.expedientes.guardar(e);
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-006", s.operador));
        assertEquals(CodigoError.ESTADO_NO_VALIDO, ex.getCodigo());
        assertEquals(2, actual("EXP-006").getHistorial().size());   // derivación + observación; el rechazo no agrega nada
    }

    @Test @DisplayName("CP07 FE01 Expediente Resuelto no puede derivarse")
    void estadoResuelto() {
        s.nuevoExpediente("EXP-007", s.reclamo, false);
        s.servicio.derivarExpediente("EXP-007", s.operador);
        Expediente e = actual("EXP-007"); e.resolver("Prueba", s.ahora()); s.expedientes.guardar(e);
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-007", s.operador));
        assertEquals(CodigoError.ESTADO_NO_VALIDO, ex.getCodigo());
    }

    @Test @DisplayName("CP08 FE02 Sin regla vigente (fin de la ruta): no se deriva")
    void sinRegla() {
        s.nuevoExpediente("EXP-008", s.acceso, false);
        s.servicio.derivarExpediente("EXP-008", s.operador);   // ya está en Secretaría General, sin paso siguiente
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-008", s.de(s.secretaria)));
        assertEquals(CodigoError.REGLA_NO_DISPONIBLE, ex.getCodigo());
        assertEquals(1, actual("EXP-008").getHistorial().size());
    }

    @Test @DisplayName("CP09 FE02 Licencia sin opinión legal no pasa a Asesoría Legal")
    void licenciaSinPasoLegal() {
        s.nuevoExpediente("EXP-009", s.licencia, false);
        s.servicio.derivarExpediente("EXP-009", s.operador);
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-009", s.de(s.licencias)));
        assertEquals(CodigoError.REGLA_NO_DISPONIBLE, ex.getCodigo());
    }

    @Test @DisplayName("CP10 Licencia con opinión legal sí pasa a Asesoría Legal")
    void licenciaConOpinionLegal() {
        s.nuevoExpediente("EXP-010", s.licencia, true);
        s.servicio.derivarExpediente("EXP-010", s.operador);
        assertEquals("Asesoría Legal", s.servicio.derivarExpediente("EXP-010", s.de(s.licencias)).areaDestino().getNombre());
    }

    @Test @DisplayName("CP11 FE03 Error al confirmar: se revierte y no queda derivación incompleta")
    void errorAlConfirmar() {
        s.nuevoExpediente("EXP-011", s.reclamo, false);
        s.transaccion.setFallarAlConfirmar(true);
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-011", s.operador));
        assertEquals(CodigoError.ERROR_DERIVACION, ex.getCodigo());
        Expediente e = actual("EXP-011");
        assertEquals("Registrado", e.getEstado().getNombre());
        assertEquals(s.mesaPartes, e.getAreaActual());
        assertEquals(0, e.getHistorial().size());
        assertEquals(0, s.canal.getEntregados().size());
    }

    @Test @DisplayName("CP13 FE03 revierte la transacción (se invoca la reversión exactamente una vez)")
    void errorAlConfirmarRevierte() {
        s.nuevoExpediente("EXP-013", s.reclamo, false);
        s.transaccion.setFallarAlConfirmar(true);
        assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-013", s.operador));
        assertEquals(1, s.transaccion.getReversiones());
    }

    @Test @DisplayName("CP14 Falla inesperada de un observador posterior al commit: la derivación se mantiene y queda pendiente")
    void observadorPosteriorFalla() {
        s.nuevoExpediente("EXP-014", s.reclamo, false);
        s.servicio.agregarObservador(new pe.edu.unmsm.sgtd.observador.ObservadorDerivacion() {
            @Override public void alDerivar(pe.edu.unmsm.sgtd.dominio.EventoDerivacion ev) { throw new IllegalStateException("cola caída"); }
        });
        pe.edu.unmsm.sgtd.servicio.ResultadoDerivacion r = s.servicio.derivarExpediente("EXP-014", s.operador);
        assertTrue(r.notificacionPendiente());
        assertEquals("En trámite", actual("EXP-014").getEstado().getNombre());
        assertEquals(0, s.transaccion.getReversiones());
    }

    @Test @DisplayName("CP12 Expediente inexistente")
    void noExiste() {
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-999", s.operador));
        assertEquals(CodigoError.EXPEDIENTE_NO_ENCONTRADO, ex.getCodigo());
    }

    @Test @DisplayName("CP15 Un funcionario de otra área no puede derivar el expediente: AREA_NO_AUTORIZADA, sin cambios")
    void otraArea() {
        s.nuevoExpediente("EXP-015", s.reclamo, false);
        s.servicio.derivarExpediente("EXP-015", s.operador);                    // queda en Servicios Públicos
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class,
                () -> s.servicio.derivarExpediente("EXP-015", s.operador));      // Mesa de Partes ya no lo tiene
        assertEquals(CodigoError.AREA_NO_AUTORIZADA, ex.getCodigo());
        assertEquals(s.serviciosPublicos, actual("EXP-015").getAreaActual());
        assertEquals(1, actual("EXP-015").getHistorial().size());
    }

    @Test @DisplayName("CP16 RNF09 Canal lento: la derivación responde dentro del límite y la notificación queda pendiente")
    void canalLento() {
        EscenarioDemo lento = new EscenarioDemo(java.time.Duration.ofMillis(300));
        lento.canal.setDemoraMs(1500);
        lento.nuevoExpediente("EXP-016", lento.reclamo, false);
        long inicio = System.nanoTime();
        ResultadoDerivacion r = lento.servicio.derivarExpediente("EXP-016", lento.operador);
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        assertTrue(ms < 1000, "La derivación tardó " + ms + " ms");
        assertTrue(r.notificacionPendiente());
        assertEquals("En trámite", lento.expedientes.buscarPorNumero("EXP-016").orElseThrow().getEstado().getNombre());
        assertEquals(1, lento.notificaciones.pendientes().size());       // guardada antes del intento: no se pierde
    }

    @Test @DisplayName("CP17 Un funcionario sin área asignada no puede derivar: AREA_NO_AUTORIZADA")
    void funcionarioSinArea() {
        s.nuevoExpediente("EXP-017", s.reclamo, false);
        Funcionario sinArea = new Funcionario("Cuenta sin área", "sinarea@muni-losolivos.example", "Funcionario", null);
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class, () -> s.servicio.derivarExpediente("EXP-017", sinArea));
        assertEquals(CodigoError.AREA_NO_AUTORIZADA, ex.getCodigo());
        assertEquals("Registrado", actual("EXP-017").getEstado().getNombre());
    }
}
