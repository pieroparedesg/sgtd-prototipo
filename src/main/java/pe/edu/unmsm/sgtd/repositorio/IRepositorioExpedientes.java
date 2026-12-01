package pe.edu.unmsm.sgtd.repositorio;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import java.util.List;
import java.util.Optional;

public interface IRepositorioExpedientes {
    Optional<Expediente> buscarPorNumero(String numero);
    List<Expediente> obtenerExpedientesEnTramite();
    List<Expediente> listarTodos();
    void guardar(Expediente expediente);
}
