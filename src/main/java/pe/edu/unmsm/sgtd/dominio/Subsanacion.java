package pe.edu.unmsm.sgtd.dominio;

import java.time.LocalDate;

/** Respuesta que atiende una observación. */
public record Subsanacion(String descripcion, LocalDate fecha) { }
