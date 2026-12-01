package pe.edu.unmsm.sgtd.infraestructura;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.estrategia.DerivacionLicencia;
import pe.edu.unmsm.sgtd.estrategia.DerivacionPorRuta;
import pe.edu.unmsm.sgtd.observador.*;
import pe.edu.unmsm.sgtd.servicio.*;
import pe.edu.unmsm.sgtd.infraestructura.RepositoriosMemoriaVarios.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;

/** Arma el sistema completo en memoria con datos ficticios de la Municipalidad Distrital de Los Olivos. */
public class EscenarioDemo {
    public final Area mesaPartes = new Area("Mesa de Partes");
    public final Area licencias = new Area("Licencias y Fiscalización");
    public final Area legal = new Area("Asesoría Legal");
    public final Area serviciosPublicos = new Area("Servicios Públicos");
    public final Area secretaria = new Area("Secretaría General");

    public final Funcionario operador;   // Funcionario de Mesa de Partes
    public final TipoTramite licencia = new TipoTramite(TipoTramite.LICENCIA, 15);
    public final TipoTramite reclamo = new TipoTramite(TipoTramite.RECLAMO, 15);
    public final TipoTramite acceso = new TipoTramite(TipoTramite.ACCESO_INFORMACION, 10);

    public final RelojManual reloj = new RelojManual(LocalDateTime.of(2026, 12, 10, 9, 0));
    public final CanalSimulado canal = new CanalSimulado();
    public final RepositorioExpedientesMemoria expedientes = new RepositorioExpedientesMemoria();
    public final TransaccionMemoria transaccion = new TransaccionMemoria(expedientes);
    public final Reglas reglas = new Reglas();
    public final Notificaciones notificaciones = new Notificaciones();
    public final Alertas alertas = new Alertas();
    public final ColaNotificaciones cola = new ColaNotificaciones(notificaciones, reloj);
    public final ServicioDerivacion servicio = new ServicioDerivacion(expedientes, transaccion, reloj);
    public final EnvioConLimite envio;
    public final ServicioNotificaciones servicioNotificaciones = new ServicioNotificaciones(canal, cola, reloj);
    public final TimerScheduler timer = new TimerScheduler(expedientes, alertas, servicioNotificaciones, reloj);

    public EscenarioDemo() { this(Duration.ofSeconds(2)); }

    /** limiteEnvio: tiempo máximo que la derivación espera el primer intento de envío (RNF09). */
    public EscenarioDemo(Duration limiteEnvio) {
        envio = new EnvioConLimite(Executors.newCachedThreadPool(), limiteEnvio);
        operador = persona("Rosa Quispe Huamán", mesaPartes);
        persona("Carlos Mendoza Rojas", licencias);
        persona("Lucía Paredes Vega", legal);
        persona("Jorge Salazar Díaz", serviciosPublicos);
        persona("Marta Contreras Ríos", secretaria);

        regla(TipoTramite.LICENCIA, mesaPartes, licencias, 1);
        reglaCondicionada(TipoTramite.LICENCIA, licencias, legal, 2);   // solo con opinión legal
        regla(TipoTramite.RECLAMO, mesaPartes, serviciosPublicos, 1);
        regla(TipoTramite.RECLAMO, serviciosPublicos, secretaria, 2);
        regla(TipoTramite.ACCESO_INFORMACION, mesaPartes, secretaria, 1);

        licencia.setEstrategia(new DerivacionLicencia(reglas));
        reclamo.setEstrategia(new DerivacionPorRuta(TipoTramite.RECLAMO, reglas));
        acceso.setEstrategia(new DerivacionPorRuta(TipoTramite.ACCESO_INFORMACION, reglas));

        servicio.agregarObservador(new NotificadorDestinatario(canal, cola, envio, reloj));
    }

    private Funcionario persona(String nombre, Area area) {
        Funcionario f = new Funcionario(nombre, nombre.split(" ")[0].toLowerCase().replace("í", "i") + "@muni-losolivos.example",
                "Funcionario de Área", area);
        area.setResponsable(f);
        return f;
    }

    private void regla(String tipo, Area o, Area d, int orden) { reglas.agregar(new ReglaDerivacion(tipo, o, d, orden, true)); }
    private void reglaCondicionada(String tipo, Area o, Area d, int orden) { reglas.agregar(new ReglaDerivacion(tipo, o, d, orden, true, true)); }

    /** Funcionario responsable de un área (el que puede derivar los expedientes que están en ella). */
    public Funcionario de(Area area) { return area.getResponsable(); }

    public LocalDateTime ahora() { return LocalDateTime.now(reloj); }

    /** Crea y guarda un expediente Registrado en Mesa de Partes, recibido hoy. */
    public Expediente nuevoExpediente(String numero, TipoTramite tipo, boolean requiereOpinionLegal) {
        return nuevoExpediente(numero, tipo, requiereOpinionLegal, LocalDate.now(reloj));
    }

    public Expediente nuevoExpediente(String numero, TipoTramite tipo, boolean requiereOpinionLegal, LocalDate recepcion) {
        Expediente e = new Expediente(numero, "Trámite de prueba " + numero, "Ciudadano Demo", recepcion, tipo, mesaPartes, requiereOpinionLegal);
        expedientes.guardar(e);
        return e;
    }
}
