package pe.edu.unmsm.sgtd.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionJpa extends JpaRepository<NotificacionEntity, Long> {
    List<NotificacionEntity> findByEstadoEnvio(String estadoEnvio);
    List<NotificacionEntity> findAllByOrderByIdDesc();
}
