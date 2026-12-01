package pe.edu.unmsm.sgtd.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Página de inicio de sesión (muestra los avisos de error, sesión expirada y cierre de sesión). */
@Controller
public class LoginController {
    @GetMapping("/login")
    public String login() { return "login"; }
}
