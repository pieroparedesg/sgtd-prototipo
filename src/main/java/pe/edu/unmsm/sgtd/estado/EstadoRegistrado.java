package pe.edu.unmsm.sgtd.estado;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;

public class EstadoRegistrado implements EstadoExpediente {
    @Override public boolean permiteDerivar() { return true; }
    @Override public void derivar(Expediente e, Area destino) {
        e.asignarArea(destino);
        e.cambiarEstado(new EstadoEnTramite());
    }
    @Override public void observar(Expediente e, String motivo) { throw new TransicionNoValidaException("observar", getNombre()); }
    @Override public void subsanar(Expediente e, String d) { throw new TransicionNoValidaException("subsanar", getNombre()); }
    @Override public void resolver(Expediente e) { throw new TransicionNoValidaException("resolver", getNombre()); }
    @Override public String getNombre() { return "Registrado"; }
}
