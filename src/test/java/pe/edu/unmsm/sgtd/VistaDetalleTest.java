package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Vista del detalle: el área de destino prevista se muestra antes de confirmar, sin derivar (solo lectura). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VistaDetalleTest {
    static final String MESA = "rosa@muni-losolivos.example";
    static final String AREA = "carlos@muni-losolivos.example";

    @Autowired MockMvc mvc;
    @Autowired IRepositorioExpedientes expedientes;

    @Test @WithUserDetails(MESA) @DisplayName("VD01 Registrado en Mesa de Partes: muestra el destino de la regla y no cambia el expediente")
    void destinoPrevistoSinDerivar() throws Exception {
        Expediente antes = expedientes.buscarPorNumero("EXP-2026-0001").orElseThrow();
        int movimientos = antes.getHistorial().size();
        mvc.perform(get("/expedientes/EXP-2026-0001")).andExpect(status().isOk())
                .andExpect(model().attribute("destinoPrevisto", "Servicios Públicos"));
        Expediente despues = expedientes.buscarPorNumero("EXP-2026-0001").orElseThrow();
        assertEquals("Registrado", despues.getEstado().getNombre());
        assertEquals("Mesa de Partes", despues.getAreaActual().getNombre());
        assertEquals(movimientos, despues.getHistorial().size());
    }

    @Test @WithUserDetails(AREA) @DisplayName("VD02 FA01 licencia con opinión legal: el destino previsto es Asesoría Legal")
    void destinoPrevistoLicencia() throws Exception {
        mvc.perform(get("/expedientes/EXP-2026-0009")).andExpect(model().attribute("destinoPrevisto", "Asesoría Legal"));
    }

    @Test @WithUserDetails(AREA) @DisplayName("VD03 FE02 sin regla vigente y FE01 Observado: no hay destino previsto")
    void sinDestinoPrevisto() throws Exception {
        mvc.perform(get("/expedientes/EXP-2026-0008")).andExpect(model().attribute("destinoPrevisto", nullValue()));
        mvc.perform(get("/expedientes/EXP-2026-0005")).andExpect(model().attribute("destinoPrevisto", nullValue()));
    }
}
