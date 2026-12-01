package pe.edu.unmsm.sgtd.repositorio;

import pe.edu.unmsm.sgtd.dominio.Funcionario;
import java.util.Optional;

/** Puerto de acceso a los funcionarios. Una cuenta de usuario se asocia a su funcionario por el correo. */
public interface IRepositorioFuncionarios {
    Optional<Funcionario> buscarPorCorreo(String correo);
}
