package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.RolUsuario;
import pe.edu.unmsm.sgtd.dominio.Usuario;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** RF14: gestión de usuarios por el administrador (solo ADMIN). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UsuariosAdminTest {
    static final String ADMIN = "admin@muni-losolivos.example";
    static final String MESA = "rosa@muni-losolivos.example";
    static final String AREA = "carlos@muni-losolivos.example";
    static final String NUEVO = "nuevo@muni-losolivos.example";

    @Autowired MockMvc mvc;
    @Autowired IRepositorioUsuarios usuarios;
    @Autowired PasswordEncoder encoder;

    private void crear(String email, String clave, String rol) throws Exception {
        mvc.perform(post("/admin/usuarios").with(csrf()).param("email", email).param("nombre", "Usuario Nuevo")
                .param("clave", clave).param("rol", rol));
    }

    @Test @WithUserDetails(ADMIN) @DisplayName("UA01 El admin crea un usuario: se guarda con hash BCrypt y activo")
    void adminCreaUsuario() throws Exception {
        mvc.perform(post("/admin/usuarios").with(csrf()).param("email", NUEVO).param("nombre", "Usuario Nuevo")
                        .param("clave", "Clave2026!").param("rol", "AREA"))
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attribute("ok", containsString(NUEVO)));
        Usuario u = usuarios.buscarPorEmail(NUEVO).orElseThrow();
        assertEquals("Usuario Nuevo", u.nombreCompleto());
        assertEquals(RolUsuario.AREA, u.rol());
        assertTrue(u.activo());
        assertNotEquals("Clave2026!", u.claveHash());
        assertTrue(encoder.matches("Clave2026!", u.claveHash()));
        mvc.perform(get("/admin/usuarios")).andExpect(status().isOk()).andExpect(content().string(containsString(NUEVO)));
    }

    @Test @WithUserDetails(ADMIN) @DisplayName("UA02 Un usuario creado por el admin puede iniciar sesión")
    void usuarioCreadoIniciaSesion() throws Exception {
        crear(NUEVO, "Clave2026!", "AREA");
        mvc.perform(formLogin().user(NUEVO).password("Clave2026!"))
                .andExpect(redirectedUrl("/"));
    }

    @Test @WithUserDetails(ADMIN) @DisplayName("UA03 Un usuario desactivado no puede iniciar sesión")
    void usuarioDesactivadoNoIniciaSesion() throws Exception {
        crear(NUEVO, "Clave2026!", "AREA");
        Long id = usuarios.buscarPorEmail(NUEVO).orElseThrow().id();
        mvc.perform(post("/admin/usuarios/" + id + "/estado").with(csrf()).param("activo", "false"))
                .andExpect(flash().attribute("ok", containsString("desactivado")));
        assertFalse(usuarios.buscarPorEmail(NUEVO).orElseThrow().activo());
        mvc.perform(formLogin().user(NUEVO).password("Clave2026!")).andExpect(redirectedUrl("/login?error"));
        // al reactivarlo vuelve a entrar
        mvc.perform(post("/admin/usuarios/" + id + "/estado").with(csrf()).param("activo", "true"));
        mvc.perform(formLogin().user(NUEVO).password("Clave2026!")).andExpect(redirectedUrl("/"));
    }

    @Test @WithUserDetails(ADMIN) @DisplayName("UA04 Un email duplicado se rechaza con mensaje claro")
    void emailDuplicadoSeRechaza() throws Exception {
        int antes = usuarios.listarTodos().size();
        mvc.perform(post("/admin/usuarios").with(csrf()).param("email", MESA.toUpperCase()).param("nombre", "Otra Persona")
                        .param("clave", "Clave2026!").param("rol", "AREA"))
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attribute("error", containsString("Ya existe un usuario con el email " + MESA)));
        assertEquals(antes, usuarios.listarTodos().size());
    }

    @Test @WithUserDetails(ADMIN) @DisplayName("UA05 Campos vacíos o rol inválido se rechazan con mensaje claro")
    void camposInvalidos() throws Exception {
        int antes = usuarios.listarTodos().size();
        mvc.perform(post("/admin/usuarios").with(csrf()).param("email", NUEVO).param("nombre", "  ").param("clave", "x").param("rol", "AREA"))
                .andExpect(flash().attribute("error", containsString("Complete todos los campos")));
        mvc.perform(post("/admin/usuarios").with(csrf()).param("email", "no-es-email").param("nombre", "A").param("clave", "x").param("rol", "AREA"))
                .andExpect(flash().attribute("error", containsString("formato válido")));
        mvc.perform(post("/admin/usuarios").with(csrf()).param("email", NUEVO).param("nombre", "A").param("clave", "x").param("rol", "SUPERUSUARIO"))
                .andExpect(flash().attribute("error", containsString("rol")));
        assertEquals(antes, usuarios.listarTodos().size());
    }

    @Test @WithUserDetails(MESA) @DisplayName("UA06 MESA_PARTES recibe 403 en /admin/usuarios")
    void mesaPartesNoAccede() throws Exception {
        mvc.perform(get("/admin/usuarios")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/usuarios").with(csrf()).param("email", NUEVO).param("nombre", "A")
                .param("clave", "x").param("rol", "ADMIN")).andExpect(status().isForbidden());
        assertTrue(usuarios.buscarPorEmail(NUEVO).isEmpty());
    }

    @Test @WithUserDetails(AREA) @DisplayName("UA07 AREA recibe 403 en /admin/usuarios")
    void areaNoAccede() throws Exception {
        mvc.perform(get("/admin/usuarios")).andExpect(status().isForbidden());
    }

    @Test @WithUserDetails(ADMIN) @DisplayName("UA08 El admin no puede desactivarse a sí mismo")
    void adminNoSeDesactivaASiMismo() throws Exception {
        Long id = usuarios.buscarPorEmail(ADMIN).orElseThrow().id();
        mvc.perform(post("/admin/usuarios/" + id + "/estado").with(csrf()).param("activo", "false"))
                .andExpect(flash().attribute("error", containsString("No puede desactivar su propia cuenta")));
        assertTrue(usuarios.buscarPorEmail(ADMIN).orElseThrow().activo());
    }

    @Test @WithUserDetails(ADMIN) @DisplayName("UA09 ADMIN no deriva expedientes (403)")
    void adminNoDeriva() throws Exception {
        mvc.perform(post("/expedientes/EXP-2026-0001/derivar").with(csrf())).andExpect(status().isForbidden());
    }

    private MockHttpSession iniciarSesion(String email, String clave) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user(email).password(clave))
                .andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
    }

    @Test @DisplayName("UA10 El admin cambia el rol de una cuenta y esta pasa a tener los permisos del nuevo rol")
    void adminCambiaRol() throws Exception {
        String derivar = "/expedientes/EXP-2026-0001/derivar";
        MockHttpSession carlos = iniciarSesion(AREA, "Area2026!");
        mvc.perform(post(derivar).with(csrf()).session(carlos)).andExpect(status().isForbidden());   // AREA no deriva

        MockHttpSession admin = iniciarSesion(ADMIN, "Admin2026!");
        Long id = usuarios.buscarPorEmail(AREA).orElseThrow().id();
        mvc.perform(post("/admin/usuarios/" + id + "/rol").with(csrf()).session(admin).param("rol", "MESA_PARTES"))
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attribute("ok", containsString("MESA_PARTES")));
        assertEquals(RolUsuario.MESA_PARTES, usuarios.buscarPorEmail(AREA).orElseThrow().rol());

        MockHttpSession nueva = iniciarSesion(AREA, "Area2026!");   // el nuevo rol rige desde el siguiente inicio de sesión
        mvc.perform(post(derivar).with(csrf()).session(nueva)).andExpect(redirectedUrl("/expedientes/EXP-2026-0001"));
        mvc.perform(get("/admin/usuarios").session(nueva)).andExpect(status().isForbidden());
    }

    @Test @DisplayName("UA11 El admin no puede quitarse a sí mismo el rol ADMIN")
    void adminNoSeQuitaRolAdmin() throws Exception {
        MockHttpSession admin = iniciarSesion(ADMIN, "Admin2026!");
        Long id = usuarios.buscarPorEmail(ADMIN).orElseThrow().id();
        mvc.perform(post("/admin/usuarios/" + id + "/rol").with(csrf()).session(admin).param("rol", "AREA"))
                .andExpect(flash().attribute("error", containsString("No puede quitarse a sí mismo el rol ADMIN")));
        assertEquals(RolUsuario.ADMIN, usuarios.buscarPorEmail(ADMIN).orElseThrow().rol());
    }

    @Test @DisplayName("UA12 Un rol inválido se rechaza y no modifica la cuenta")
    void rolInvalidoSeRechaza() throws Exception {
        MockHttpSession admin = iniciarSesion(ADMIN, "Admin2026!");
        Long id = usuarios.buscarPorEmail(AREA).orElseThrow().id();
        for (String malo : new String[] {"SUPERUSUARIO", ""})
            mvc.perform(post("/admin/usuarios/" + id + "/rol").with(csrf()).session(admin).param("rol", malo))
                    .andExpect(flash().attribute("error", containsString("no es válido")));
        assertEquals(RolUsuario.AREA, usuarios.buscarPorEmail(AREA).orElseThrow().rol());
    }
}
