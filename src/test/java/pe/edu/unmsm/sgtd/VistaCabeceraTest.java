package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.RolUsuario;
import pe.edu.unmsm.sgtd.dominio.Usuario;
import pe.edu.unmsm.sgtd.web.Formato;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Cabecera común (solo lectura): avatar e iniciales de la cuenta, área del funcionario y campana de avisos. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VistaCabeceraTest {
    @Autowired MockMvc mvc;

    @Test @DisplayName("VC01 Iniciales del monograma: nombre y primer apellido, sin uniones")
    void iniciales() {
        Formato f = new Formato();
        assertEquals("RQ", f.iniciales("Rosa Quispe Huamán"));
        assertEquals("CM", f.iniciales("Carlos Mendoza Rojas"));
        assertEquals("AS", f.iniciales("Administrador del Sistema"));
        assertEquals("ÁL", f.iniciales("  álvaro   de la López "));
        assertEquals("M", f.iniciales("Marta"));
        assertEquals("?", f.iniciales(" "));
        assertEquals("?", f.iniciales(null));
    }

    @Test @DisplayName("VC04 Avatar de persona: administrador, funcionaria y funcionario de las cuentas de prueba")
    void avatar() {
        Formato f = new Formato();
        assertEquals("/img/avatar-mujer.svg", f.avatar(new Usuario(1L, "r@x", "Rosa Quispe Huamán", "h", RolUsuario.MESA_PARTES, true)));
        assertEquals("/img/avatar-hombre.svg", f.avatar(new Usuario(2L, "c@x", "Carlos Mendoza Rojas", "h", RolUsuario.AREA, true)));
        assertEquals("/img/avatar-admin.svg", f.avatar(new Usuario(3L, "a@x", "Administrador del Sistema", "h", RolUsuario.ADMIN, true)));
        assertEquals("/img/avatar-hombre.svg", f.avatar(null));
    }

    @Test @WithUserDetails("carlos@muni-losolivos.example")
    @DisplayName("VC02 La cabecera muestra el área del funcionario y la campana con sus avisos en todas las páginas")
    void cabeceraFuncionario() throws Exception {
        mvc.perform(get("/notificaciones")).andExpect(status().isOk())
                .andExpect(model().attribute("areaUsuario", "Licencias y Fiscalización"))
                .andExpect(model().attributeExists("avisosCampana", "avisosTotal", "avisosAtencion"))
                .andExpect(content().string(containsString("id=\"campana-btn\"")))
                .andExpect(content().string(containsString("/img/avatar-hombre.svg")));
    }

    @Test @WithUserDetails("admin@muni-losolivos.example")
    @DisplayName("VC03 El administrador no tiene área: el chip muestra su rol")
    void cabeceraAdministrador() throws Exception {
        mvc.perform(get("/admin/usuarios")).andExpect(status().isOk())
                .andExpect(model().attribute("areaUsuario", nullValue()))
                .andExpect(content().string(containsString("rol-admin")))
                .andExpect(content().string(containsString("/img/avatar-admin.svg")))
                .andExpect(content().string(containsString("/img/avatar-mujer.svg")));   // Rosa en la tabla de Usuarios
    }
}
