package pe.edu.unmsm.sgtd.dominio;

import java.time.LocalDateTime;

/** Aviso generado cuando el plazo de atención de un expediente está próximo a vencer o venció. */
public record AlertaPlazo(String numeroExpediente, Area area, long diasRestantes, LocalDateTime fechaHora) { }
