package pe.edu.unmsm.sgtd.web;

import pe.edu.unmsm.sgtd.dominio.EstadoEnvio;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Avisos para la interfaz (solo lectura): alertas de plazo y estado de las notificaciones, lo más reciente primero.
 * Los usan los "Avisos recientes" de la bandeja y la campana de la cabecera. No cambia ni guarda nada.
 */
@Component
public class AvisosRecientes {
    /** Un aviso: tipo (plazo, enviada, pendiente o fallida), título, texto, expediente y fecha. */
    public record Aviso(String tipo, String titulo, String texto, String numero, LocalDateTime fechaHora) {
        public boolean requiereAtencion() { return !"enviada".equals(tipo); }
    }

    private final IRepositorioAlertas alertas;
    private final IRepositorioNotificaciones notificaciones;

    public AvisosRecientes(IRepositorioAlertas alertas, IRepositorioNotificaciones notificaciones) {
        this.alertas = alertas; this.notificaciones = notificaciones;
    }

    /** Todos los avisos, del más reciente al más antiguo. */
    public List<Aviso> todos() {
        List<Aviso> lista = new ArrayList<>();
        alertas.todas().forEach(a -> lista.add(new Aviso("plazo", "Plazo por vencer en " + a.numeroExpediente(),
                a.area().getNombre() + " · " + (a.diasRestantes() == 1 ? "queda 1 día" : "quedan " + a.diasRestantes() + " días"),
                a.numeroExpediente(), a.fechaHora())));
        notificaciones.todas().forEach(n -> {
            boolean enviada = n.getEstadoEnvio() == EstadoEnvio.ENVIADA;
            boolean fallida = n.getEstadoEnvio() == EstadoEnvio.FALLIDA;
            String para = n.getDestinatario() == null ? "el área" : n.getDestinatario().getNombres();
            lista.add(new Aviso(enviada ? "enviada" : (fallida ? "fallida" : "pendiente"),
                    (enviada ? "Aviso enviado a " : (fallida ? "Aviso no entregado a " : "Aviso pendiente para ")) + para,
                    n.getMensaje(), n.getNumeroExpediente(), n.getFechaHora()));
        });
        lista.sort(Comparator.comparing(Aviso::fechaHora, Comparator.nullsLast(Comparator.reverseOrder())));
        return lista;
    }

    /** Los primeros {@code limite} avisos de {@link #todos()}. */
    public static List<Aviso> primeros(List<Aviso> todos, int limite) {
        return todos.size() > limite ? List.copyOf(todos.subList(0, limite)) : todos;
    }
}
