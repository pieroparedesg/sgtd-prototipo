package pe.edu.unmsm.sgtd.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AreaJpa extends JpaRepository<AreaEntity, Long> {
    Optional<AreaEntity> findByNombre(String nombre);
}
