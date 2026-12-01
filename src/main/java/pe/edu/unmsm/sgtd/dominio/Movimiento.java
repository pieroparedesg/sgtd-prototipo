package pe.edu.unmsm.sgtd.dominio;

import java.time.LocalDateTime;

/** Entrada del historial: registra cada acción realizada sobre el expediente. */
public record Movimiento(LocalDateTime fechaHora, String accion, String estadoAnterior, String estadoNuevo,
                         Area areaOrigen, Area areaDestino, String realizadoPor) { }
