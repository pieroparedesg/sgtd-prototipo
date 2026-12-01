package pe.edu.unmsm.sgtd.estado;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;

/** Interfaz del patrón State: cada estado concreto decide qué operaciones acepta. */
public interface EstadoExpediente {
    boolean permiteDerivar();
    void derivar(Expediente e, Area destino);
    void observar(Expediente e, String motivo);
    void subsanar(Expediente e, String descripcion);
    void resolver(Expediente e);
    String getNombre();
}
