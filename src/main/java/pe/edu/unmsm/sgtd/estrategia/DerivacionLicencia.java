package pe.edu.unmsm.sgtd.estrategia;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;

/** Licencia de funcionamiento: Licencias y Fiscalización y, solo si requiere opinión legal, Asesoría Legal. */
public class DerivacionLicencia extends DerivacionPorRuta {
    public static final String TIPO = "Licencia de funcionamiento";
    public DerivacionLicencia(IRepositorioReglas reglas) { super(TIPO, reglas); }

    @Override
    protected boolean aplica(ReglaDerivacion r, Expediente e) {
        return !r.getAreaDestino().getNombre().equals("Asesoría Legal") || e.requiereOpinionLegal();
    }
}
