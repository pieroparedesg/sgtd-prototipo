package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import jakarta.servlet.http.Cookie;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.InvalidSessionStrategy;

/**
 * RF13/RF14/RNF03: inicio de sesión por formulario con las cuentas de la tabla usuario.
 * MESA_PARTES puede operar (derivar); AREA solo consulta; ADMIN gestiona usuarios (/admin/**).
 * La sesión expira por inactividad (sgtd.sesion.inactividad-minutos, ver application.properties) y la persona
 * vuelve al login con el aviso correspondiente. La API IoT va en una cadena aparte, sin sesión: solo el token X-Device-Token.
 * El nombre de usuario es el email de la cuenta.
 */
@Configuration
public class SeguridadConfig {
    public static final String MESA_PARTES = "MESA_PARTES";
    public static final String ADMIN = "ADMIN";
    private static final String COOKIE_SESION = "JSESSIONID";

    /** API del dispositivo IoT: sin sesión, sin login y sin CSRF (la autenticación la hace IoTController con el token). */
    @Bean
    @Order(1)
    SecurityFilterChain filtrosIot(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/iot/**")
                .authorizeHttpRequests(a -> a.anyRequest().permitAll())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/css/**", "/js/**", "/img/**", "/login").permitAll()
                        .requestMatchers("/admin/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/**").hasRole(MESA_PARTES)
                        .anyRequest().authenticated())
                .formLogin(f -> f.loginPage("/login"))
                .logout(l -> l.logoutSuccessUrl("/login?logout").deleteCookies(COOKIE_SESION))
                .sessionManagement(s -> s.invalidSessionStrategy(sesionInvalida()));
        return http.build();
    }

    /**
     * Petición con el id de una sesión que ya no existe. Se borra esa cookie para que el aviso aparezca una sola vez:
     * en el login se continúa a la misma dirección (sin aviso, o con el de cierre de sesión o error) y en cualquier
     * otra pantalla se va a /login?expirada ("Su sesión expiró por inactividad").
     */
    private static InvalidSessionStrategy sesionInvalida() {
        return (request, response) -> {
            Cookie vieja = new Cookie(COOKIE_SESION, "");
            vieja.setMaxAge(0);
            vieja.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
            response.addCookie(vieja);
            String login = request.getContextPath() + "/login";
            if (request.getRequestURI().equals(login))
                response.sendRedirect(login + (request.getQueryString() == null ? "" : "?" + request.getQueryString()));
            else
                response.sendRedirect(login + "?expirada");
        };
    }

    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService usuarios(IRepositorioUsuarios repo) { return new UsuariosDetailsService(repo); }
}
