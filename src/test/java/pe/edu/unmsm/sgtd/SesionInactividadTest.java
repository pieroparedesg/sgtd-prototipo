package pe.edu.unmsm.sgtd;

import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RNF03: cierre de sesión por inactividad. MockMvc no tiene contenedor de servlets que venza las sesiones, así que
 * la expiración se simula como lo hace Tomcat: el navegador envía el id de una sesión que ya no es válida.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SesionInactividadTest {
    static final String MESA = "rosa@muni-losolivos.example";

    @Autowired MockMvc mvc;
    @Autowired ServerProperties servidor;
    @Value("${sgtd.sesion.inactividad-minutos}") int minutosConfigurados;

    private MockHttpSession iniciarSesion() throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user(MESA).password("Mesa2026!"))
                .andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
    }

    /** El cliente presenta el id de una sesión que el servidor ya expiró. */
    private RequestPostProcessor sesionExpirada(MockHttpSession s) {
        return r -> { r.setRequestedSessionId(s.getId()); r.setRequestedSessionIdValid(false); return r; };
    }

    @Test @DisplayName("SI01 Sin configuración propia, el timeout por defecto es de 15 minutos")
    void valorPorDefecto() throws IOException {
        Properties p = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"));
        assertEquals("15", p.getProperty("sgtd.sesion.inactividad-minutos"));
        assertEquals("${sgtd.sesion.inactividad-minutos}m", p.getProperty("server.servlet.session.timeout"));
    }

    @Test @DisplayName("SI02 El valor de la propiedad se respeta (el perfil de test usa 1 minuto)")
    void propiedadSeRespeta() {
        assertEquals(1, minutosConfigurados);
        assertEquals(Duration.ofMinutes(minutosConfigurados), servidor.getServlet().getSession().getTimeout());
    }

    @Test @DisplayName("SI03 Con la sesión expirada, cualquier petición redirige al login con el aviso de inactividad")
    void sesionExpiradaPideLogin() throws Exception {
        MockHttpSession s = iniciarSesion();
        mvc.perform(get("/").session(s)).andExpect(status().isOk());   // vigente: accede

        s.invalidate();   // el servidor la vence por inactividad
        mvc.perform(get("/").with(sesionExpirada(s))).andExpect(redirectedUrl("/login?expirada"));
        mvc.perform(get("/notificaciones").with(sesionExpirada(s))).andExpect(redirectedUrl("/login?expirada"));
        mvc.perform(post("/expedientes/EXP-2026-0001/derivar").with(csrf()).with(sesionExpirada(s)))
                .andExpect(redirectedUrl("/login?expirada"));
        mvc.perform(get("/login").param("expirada", ""))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Su sesión expiró por inactividad")));
    }

    @Test @DisplayName("SI04 La API IoT no usa sesión: una cookie expirada no la afecta ni crea sesión")
    void apiIotSinSesion() throws Exception {
        MockHttpSession s = iniciarSesion();
        s.invalidate();
        var r = mvc.perform(get("/api/iot/led").header("X-Device-Token", "token-de-prueba").with(sesionExpirada(s)))
                .andExpect(status().isOk()).andReturn();
        assertNull(r.getRequest().getSession(false));
        mvc.perform(get("/api/iot/led").with(sesionExpirada(s))).andExpect(status().isUnauthorized());
    }

    @Test @DisplayName("SI05 El aviso de expiración solo sale tras una expiración real, no por una cookie vieja en /login")
    void avisoSoloTrasExpiracion() throws Exception {
        MockHttpSession s = iniciarSesion();
        s.invalidate();
        // Entrar a /login con una cookie de sesión vencida: se limpia la cookie y se queda en /login (con su mismo aviso, si lo tenía)
        mvc.perform(get("/login").with(sesionExpirada(s)))
                .andExpect(redirectedUrl("/login")).andExpect(cookie().maxAge("JSESSIONID", 0));
        mvc.perform(get("/login?logout").with(sesionExpirada(s))).andExpect(redirectedUrl("/login?logout"));
        // /login normal: sin aviso; con ?expirada: con aviso
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(not(containsString("Su sesión expiró por inactividad"))));
        mvc.perform(get("/login").param("expirada", "")).andExpect(content().string(containsString("Su sesión expiró por inactividad")));
        // En otra pantalla, la sesión vencida sí lleva a /login?expirada y limpia la cookie
        mvc.perform(get("/").with(sesionExpirada(s))).andExpect(redirectedUrl("/login?expirada")).andExpect(cookie().maxAge("JSESSIONID", 0));
    }

    @Test @DisplayName("SI06 La cabecera expone los minutos de la propiedad al contador; el login no muestra contador")
    void contadorUsaLaPropiedad() throws Exception {
        MockHttpSession s = iniciarSesion();
        mvc.perform(get("/").session(s)).andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"sesion\"")))
                .andExpect(content().string(containsString("data-minutos=\"" + minutosConfigurados + "\"")));
        mvc.perform(get("/login")).andExpect(content().string(not(containsString("id=\"sesion\""))));
    }
}
