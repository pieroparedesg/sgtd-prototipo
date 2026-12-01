package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.estado.EstadosFactory;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador de persistencia: traduce entre el dominio y las tablas de MySQL. */
@Component
@Transactional
public class RepositorioExpedientesJpa implements IRepositorioExpedientes {
    private final ExpedienteJpa jpa;
    private final AreaJpa areas;
    private final TipoTramiteJpa tipoJpa;
    private final Catalogo catalogo;
    private final Tipos tipos;

    public RepositorioExpedientesJpa(ExpedienteJpa jpa, AreaJpa areas, TipoTramiteJpa tipoJpa, Catalogo catalogo, Tipos tipos) {
        this.jpa = jpa; this.areas = areas; this.tipoJpa = tipoJpa; this.catalogo = catalogo; this.tipos = tipos;
    }

    @Override public Optional<Expediente> buscarPorNumero(String numero) { return jpa.findByNumero(numero).map(this::aDominio); }
    @Override public List<Expediente> obtenerExpedientesEnTramite() { return jpa.findByEstado("En trámite").stream().map(this::aDominio).toList(); }
    @Override public List<Expediente> listarTodos() { return jpa.findAllByOrderByNumeroAsc().stream().map(this::aDominio).toList(); }

    @Override
    public void guardar(Expediente e) {
        ExpedienteEntity ent = jpa.findByNumero(e.getNumero()).orElseGet(() -> new ExpedienteEntity(e.getNumero()));
        ent.setAsunto(e.getAsunto());
        ent.setInteresado(e.getInteresado());
        ent.setFechaRecepcion(e.getFechaRecepcion());
        ent.setTipoTramite(tipoJpa.findByNombre(e.getTipoTramite().getNombre()).orElseThrow());
        ent.setAreaActual(entidad(e.getAreaActual()));
        ent.setEstado(e.getEstado().getNombre());
        ent.setRequiereOpinionLegal(e.requiereOpinionLegal());
        // El historial solo crece: se agregan los movimientos nuevos
        for (int i = ent.getMovimientos().size(); i < e.getHistorial().size(); i++) {
            Movimiento m = e.getHistorial().get(i);
            ent.getMovimientos().add(new MovimientoEntity(ent, m.fechaHora(), m.accion(), m.estadoAnterior(),
                    m.estadoNuevo(), entidad(m.areaOrigen()), entidad(m.areaDestino()), m.realizadoPor()));
        }
        ent.getObservaciones().clear();
        for (Observacion o : e.getObservaciones()) {
            Subsanacion s = o.getSubsanacion();
            ent.getObservaciones().add(new ObservacionEntity(ent, o.getMotivo(), o.getFecha(),
                    s == null ? null : s.descripcion(), s == null ? null : s.fecha()));
        }
        jpa.save(ent);
    }

    private AreaEntity entidad(Area a) {
        return a == null ? null : areas.findByNombre(a.getNombre()).orElseThrow();
    }

    private Expediente aDominio(ExpedienteEntity ent) {
        Expediente e = new Expediente(ent.getNumero(), ent.getAsunto(), ent.getInteresado(), ent.getFechaRecepcion(),
                tipos.tipo(ent.getTipoTramite()), catalogo.area(ent.getAreaActual()), ent.isRequiereOpinionLegal());
        List<Movimiento> movimientos = new ArrayList<>();
        for (MovimientoEntity m : ent.getMovimientos())
            movimientos.add(new Movimiento(m.getFechaHora(), m.getAccion(), m.getEstadoAnterior(), m.getEstadoNuevo(),
                    m.getAreaOrigen() == null ? null : catalogo.area(m.getAreaOrigen()),
                    m.getAreaDestino() == null ? null : catalogo.area(m.getAreaDestino()), m.getRealizadoPor()));
        List<Observacion> observaciones = new ArrayList<>();
        for (ObservacionEntity o : ent.getObservaciones()) {
            Observacion ob = new Observacion(o.getMotivo(), o.getFecha());
            if (o.getSubsanacionDescripcion() != null)
                ob.subsanar(new Subsanacion(o.getSubsanacionDescripcion(), o.getSubsanacionFecha()));
            observaciones.add(ob);
        }
        e.restaurar(EstadosFactory.porNombre(ent.getEstado()), movimientos, observaciones);
        return e;
    }
}
