package pe.edu.unmsm.sgtd.observador;

import pe.edu.unmsm.sgtd.dominio.EventoDerivacion;
import pe.edu.unmsm.sgtd.dominio.Movimiento;

/** Crea el Movimiento dentro de la misma transacción que la derivación (RNF05). */
public class RegistroHistorial implements ObservadorDerivacion {
    @Override public Momento momento() { return Momento.DENTRO_DE_TRANSACCION; }
    @Override public void alDerivar(EventoDerivacion ev) {
        ev.getExpediente().agregarMovimiento(new Movimiento(
                ev.getFechaHora(), "Derivación", ev.getEstadoAnterior(), ev.getEstadoNuevo(),
                ev.getAreaOrigen(), ev.getAreaDestino(), ev.getRealizadoPor().getNombres()));
    }
}
