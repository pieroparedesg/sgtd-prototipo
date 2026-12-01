package pe.edu.unmsm.sgtd.estrategia;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;
import java.util.Comparator;
import java.util.Optional;

/**
 * Estrategia concreta por defecto: ruta secuencial definida por las ReglaDerivacion vigentes del trámite.
 * La usan los trámites cuya ruta no depende de datos del expediente (reclamo, acceso a la información):
 * un trámite nuevo de este tipo solo necesita sus reglas en la base de datos, no una clase nueva.
 * determinarAreaDestino es un método plantilla (Template Method): el paso "¿esta regla aplica?" es un
 * gancho que las estrategias con condiciones propias redefinen.
 */
public class DerivacionPorRuta implements EstrategiaDerivacion {
    private final String tipoTramite;
    private final IRepositorioReglas reglas;

    public DerivacionPorRuta(String tipoTramite, IRepositorioReglas reglas) {
        this.tipoTramite = tipoTramite; this.reglas = reglas;
    }

    @Override
    public final Optional<Area> determinarAreaDestino(Expediente e) {
        return reglas.vigentesDe(tipoTramite).stream()
                .filter(r -> r.getAreaOrigen().equals(e.getAreaActual()))
                .filter(r -> aplica(r, e))
                .min(Comparator.comparingInt(ReglaDerivacion::getOrden))
                .map(ReglaDerivacion::getAreaDestino);
    }

    /** Gancho: en una ruta secuencial simple, los pasos condicionados no se aplican. */
    protected boolean aplica(ReglaDerivacion regla, Expediente e) { return !regla.isCondicionada(); }
}
