package pe.edu.unmsm.sgtd.servicio;

/** Resultado de registrar la recepción física de un expediente (lectura de su código QR). */
public record ResultadoRecepcion(Estado estado, String numeroExpediente, String area, String mensaje) {
    public enum Estado { REGISTRADA, YA_REGISTRADA, NO_ENCONTRADO, ESTADO_NO_VALIDO, AREA_INCORRECTA }
    public boolean exitosa() { return estado == Estado.REGISTRADA; }
}
