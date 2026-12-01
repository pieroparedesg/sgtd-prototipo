package pe.edu.unmsm.sgtd.estado;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.Observacion;
import java.time.LocalDate;

public class EstadoEnTramite implements EstadoExpediente {
    @Override public boolean permiteDerivar() { return true; }
    @Override public void derivar(Expediente e, Area destino) { e.asignarArea(destino); } // FA01: conserva En trámite
    @Override public void observar(Expediente e, String motivo) {
        e.agregarObservacion(new Observacion(motivo, LocalDate.now()));
        e.cambiarEstado(new EstadoObservado());
    }
    @Override public void subsanar(Expediente e, String d) { throw new TransicionNoValidaException("subsanar", getNombre()); }
    @Override public void resolver(Expediente e) { e.cambiarEstado(new EstadoResuelto()); }
    @Override public String getNombre() { return "En trámite"; }
}
