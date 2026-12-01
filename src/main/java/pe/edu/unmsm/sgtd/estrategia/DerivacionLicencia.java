package pe.edu.unmsm.sgtd.estrategia;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import pe.edu.unmsm.sgtd.dominio.TipoTramite;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;

/**
 * Estrategia de la licencia de funcionamiento: su ruta depende de un dato del expediente.
 * Los pasos condicionados (en los datos: Licencias y Fiscalización → Asesoría Legal) solo se aplican
 * si el expediente requiere opinión legal.
 */
public class DerivacionLicencia extends DerivacionPorRuta {
    public DerivacionLicencia(IRepositorioReglas reglas) { super(TipoTramite.LICENCIA, reglas); }

    @Override
    protected boolean aplica(ReglaDerivacion regla, Expediente e) {
        return !regla.isCondicionada() || e.requiereOpinionLegal();
    }
}
