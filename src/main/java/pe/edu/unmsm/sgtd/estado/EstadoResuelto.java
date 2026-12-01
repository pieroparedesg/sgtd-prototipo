package pe.edu.unmsm.sgtd.estado;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.Expediente;

public class EstadoResuelto implements EstadoExpediente {
    @Override public boolean permiteDerivar() { return false; }
    @Override public void derivar(Expediente e, Area destino) { throw new TransicionNoValidaException("derivar", getNombre()); }
    @Override public void observar(Expediente e, String motivo) { throw new TransicionNoValidaException("observar", getNombre()); }
    @Override public void subsanar(Expediente e, String d) { throw new TransicionNoValidaException("subsanar", getNombre()); }
    @Override public void resolver(Expediente e) { throw new TransicionNoValidaException("resolver", getNombre()); }
    @Override public String getNombre() { return "Resuelto"; }
}
