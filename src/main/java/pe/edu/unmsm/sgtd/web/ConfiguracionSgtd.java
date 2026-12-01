package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.infraestructura.CanalSimulado;
import pe.edu.unmsm.sgtd.observador.ColaNotificaciones;
import pe.edu.unmsm.sgtd.observador.EnvioConLimite;
import pe.edu.unmsm.sgtd.observador.NotificadorDestinatario;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import pe.edu.unmsm.sgtd.servicio.IndicadorPlazos;
import pe.edu.unmsm.sgtd.servicio.ServicioDerivacion;
import pe.edu.unmsm.sgtd.servicio.ServicioNotificaciones;
import pe.edu.unmsm.sgtd.servicio.ServicioRecepcion;
import pe.edu.unmsm.sgtd.servicio.ServicioUsuarios;
import pe.edu.unmsm.sgtd.servicio.TimerScheduler;
import pe.edu.unmsm.sgtd.servicio.Transaccion;
import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Ensambla el núcleo del dominio con la infraestructura (inyección de dependencias, DIP). */
@Configuration
@EnableScheduling
public class ConfiguracionSgtd {
    @Bean Clock reloj() { return Clock.system(ZoneId.of("America/Lima")); }
    @Bean CanalSimulado canal() { return new CanalSimulado(); }
    @Bean ColaNotificaciones cola(IRepositorioNotificaciones repo, Clock reloj) { return new ColaNotificaciones(repo, reloj); }

    /** Hilos para el primer intento de envío de cada notificación (RNF09). */
    @Bean(destroyMethod = "shutdown") ExecutorService hilosNotificacion() { return Executors.newFixedThreadPool(4); }

    @Bean
    EnvioConLimite envioConLimite(ExecutorService hilosNotificacion, @Value("${sgtd.notificacion.limite-ms:2000}") long limiteMs) {
        return new EnvioConLimite(hilosNotificacion, Duration.ofMillis(limiteMs));
    }

    @Bean
    ServicioDerivacion servicioDerivacion(IRepositorioExpedientes repo, Transaccion tx, Clock reloj,
                                          CanalSimulado canal, ColaNotificaciones cola, EnvioConLimite envio) {
        ServicioDerivacion s = new ServicioDerivacion(repo, tx, reloj);
        s.agregarObservador(new NotificadorDestinatario(canal, cola, envio, reloj));   // después de confirmar
        return s;
    }

    @Bean
    ServicioNotificaciones servicioNotificaciones(CanalSimulado canal, ColaNotificaciones cola, Clock reloj) {
        return new ServicioNotificaciones(canal, cola, reloj);
    }

    @Bean
    TimerScheduler timerScheduler(IRepositorioExpedientes exp, IRepositorioAlertas alertas, ServicioNotificaciones sn, Clock reloj) {
        return new TimerScheduler(exp, alertas, sn, reloj);
    }

    @Bean ServicioRecepcion servicioRecepcion(IRepositorioExpedientes repo, Clock reloj) { return new ServicioRecepcion(repo, reloj); }
    @Bean IndicadorPlazos indicadorPlazos(IRepositorioExpedientes repo, Clock reloj) { return new IndicadorPlazos(repo, reloj); }
    @Bean ServicioUsuarios servicioUsuarios(IRepositorioUsuarios repo, PasswordEncoder encoder) { return new ServicioUsuarios(repo, encoder::encode); }
}
