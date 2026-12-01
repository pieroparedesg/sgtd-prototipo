package pe.edu.unmsm.sgtd.estado;

/** Reconstruye el objeto de estado a partir de su nombre guardado en la base de datos. */
public final class EstadosFactory {
    private EstadosFactory() { }
    public static EstadoExpediente porNombre(String nombre) {
        return switch (nombre) {
            case "Registrado" -> new EstadoRegistrado();
            case "En trámite" -> new EstadoEnTramite();
            case "Observado" -> new EstadoObservado();
            case "Resuelto" -> new EstadoResuelto();
            default -> throw new IllegalArgumentException("Estado desconocido: " + nombre);
        };
    }
}
