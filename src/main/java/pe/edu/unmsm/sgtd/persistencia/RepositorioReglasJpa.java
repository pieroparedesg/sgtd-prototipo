package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class RepositorioReglasJpa implements IRepositorioReglas {
    private final ReglaDerivacionJpa jpa;
    private final Catalogo catalogo;
    public RepositorioReglasJpa(ReglaDerivacionJpa jpa, Catalogo catalogo) { this.jpa = jpa; this.catalogo = catalogo; }

    @Override
    public List<ReglaDerivacion> vigentesDe(String tipoTramite) {
        return jpa.findByTipoTramiteAndVigenteTrue(tipoTramite).stream()
                .map(r -> new ReglaDerivacion(r.getTipoTramite(), catalogo.area(r.getAreaOrigen()),
                        catalogo.area(r.getAreaDestino()), r.getOrden(), r.isVigente(), r.isCondicionada()))
                .toList();
    }
}
