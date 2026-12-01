package pe.edu.unmsm.sgtd.repositorio;

import pe.edu.unmsm.sgtd.dominio.Usuario;
import java.util.List;
import java.util.Optional;

public interface IRepositorioUsuarios {
    List<Usuario> listarTodos();
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorEmail(String email);
    Usuario guardar(Usuario usuario);
}
