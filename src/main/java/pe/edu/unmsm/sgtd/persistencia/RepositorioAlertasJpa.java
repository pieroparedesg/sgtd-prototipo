package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.AlertaPlazo;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class RepositorioAlertasJpa implements IRepositorioAlertas {
    private final AlertaPlazoJpa jpa;
    private final AreaJpa areas;
    private final Catalogo catalogo;

    public RepositorioAlertasJpa(AlertaPlazoJpa jpa, AreaJpa areas, Catalogo catalogo) { this.jpa = jpa; this.areas = areas; this.catalogo = catalogo; }

    @Override public void guardar(AlertaPlazo a) {
        jpa.save(new AlertaPlazoEntity(a.numeroExpediente(), areas.findByNombre(a.area().getNombre()).orElseThrow(), a.diasRestantes(), a.fechaHora()));
    }
    @Override public boolean existeDelDia(String numero, LocalDate dia) {
        return jpa.existsByNumeroExpedienteAndFechaHoraBetween(numero, dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());
    }
    @Override public List<AlertaPlazo> todas() {
        return jpa.findAllByOrderByIdDesc().stream()
                .map(e -> new AlertaPlazo(e.getNumeroExpediente(), catalogo.area(e.getArea()), e.getDiasRestantes(), e.getFechaHora())).toList();
    }
}
