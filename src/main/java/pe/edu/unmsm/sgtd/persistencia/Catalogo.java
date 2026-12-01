package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Funcionario;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Convierte las entidades de áreas y funcionarios en objetos del dominio. */
@Component
@Transactional
public class Catalogo {
    private final FuncionarioJpa funcionarios;
    public Catalogo(FuncionarioJpa funcionarios) { this.funcionarios = funcionarios; }

    public Area area(AreaEntity e) {
        Area a = new Area(e.getNombre());
        funcionarios.findFirstByAreaAndResponsableTrue(e)
                .ifPresent(f -> a.setResponsable(new Funcionario(f.getNombres(), f.getCorreo(), f.getRol(), a)));
        return a;
    }

    public Funcionario funcionario(FuncionarioEntity f) {
        Area a = area(f.getArea());
        return new Funcionario(f.getNombres(), f.getCorreo(), f.getRol(), a);
    }
}
