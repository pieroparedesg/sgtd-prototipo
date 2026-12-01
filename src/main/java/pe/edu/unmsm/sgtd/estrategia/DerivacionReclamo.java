package pe.edu.unmsm.sgtd.estrategia;

import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;

/** Reclamo por servicios públicos: Servicios Públicos y luego Secretaría General. */
public class DerivacionReclamo extends DerivacionPorRuta {
    public static final String TIPO = "Reclamo por servicios públicos";
    public DerivacionReclamo(IRepositorioReglas reglas) { super(TIPO, reglas); }
}
