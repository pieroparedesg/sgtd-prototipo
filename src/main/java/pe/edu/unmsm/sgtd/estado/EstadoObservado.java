package pe.edu.unmsm.sgtd.estado;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.Observacion;
import pe.edu.unmsm.sgtd.dominio.Subsanacion;
import java.time.LocalDate;

public class EstadoObservado implements EstadoExpediente {
    @Override public boolean permiteDerivar() { return false; }
    @Override public void derivar(Expediente e, Area destino) { throw new TransicionNoValidaException("derivar", getNombre()); }
    @Override public void observar(Expediente e, String motivo) { throw new TransicionNoValidaException("observar", getNombre()); }
    @Override public void subsanar(Expediente e, String descripcion) {
        for (Observacion o : e.getObservaciones()) {
            if (!o.estaSubsanada()) { o.subsanar(new Subsanacion(descripcion, LocalDate.now())); break; }
        }
        e.cambiarEstado(new EstadoEnTramite());
    }
    @Override public void resolver(Expediente e) { throw new TransicionNoValidaException("resolver", getNombre()); }
    @Override public String getNombre() { return "Observado"; }
}
