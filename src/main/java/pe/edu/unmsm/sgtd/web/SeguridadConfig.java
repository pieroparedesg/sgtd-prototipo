package pe.edu.unmsm.sgtd.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * RF13 (mínimo): inicio de sesión por formulario con dos usuarios de demostración.
 * MESA_PARTES puede operar (derivar); AREA solo consulta. La API IoT se protege únicamente con X-Device-Token.
 * El nombre de usuario es el correo del funcionario en la tabla funcionario.
 */
@Configuration
public class SeguridadConfig {
    public static final String MESA_PARTES = "MESA_PARTES";
    public static final String AREA = "AREA";

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/api/iot/**", "/estilo.css").permitAll()
                        .requestMatchers(HttpMethod.POST, "/**").hasRole(MESA_PARTES)
                        .anyRequest().authenticated())
                .csrf(c -> c.ignoringRequestMatchers("/api/iot/**"))
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults());
        return http.build();
    }

    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    /** Usuarios de demostración (contraseñas almacenadas como hash BCrypt; ver README). */
    @Bean
    UserDetailsService usuarios() {
        return new InMemoryUserDetailsManager(
                User.withUsername("rosa@muni-losolivos.example")
                        .password("$2a$10$X8fHfGFFzrihCEW5Gbmr0uSU1YnZAGnMNtPwmtN7/1v5npFnsoP8C").roles(MESA_PARTES).build(),
                User.withUsername("carlos@muni-losolivos.example")
                        .password("$2a$10$99HrINi/AyAIeBQxNX7M5..z0NeNP./GnhOqVznXEnz/OkvaEWq.G").roles(AREA).build());
    }
}
