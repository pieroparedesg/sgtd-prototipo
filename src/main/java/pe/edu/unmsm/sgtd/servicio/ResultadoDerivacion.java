package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.Area;

public record ResultadoDerivacion(String numeroExpediente, Area areaDestino, String estadoNuevo, boolean notificacionPendiente) { }
