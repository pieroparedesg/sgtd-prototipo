package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** RF13: autenticación por formulario y autorización por rol (MESA_PARTES deriva; AREA solo consulta). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class SeguridadTest {
    static final String MESA = "rosa@muni-losolivos.example";
    static final String AREA = "carlos@muni-losolivos.example";
    static final String DERIVAR = "/expedientes/EXP-2026-0001/derivar";

    @Autowired MockMvc mvc;
    @Autowired IRepositorioExpedientes expedientes;

    @Test @DisplayName("SE01 Sin iniciar sesión, las páginas redirigen al login")
    void sinLoginRedirige() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get("/notificaciones")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(post(DERIVAR).with(csrf())).andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test @DisplayName("SE02 El login con contraseña BCrypt correcta autentica; con una incorrecta, no")
    void login() throws Exception {
        mvc.perform(formLogin().user(MESA).password("Mesa2026!")).andExpect(authenticated().withUsername(MESA)).andExpect(redirectedUrl("/"));
        mvc.perform(formLogin().user(MESA).password("incorrecta")).andExpect(redirectedUrl("/login?error"));
    }

    @Test @WithUserDetails(AREA) @DisplayName("SE03 AREA consulta, pero no deriva un expediente de otra área (AREA_NO_AUTORIZADA)")
    void areaNoDeriva(CapturedOutput salida) throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/expedientes/EXP-2026-0001")).andExpect(status().isOk());
        mvc.perform(post(DERIVAR).with(csrf())).andExpect(redirectedUrl("/expedientes/EXP-2026-0001"))
                .andExpect(flash().attribute("error", containsString("AREA_NO_AUTORIZADA")));
        assertEquals("Registrado", expedientes.buscarPorNumero("EXP-2026-0001").orElseThrow().getEstado().getNombre());
        assertTrue(salida.getOut().contains("ACCESO_DENEGADO usuario=" + AREA));       // RNF02: queda registrado
    }

    @Test @WithUserDetails(MESA) @DisplayName("SE04 MESA_PARTES deriva y el historial registra al usuario autenticado")
    void mesaDeriva() throws Exception {
        mvc.perform(post(DERIVAR).with(csrf())).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/expedientes/EXP-2026-0001"));
        Expediente e = expedientes.buscarPorNumero("EXP-2026-0001").orElseThrow();
        assertEquals("En trámite", e.getEstado().getNombre());
        assertEquals("Rosa Quispe Huamán", e.getHistorial().get(0).realizadoPor());
    }

    @Test @DisplayName("SE05 La API IoT no pide login: solo el token del dispositivo")
    void apiIotSinLogin() throws Exception {
        mvc.perform(get("/api/iot/led")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/iot/led").header("X-Device-Token", "token-de-prueba")).andExpect(status().isOk());
    }

    @Test @WithUserDetails(AREA) @DisplayName("SE06 FA01 AREA re-deriva un expediente de su propia área")
    void areaDerivaLoSuyo() throws Exception {
        mvc.perform(post("/expedientes/EXP-2026-0009/derivar").with(csrf())).andExpect(flash().attribute("ok", containsString("Asesoría Legal")));
        Expediente e = expedientes.buscarPorNumero("EXP-2026-0009").orElseThrow();
        assertEquals("Asesoría Legal", e.getAreaActual().getNombre());
        assertEquals("Carlos Mendoza Rojas", e.getHistorial().get(e.getHistorial().size() - 1).realizadoPor());
    }

    @Test @WithUserDetails(AREA) @DisplayName("SE07 RNF02 Una operación sin permiso de rol responde 403 y queda registrada")
    void denegadoSeRegistra(CapturedOutput salida) throws Exception {
        mvc.perform(post("/plazos/verificar").with(csrf())).andExpect(status().isForbidden());
        assertTrue(salida.getOut().contains("ACCESO_DENEGADO usuario=" + AREA + " recurso=POST /plazos/verificar"));
    }
}
