package pe.edu.unmsm.sgtd.repositorio;

import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import java.util.List;

public interface IRepositorioReglas {
    List<ReglaDerivacion> vigentesDe(String tipoTramite);
}
