package pe.edu.unmsm.sgtd.servicio;

/** Error de validación en la gestión de usuarios; el mensaje se muestra tal cual al administrador. */
public class ErrorUsuarioException extends RuntimeException {
    public ErrorUsuarioException(String mensaje) { super(mensaje); }
}
