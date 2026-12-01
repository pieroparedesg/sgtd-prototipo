package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.TipoTramite;
import pe.edu.unmsm.sgtd.estrategia.DerivacionAccesoInformacion;
import pe.edu.unmsm.sgtd.estrategia.DerivacionLicencia;
import pe.edu.unmsm.sgtd.estrategia.DerivacionReclamo;
import org.springframework.stereotype.Component;

/** Arma el TipoTramite del dominio y le asocia su estrategia de derivación (Strategy). */
@Component
public class Tipos {
    private final RepositorioReglasJpa reglas;
    public Tipos(RepositorioReglasJpa reglas) { this.reglas = reglas; }

    public TipoTramite tipo(TipoTramiteEntity e) {
        TipoTramite t = new TipoTramite(e.getNombre(), e.getPlazoDias());
        switch (e.getNombre()) {
            case DerivacionLicencia.TIPO -> t.setEstrategia(new DerivacionLicencia(reglas));
            case DerivacionReclamo.TIPO -> t.setEstrategia(new DerivacionReclamo(reglas));
            case DerivacionAccesoInformacion.TIPO -> t.setEstrategia(new DerivacionAccesoInformacion(reglas));
            default -> throw new IllegalStateException("Tipo de trámite sin estrategia: " + e.getNombre());
        }
        return t;
    }
}
