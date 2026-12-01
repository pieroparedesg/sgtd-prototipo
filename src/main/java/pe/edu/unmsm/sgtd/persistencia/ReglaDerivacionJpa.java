package pe.edu.unmsm.sgtd.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReglaDerivacionJpa extends JpaRepository<ReglaDerivacionEntity, Long> {
    List<ReglaDerivacionEntity> findByTipoTramiteAndVigenteTrue(String tipoTramite);
}
