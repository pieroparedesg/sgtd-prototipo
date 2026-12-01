package pe.edu.unmsm.sgtd.observador;

import pe.edu.unmsm.sgtd.dominio.EventoDerivacion;

/**
 * Interfaz del patrón Observer. Los observadores reaccionan a una derivación ya confirmada; son reacciones
 * opcionales y desacopladas (avisar al destinatario y, en el futuro, al interesado). El historial no es un
 * observador: es parte obligatoria de la derivación y lo registra el propio Expediente (RNF01, RNF05).
 */
public interface ObservadorDerivacion {
    void alDerivar(EventoDerivacion evento);
}
