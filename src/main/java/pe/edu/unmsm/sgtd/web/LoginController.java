package pe.edu.unmsm.sgtd.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Página de inicio de sesión (muestra los avisos de error, sesión expirada y cierre de sesión).
 * Con sgtd.login.cuentas-prueba=true muestra accesos que rellenan las cuentas de demostración (UsuariosIniciales).
 */
@Controller
public class LoginController {
    private final boolean cuentasPrueba;

    public LoginController(@Value("${sgtd.login.cuentas-prueba:false}") boolean cuentasPrueba) {
        this.cuentasPrueba = cuentasPrueba;
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("cuentasPrueba", cuentasPrueba);
        return "login";
    }
}
