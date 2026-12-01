package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.Usuario;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioUsuarios;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class RepositorioUsuariosJpa implements IRepositorioUsuarios {
    private final UsuarioJpa jpa;
    public RepositorioUsuariosJpa(UsuarioJpa jpa) { this.jpa = jpa; }

    @Override public List<Usuario> listarTodos() { return jpa.findAll(Sort.by("id")).stream().map(this::dominio).toList(); }
    @Override public Optional<Usuario> buscarPorId(Long id) { return jpa.findById(id).map(this::dominio); }
    @Override public Optional<Usuario> buscarPorEmail(String email) { return jpa.findByEmail(email).map(this::dominio); }

    @Override
    public Usuario guardar(Usuario u) {
        UsuarioEntity e = u.id() == null ? null : jpa.findById(u.id()).orElse(null);
        if (e == null) return dominio(jpa.save(new UsuarioEntity(u.email(), u.nombreCompleto(), u.claveHash(), u.rol(), u.activo())));
        e.setActivo(u.activo());   // tras la creación solo se modifican el estado y el rol
        e.setRol(u.rol());
        return dominio(e);
    }

    private Usuario dominio(UsuarioEntity e) {
        return new Usuario(e.getId(), e.getEmail(), e.getNombreCompleto(), e.getClaveHash(), e.getRol(), e.isActivo());
    }
}
