package pe.edu.unmsm.sgtd.repositorio;

import pe.edu.unmsm.sgtd.dominio.Notificacion;
import java.util.List;

public interface IRepositorioNotificaciones {
    void guardar(Notificacion notificacion);
    List<Notificacion> pendientes();
    List<Notificacion> todas();
}
