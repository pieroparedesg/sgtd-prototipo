package pe.edu.unmsm.sgtd.observador;

import pe.edu.unmsm.sgtd.dominio.EventoDerivacion;

/** Interfaz del patrón Observer. */
public interface ObservadorDerivacion {
    enum Momento { DENTRO_DE_TRANSACCION, DESPUES_DE_CONFIRMAR }
    Momento momento();
    void alDerivar(EventoDerivacion evento);
}
