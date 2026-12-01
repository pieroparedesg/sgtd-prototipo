package pe.edu.unmsm.sgtd;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba de la API REST que usa el ESP32-CAM, contra la base H2 con los datos de ejemplo. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class IoTApiIntegracionTest {
    @Autowired MockMvc mvc;

    @Test @DisplayName("IA01 Sin token válido la API responde 401")
    void sinToken() throws Exception {
        mvc.perform(get("/api/iot/led")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/iot/led").header("X-Device-Token", "otro")).andExpect(status().isUnauthorized());
    }

    @Test @DisplayName("IA02 El LED se enciende: EXP-2026-0004 vence en 2 días")
    void led() throws Exception {
        mvc.perform(get("/api/iot/led").header("X-Device-Token", "token-de-prueba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encender").value(true))
                .andExpect(jsonPath("$.masUrgente").value("EXP-2026-0004"));
    }

    @Test @DisplayName("IA03 Recepción por QR de EXP-2026-0004 en Servicios Públicos")
    void recepcion() throws Exception {
        mvc.perform(post("/api/iot/recepcion").header("X-Device-Token", "token-de-prueba")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"EXP-2026-0004\",\"area\":\"Servicios Públicos\",\"dispositivo\":\"ESP32-CAM-01\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("REGISTRADA"));
    }

    @Test @DisplayName("IA04 QR de un expediente que no existe responde 404; en otra área, 409")
    void errores() throws Exception {
        mvc.perform(post("/api/iot/recepcion").header("X-Device-Token", "token-de-prueba")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"EXP-0000\",\"area\":\"Servicios Públicos\",\"dispositivo\":\"ESP32-CAM-01\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/iot/recepcion").header("X-Device-Token", "token-de-prueba")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"EXP-2026-0004\",\"area\":\"Secretaría General\",\"dispositivo\":\"ESP32-CAM-01\"}"))
                .andExpect(status().isConflict());
    }
}
