package pe.edu.unmsm.sgtd.infraestructura;

import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Repositorio en memoria con área de preparación para poder revertir. Entrega copias. */
public class RepositorioExpedientesMemoria implements IRepositorioExpedientes {
    private final Map<String, Expediente> principal = new LinkedHashMap<>();
    private Map<String, Expediente> preparacion;

    @Override public Optional<Expediente> buscarPorNumero(String numero) {
        return Optional.ofNullable(principal.get(numero)).map(Expediente::copiar);
    }
    @Override public List<Expediente> obtenerExpedientesEnTramite() {
        List<Expediente> r = new ArrayList<>();
        for (Expediente e : principal.values())
            if (e.getEstado().getNombre().equals("En trámite")) r.add(e.copiar());
        return r;
    }
    @Override public List<Expediente> listarTodos() {
        List<Expediente> r = new ArrayList<>();
        for (Expediente e : principal.values()) r.add(e.copiar());
        return r;
    }
    @Override public void guardar(Expediente e) {
        (preparacion != null ? preparacion : principal).put(e.getNumero(), e.copiar());
    }
    void abrir() { preparacion = new LinkedHashMap<>(); }
    void confirmar() { principal.putAll(preparacion); preparacion = null; }
    void descartar() { preparacion = null; }
}
