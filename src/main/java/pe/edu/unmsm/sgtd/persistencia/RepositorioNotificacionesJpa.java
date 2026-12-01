package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.EstadoEnvio;
import pe.edu.unmsm.sgtd.dominio.Notificacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class RepositorioNotificacionesJpa implements IRepositorioNotificaciones {
    private final NotificacionJpa jpa;
    private final FuncionarioJpa funcionarios;
    private final Catalogo catalogo;

    public RepositorioNotificacionesJpa(NotificacionJpa jpa, FuncionarioJpa funcionarios, Catalogo catalogo) {
        this.jpa = jpa; this.funcionarios = funcionarios; this.catalogo = catalogo;
    }

    @Override
    public void guardar(Notificacion n) {
        NotificacionEntity ent = n.getId() == null ? new NotificacionEntity()
                : jpa.findById(n.getId()).orElseGet(NotificacionEntity::new);
        ent.setDestinatario(funcionarios.findByCorreo(n.getDestinatario().getCorreo()).orElseThrow());
        ent.setNumeroExpediente(n.getNumeroExpediente());
        ent.setMensaje(n.getMensaje());
        ent.setFechaHora(n.getFechaHora());
        ent.setEstadoEnvio(n.getEstadoEnvio().name());
        ent.setIntentos(n.getIntentos());
        ent.setReintentos(n.getReintentos());
        ent.setProximoIntento(n.getProximoIntento());
        n.setId(jpa.save(ent).getId());
    }

    @Override public List<Notificacion> pendientes() { return jpa.findByEstadoEnvio(EstadoEnvio.PENDIENTE.name()).stream().map(this::aDominio).toList(); }
    @Override public List<Notificacion> todas() { return jpa.findAllByOrderByIdDesc().stream().map(this::aDominio).toList(); }

    private Notificacion aDominio(NotificacionEntity e) {
        Notificacion n = new Notificacion(catalogo.funcionario(e.getDestinatario()), e.getNumeroExpediente(), e.getMensaje(), e.getFechaHora());
        n.setId(e.getId());
        n.restaurar(EstadoEnvio.valueOf(e.getEstadoEnvio()), e.getIntentos(), e.getReintentos(), e.getProximoIntento());
        return n;
    }
}
