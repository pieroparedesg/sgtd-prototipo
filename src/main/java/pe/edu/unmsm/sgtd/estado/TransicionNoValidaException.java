package pe.edu.unmsm.sgtd.estado;

public class TransicionNoValidaException extends RuntimeException {
    public TransicionNoValidaException(String operacion, String estado) {
        super("La operación '" + operacion + "' no es válida en el estado '" + estado + "'");
    }
}
