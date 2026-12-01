package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.infraestructura.CanalSimulado;
import pe.edu.unmsm.sgtd.observador.ColaNotificaciones;
import pe.edu.unmsm.sgtd.observador.NotificadorDestinatario;
import pe.edu.unmsm.sgtd.observador.RegistroHistorial;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import pe.edu.unmsm.sgtd.servicio.ServicioUsuarios;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.edu.unmsm.sgtd.servicio.IndicadorPlazos;
import pe.edu.unmsm.sgtd.servicio.ServicioDerivacion;
import pe.edu.unmsm.sgtd.servicio.ServicioRecepcion;
import pe.edu.unmsm.sgtd.servicio.ServicioNotificaciones;
import pe.edu.unmsm.sgtd.servicio.TimerScheduler;
import pe.edu.unmsm.sgtd.servicio.Transaccion;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Ensambla el núcleo del dominio con la infraestructura (inyección de dependencias, DIP). */
@Configuration
public class ConfiguracionSgtd {
    @Bean Clock reloj() { return Clock.system(ZoneId.of("America/Lima")); }
    @Bean CanalSimulado canal() { return new CanalSimulado(); }
    @Bean ColaNotificaciones cola(IRepositorioNotificaciones repo, Clock reloj) { return new ColaNotificaciones(repo, reloj); }

    @Bean
    ServicioDerivacion servicioDerivacion(IRepositorioExpedientes repo, Transaccion tx, Clock reloj,
                                          CanalSimulado canal, ColaNotificaciones cola) {
        ServicioDerivacion s = new ServicioDerivacion(repo, tx, reloj);
        s.agregarObservador(new RegistroHistorial());                          // dentro de la transacción
        s.agregarObservador(new NotificadorDestinatario(canal, cola, reloj));  // después de confirmar
        return s;
    }

    @Bean ServicioNotificaciones servicioNotificaciones(CanalSimulado canal, Clock reloj) { return new ServicioNotificaciones(canal, reloj); }

    @Bean
    TimerScheduler timerScheduler(IRepositorioExpedientes exp, IRepositorioAlertas alertas, ServicioNotificaciones sn, Clock reloj) {
        return new TimerScheduler(exp, alertas, sn, reloj);
    }

    @Bean ServicioRecepcion servicioRecepcion(IRepositorioExpedientes repo, Clock reloj) { return new ServicioRecepcion(repo, reloj); }
    @Bean IndicadorPlazos indicadorPlazos(IRepositorioExpedientes repo, Clock reloj) { return new IndicadorPlazos(repo, reloj); }
    @Bean ServicioUsuarios servicioUsuarios(IRepositorioUsuarios repo, PasswordEncoder encoder) { return new ServicioUsuarios(repo, encoder::encode); }
}
