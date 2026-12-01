package pe.edu.unmsm.sgtd.servicio;

public class ErrorDerivacionException extends RuntimeException {
    private final CodigoError codigo;
    public ErrorDerivacionException(CodigoError codigo, String mensaje) { super(mensaje); this.codigo = codigo; }
    public ErrorDerivacionException(CodigoError codigo, String mensaje, Throwable causa) { super(mensaje, causa); this.codigo = codigo; }
    public CodigoError getCodigo() { return codigo; }
}
