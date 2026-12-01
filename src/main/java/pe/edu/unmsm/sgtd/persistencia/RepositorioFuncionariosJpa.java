package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.Funcionario;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioFuncionarios;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador JPA del puerto IRepositorioFuncionarios. */
@Component
@Transactional(readOnly = true)
public class RepositorioFuncionariosJpa implements IRepositorioFuncionarios {
    private final FuncionarioJpa jpa;
    private final Catalogo catalogo;

    public RepositorioFuncionariosJpa(FuncionarioJpa jpa, Catalogo catalogo) { this.jpa = jpa; this.catalogo = catalogo; }

    @Override
    public Optional<Funcionario> buscarPorCorreo(String correo) { return jpa.findByCorreo(correo).map(catalogo::funcionario); }
}
