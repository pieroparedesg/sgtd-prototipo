package pe.edu.unmsm.sgtd.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * RF13/RF14: inicio de sesión por formulario con las cuentas de la tabla usuario.
 * MESA_PARTES puede operar (derivar); AREA solo consulta; ADMIN gestiona usuarios (/admin/**). La API IoT se protege únicamente con X-Device-Token.
 * El nombre de usuario es el email de la cuenta.
 */
@Configuration
public class SeguridadConfig {
    public static final String MESA_PARTES = "MESA_PARTES";
    public static final String ADMIN = "ADMIN";

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/api/iot/**", "/estilo.css").permitAll()
                        .requestMatchers("/admin/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/**").hasRole(MESA_PARTES)
                        .anyRequest().authenticated())
                .csrf(c -> c.ignoringRequestMatchers("/api/iot/**"))
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults());
        return http.build();
    }

    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService usuarios(IRepositorioUsuarios repo) { return new UsuariosDetailsService(repo); }
}
