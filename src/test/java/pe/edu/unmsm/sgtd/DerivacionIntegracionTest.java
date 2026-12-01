package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.EstadoEnvio;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.Funcionario;
import pe.edu.unmsm.sgtd.infraestructura.CanalSimulado;
import pe.edu.unmsm.sgtd.persistencia.AreaJpa;
import pe.edu.unmsm.sgtd.persistencia.Catalogo;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.servicio.CodigoError;
import pe.edu.unmsm.sgtd.servicio.ErrorDerivacionException;
import pe.edu.unmsm.sgtd.servicio.ResultadoDerivacion;
import pe.edu.unmsm.sgtd.servicio.ServicioDerivacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

/** Prueba de integración: núcleo + JPA + base de datos (H2 en memoria, perfil "test"). Cada prueba se revierte al terminar. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DerivacionIntegracionTest {
    @Autowired ServicioDerivacion servicio;
    @Autowired IRepositorioExpedientes expedientes;
    @Autowired IRepositorioNotificaciones notificaciones;
    @Autowired CanalSimulado canal;
    @Autowired Catalogo catalogo;
    @Autowired AreaJpa areas;

    @BeforeEach void canalDisponible() { canal.setDisponible(true); }

    private Funcionario operador() { return responsable("Mesa de Partes"); }
    private Funcionario responsable(String area) { return catalogo.area(areas.findByNombre(area).orElseThrow()).getResponsable(); }

    @Test @DisplayName("CI01 Flujo básico persistido: deriva, guarda el movimiento y registra la notificación enviada")
    void flujoBasico() {
        ResultadoDerivacion r = servicio.derivarExpediente("EXP-2026-0001", operador());
        assertEquals("Servicios Públicos", r.areaDestino().getNombre());
        assertFalse(r.notificacionPendiente());
        Expediente e = expedientes.buscarPorNumero("EXP-2026-0001").orElseThrow();
        assertEquals("En trámite", e.getEstado().getNombre());
        assertEquals("Servicios Públicos", e.getAreaActual().getNombre());
        assertEquals(1, e.getHistorial().size());
        assertTrue(notificaciones.todas().stream().anyMatch(n ->
                n.getNumeroExpediente().equals("EXP-2026-0001") && n.getEstadoEnvio() == EstadoEnvio.ENVIADA));
    }

    @Test @DisplayName("CI02 FA02 persistido: con el canal caído la derivación se guarda y la notificación queda PENDIENTE")
    void canalCaido() {
        canal.setDisponible(false);
        ResultadoDerivacion r = servicio.derivarExpediente("EXP-2026-0002", operador());
        assertTrue(r.notificacionPendiente());
        assertEquals("En trámite", expedientes.buscarPorNumero("EXP-2026-0002").orElseThrow().getEstado().getNombre());
        assertTrue(notificaciones.pendientes().stream().anyMatch(n -> n.getNumeroExpediente().equals("EXP-2026-0002")
                && n.getIntentos() == 1));   // el primer intento queda registrado en la base
    }

    @Test @DisplayName("CI03 FE01 persistido: un expediente Observado no se deriva")
    void observado() {
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class,
                () -> servicio.derivarExpediente("EXP-2026-0005", operador()));
        assertEquals(CodigoError.ESTADO_NO_VALIDO, ex.getCodigo());
    }

    @Test @DisplayName("CI04 FE02 persistido: fin de la ruta, sin regla vigente")
    void sinRegla() {
        ErrorDerivacionException ex = assertThrows(ErrorDerivacionException.class,
                () -> servicio.derivarExpediente("EXP-2026-0007", responsable("Secretaría General")));
        assertEquals(CodigoError.REGLA_NO_DISPONIBLE, ex.getCodigo());
    }

    @Test @DisplayName("CI05 FA01 persistido: re-derivación conserva En trámite y agrega un movimiento")
    void reDerivacion() {
        servicio.derivarExpediente("EXP-2026-0004", responsable("Servicios Públicos"));   // la re-deriva su área
        Expediente e = expedientes.buscarPorNumero("EXP-2026-0004").orElseThrow();
        assertEquals("Secretaría General", e.getAreaActual().getNombre());
        assertEquals("En trámite", e.getEstado().getNombre());
        assertEquals(2, e.getHistorial().size());
    }

    @Test @DisplayName("CI06 FA01 por el área: Licencias re-deriva EXP-2026-0009 (con opinión legal) a Asesoría Legal")
    void areaReDeriva() {
        ResultadoDerivacion r = servicio.derivarExpediente("EXP-2026-0009", responsable("Licencias y Fiscalización"));
        assertEquals("Asesoría Legal", r.areaDestino().getNombre());
        Expediente e = expedientes.buscarPorNumero("EXP-2026-0009").orElseThrow();
        assertEquals("Carlos Mendoza Rojas", e.getHistorial().get(e.getHistorial().size() - 1).realizadoPor());
    }
}
