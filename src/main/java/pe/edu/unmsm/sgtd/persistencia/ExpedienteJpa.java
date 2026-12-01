package pe.edu.unmsm.sgtd.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpedienteJpa extends JpaRepository<ExpedienteEntity, Long> {
    Optional<ExpedienteEntity> findByNumero(String numero);
    List<ExpedienteEntity> findByEstado(String estado);
    List<ExpedienteEntity> findAllByOrderByNumeroAsc();
}
