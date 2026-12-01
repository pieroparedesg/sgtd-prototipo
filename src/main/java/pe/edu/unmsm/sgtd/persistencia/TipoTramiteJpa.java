package pe.edu.unmsm.sgtd.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoTramiteJpa extends JpaRepository<TipoTramiteEntity, Long> {
    Optional<TipoTramiteEntity> findByNombre(String nombre);
}
