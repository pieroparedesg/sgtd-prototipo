package pe.edu.unmsm.sgtd.estrategia;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;
import java.util.Comparator;
import java.util.Optional;

/** Base común: busca en las ReglaDerivacion vigentes el paso cuyo origen es el área actual. */
public abstract class DerivacionPorRuta implements EstrategiaDerivacion {
    private final String tipoTramite;
    private final IRepositorioReglas reglas;

    protected DerivacionPorRuta(String tipoTramite, IRepositorioReglas reglas) {
        this.tipoTramite = tipoTramite; this.reglas = reglas;
    }

    @Override
    public Optional<Area> determinarAreaDestino(Expediente e) {
        return reglas.vigentesDe(tipoTramite).stream()
                .filter(r -> r.getAreaOrigen().equals(e.getAreaActual()))
                .filter(r -> aplica(r, e))
                .min(Comparator.comparingInt(ReglaDerivacion::getOrden))
                .map(ReglaDerivacion::getAreaDestino);
    }

    /** Punto de extensión para condiciones propias del trámite. */
    protected boolean aplica(ReglaDerivacion regla, Expediente e) { return true; }
}
