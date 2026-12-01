package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.TipoTramite;
import pe.edu.unmsm.sgtd.estrategia.DerivacionLicencia;
import pe.edu.unmsm.sgtd.estrategia.DerivacionPorRuta;
import org.springframework.stereotype.Component;

/** Arma el TipoTramite del dominio y le asocia su estrategia de derivación (Strategy). */
@Component
public class Tipos {
    private final RepositorioReglasJpa reglas;
    public Tipos(RepositorioReglasJpa reglas) { this.reglas = reglas; }

    public TipoTramite tipo(TipoTramiteEntity e) {
        TipoTramite t = new TipoTramite(e.getNombre(), e.getPlazoDias());
        // Solo la licencia tiene una regla propia; los demás trámites siguen su ruta tal como está en los datos.
        t.setEstrategia(TipoTramite.LICENCIA.equals(e.getNombre())
                ? new DerivacionLicencia(reglas)
                : new DerivacionPorRuta(e.getNombre(), reglas));
        return t;
    }
}
