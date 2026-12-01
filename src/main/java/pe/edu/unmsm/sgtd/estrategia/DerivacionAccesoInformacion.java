package pe.edu.unmsm.sgtd.estrategia;

import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;

/** Acceso a la información pública: directo a Secretaría General. */
public class DerivacionAccesoInformacion extends DerivacionPorRuta {
    public static final String TIPO = "Solicitud de acceso a la información pública";
    public DerivacionAccesoInformacion(IRepositorioReglas reglas) { super(TIPO, reglas); }
}
