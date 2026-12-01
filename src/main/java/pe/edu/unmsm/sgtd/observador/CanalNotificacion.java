package pe.edu.unmsm.sgtd.observador;

import pe.edu.unmsm.sgtd.dominio.Notificacion;

/** Puerto de salida: el canal real (correo, SMS) se puede cambiar sin tocar el servicio (RNF07). */
public interface CanalNotificacion {
    /** Un único intento de envío. Devuelve true si se entregó. */
    boolean enviar(Notificacion notificacion);
}
