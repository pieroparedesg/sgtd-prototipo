package pe.edu.unmsm.sgtd.repositorio;

import pe.edu.unmsm.sgtd.dominio.AlertaPlazo;
import java.time.LocalDate;
import java.util.List;

public interface IRepositorioAlertas {
    void guardar(AlertaPlazo alerta);
    boolean existeDelDia(String numeroExpediente, LocalDate dia);
    List<AlertaPlazo> todas();
}
