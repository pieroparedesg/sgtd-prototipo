package pe.edu.unmsm.sgtd.estrategia;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import java.util.Optional;

/** Interfaz del patrón Strategy: cada tipo de trámite determina su área de destino. */
public interface EstrategiaDerivacion {
    /** Devuelve el área siguiente de la ruta, o vacío si no hay una regla vigente aplicable (FE02). */
    Optional<Area> determinarAreaDestino(Expediente expediente);
}
