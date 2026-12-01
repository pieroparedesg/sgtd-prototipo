package pe.edu.unmsm.sgtd.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "notificacion")
public class NotificacionEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "destinatario_id") private FuncionarioEntity destinatario;
    @Column(name = "numero_expediente", nullable = false, length = 30) private String numeroExpediente;
    @Column(nullable = false, length = 400) private String mensaje;
    @Column(name = "fecha_hora", nullable = false) private LocalDateTime fechaHora;
    @Column(name = "estado_envio", nullable = false, length = 15) private String estadoEnvio;
    @Column(nullable = false) private int intentos;
    @Column(nullable = false) private int reintentos;
    @Column(name = "proximo_intento") private LocalDateTime proximoIntento;

    public NotificacionEntity() { }
    public Long getId() { return id; }
    public FuncionarioEntity getDestinatario() { return destinatario; }
    public void setDestinatario(FuncionarioEntity v) { this.destinatario = v; }
    public String getNumeroExpediente() { return numeroExpediente; }
    public void setNumeroExpediente(String v) { this.numeroExpediente = v; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String v) { this.mensaje = v; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime v) { this.fechaHora = v; }
    public String getEstadoEnvio() { return estadoEnvio; }
    public void setEstadoEnvio(String v) { this.estadoEnvio = v; }
    public int getIntentos() { return intentos; }
    public void setIntentos(int v) { this.intentos = v; }
    public int getReintentos() { return reintentos; }
    public void setReintentos(int v) { this.reintentos = v; }
    public LocalDateTime getProximoIntento() { return proximoIntento; }
    public void setProximoIntento(LocalDateTime v) { this.proximoIntento = v; }
}
