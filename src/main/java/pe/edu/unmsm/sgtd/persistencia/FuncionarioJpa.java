package pe.edu.unmsm.sgtd.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuncionarioJpa extends JpaRepository<FuncionarioEntity, Long> {
    Optional<FuncionarioEntity> findFirstByAreaAndResponsableTrue(AreaEntity area);
    Optional<FuncionarioEntity> findByCorreo(String correo);
}
