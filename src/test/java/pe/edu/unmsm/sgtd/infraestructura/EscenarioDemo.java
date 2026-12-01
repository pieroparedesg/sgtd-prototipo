package pe.edu.unmsm.sgtd.infraestructura;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.estrategia.*;
import pe.edu.unmsm.sgtd.observador.*;
import pe.edu.unmsm.sgtd.servicio.*;
import pe.edu.unmsm.sgtd.infraestructura.RepositoriosMemoriaVarios.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Arma el sistema completo en memoria con datos ficticios de la Municipalidad Distrital de Los Olivos. */
public class EscenarioDemo {
    public final Area mesaPartes = new Area("Mesa de Partes");
    public final Area licencias = new Area("Licencias y Fiscalización");
    public final Area legal = new Area("Asesoría Legal");
    public final Area serviciosPublicos = new Area("Servicios Públicos");
    public final Area secretaria = new Area("Secretaría General");

    public final Funcionario operador;   // Funcionario de Mesa de Partes
    public final TipoTramite licencia = new TipoTramite(DerivacionLicencia.TIPO, 15);
    public final TipoTramite reclamo = new TipoTramite(DerivacionReclamo.TIPO, 15);
    public final TipoTramite acceso = new TipoTramite(DerivacionAccesoInformacion.TIPO, 10);

    public final RelojManual reloj = new RelojManual(LocalDateTime.of(2026, 12, 10, 9, 0));
    public final CanalSimulado canal = new CanalSimulado();
    public final RepositorioExpedientesMemoria expedientes = new RepositorioExpedientesMemoria();
    public final TransaccionMemoria transaccion = new TransaccionMemoria(expedientes);
    public final Reglas reglas = new Reglas();
    public final Notificaciones notificaciones = new Notificaciones();
    public final Alertas alertas = new Alertas();
    public final ColaNotificaciones cola = new ColaNotificaciones(notificaciones, reloj);
    public final ServicioDerivacion servicio = new ServicioDerivacion(expedientes, transaccion, reloj);
    public final ServicioNotificaciones servicioNotificaciones = new ServicioNotificaciones(canal, reloj);
    public final TimerScheduler timer = new TimerScheduler(expedientes, alertas, servicioNotificaciones, reloj);

    public EscenarioDemo() {
        operador = persona("Rosa Quispe Huamán", mesaPartes);
        persona("Carlos Mendoza Rojas", licencias);
        persona("Lucía Paredes Vega", legal);
        persona("Jorge Salazar Díaz", serviciosPublicos);
        persona("Marta Contreras Ríos", secretaria);

        regla(DerivacionLicencia.TIPO, mesaPartes, licencias, 1);
        regla(DerivacionLicencia.TIPO, licencias, legal, 2);
        regla(DerivacionReclamo.TIPO, mesaPartes, serviciosPublicos, 1);
        regla(DerivacionReclamo.TIPO, serviciosPublicos, secretaria, 2);
        regla(DerivacionAccesoInformacion.TIPO, mesaPartes, secretaria, 1);

        licencia.setEstrategia(new DerivacionLicencia(reglas));
        reclamo.setEstrategia(new DerivacionReclamo(reglas));
        acceso.setEstrategia(new DerivacionAccesoInformacion(reglas));

        servicio.agregarObservador(new RegistroHistorial());
        servicio.agregarObservador(new NotificadorDestinatario(canal, cola, reloj));
    }

    private Funcionario persona(String nombre, Area area) {
        Funcionario f = new Funcionario(nombre, nombre.split(" ")[0].toLowerCase().replace("í", "i") + "@muni-losolivos.example",
                "Funcionario de Área", area);
        area.setResponsable(f);
        return f;
    }

    private void regla(String tipo, Area o, Area d, int orden) { reglas.agregar(new ReglaDerivacion(tipo, o, d, orden, true)); }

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
