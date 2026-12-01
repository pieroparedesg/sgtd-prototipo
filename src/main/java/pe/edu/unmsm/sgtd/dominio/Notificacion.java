package pe.edu.unmsm.sgtd.dominio;

import java.time.LocalDateTime;

/** Entidad de datos: aviso dirigido a un funcionario. No conoce el canal de envío. */
public class Notificacion {
    private final Funcionario destinatario;
    private final String numeroExpediente;
    private final String mensaje;
    private final LocalDateTime fechaHora;
    private EstadoEnvio estadoEnvio = EstadoEnvio.PENDIENTE;
    private int intentos = 0;          // intentos de envío realizados (el primero cuenta)
    private int reintentos = 0;        // reintentos hechos desde la cola
    private LocalDateTime proximoIntento;
    private Long id;   // asignado por la base de datos

    public Notificacion(Funcionario destinatario, String numeroExpediente, String mensaje, LocalDateTime fechaHora) {
        this.destinatario = destinatario; this.numeroExpediente = numeroExpediente;
        this.mensaje = mensaje; this.fechaHora = fechaHora;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    /** Reconstruye el estado de envío al cargar la notificación desde la base de datos. */
    public void restaurar(EstadoEnvio estado, int intentos, int reintentos, LocalDateTime proximoIntento) {
        this.estadoEnvio = estado; this.intentos = intentos; this.reintentos = reintentos; this.proximoIntento = proximoIntento;
    }
    public Funcionario getDestinatario() { return destinatario; }
    public String getNumeroExpediente() { return numeroExpediente; }
    public String getMensaje() { return mensaje; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public EstadoEnvio getEstadoEnvio() { return estadoEnvio; }
    public int getIntentos() { return intentos; }
    public int getReintentos() { return reintentos; }
    public LocalDateTime getProximoIntento() { return proximoIntento; }
    public void setEstadoEnvio(EstadoEnvio e) { this.estadoEnvio = e; }
    public void registrarIntento() { intentos++; }
    public void registrarReintento() { reintentos++; }
    public void setProximoIntento(LocalDateTime t) { this.proximoIntento = t; }
}
