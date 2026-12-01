package pe.edu.unmsm.sgtd.persistencia;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertaPlazoJpa extends JpaRepository<AlertaPlazoEntity, Long> {
    boolean existsByNumeroExpedienteAndFechaHoraBetween(String numero, LocalDateTime desde, LocalDateTime hasta);
    List<AlertaPlazoEntity> findAllByOrderByIdDesc();
}
