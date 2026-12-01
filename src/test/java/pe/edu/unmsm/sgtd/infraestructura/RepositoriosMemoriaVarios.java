package pe.edu.unmsm.sgtd.infraestructura;

import pe.edu.unmsm.sgtd.dominio.AlertaPlazo;
import pe.edu.unmsm.sgtd.dominio.Notificacion;
import pe.edu.unmsm.sgtd.dominio.ReglaDerivacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioAlertas;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioNotificaciones;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioReglas;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class RepositoriosMemoriaVarios {
    private RepositoriosMemoriaVarios() { }

    public static class Reglas implements IRepositorioReglas {
        private final List<ReglaDerivacion> reglas = new ArrayList<>();
        public void agregar(ReglaDerivacion r) { reglas.add(r); }
        @Override public List<ReglaDerivacion> vigentesDe(String tipo) {
            return reglas.stream().filter(r -> r.isVigente() && r.getTipoTramite().equals(tipo)).toList();
        }
    }

    public static class Notificaciones implements IRepositorioNotificaciones {
        private final List<Notificacion> lista = new ArrayList<>();
        @Override public void guardar(Notificacion n) { if (!lista.contains(n)) lista.add(n); }
        @Override public List<Notificacion> pendientes() {
            return lista.stream().filter(n -> n.getEstadoEnvio() == pe.edu.unmsm.sgtd.dominio.EstadoEnvio.PENDIENTE).toList();
        }
        @Override public List<Notificacion> todas() { return List.copyOf(lista); }
    }

    public static class Alertas implements IRepositorioAlertas {
        private final List<AlertaPlazo> lista = new ArrayList<>();
        @Override public void guardar(AlertaPlazo a) { lista.add(a); }
        @Override public boolean existeDelDia(String numero, LocalDate dia) {
            return lista.stream().anyMatch(a -> a.numeroExpediente().equals(numero) && a.fechaHora().toLocalDate().equals(dia));
        }
        @Override public List<AlertaPlazo> todas() { return List.copyOf(lista); }
    }
}
