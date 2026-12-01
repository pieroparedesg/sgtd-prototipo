package pe.edu.unmsm.sgtd.infraestructura;

import pe.edu.unmsm.sgtd.dominio.Notificacion;
import pe.edu.unmsm.sgtd.observador.CanalNotificacion;
import java.util.ArrayList;
import java.util.List;

/** Canal simulado del prototipo (en lugar de correo real). Se puede poner no disponible para probar FA02. */
public class CanalSimulado implements CanalNotificacion {
    private boolean disponible = true;
    private long demoraMs = 0;          // para simular un canal lento (RNF09)
    private final List<String> entregados = java.util.Collections.synchronizedList(new ArrayList<>());

    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public boolean isDisponible() { return disponible; }
    public void setDemoraMs(long demoraMs) { this.demoraMs = demoraMs; }
    public List<String> getEntregados() { return entregados; }

    @Override
    public boolean enviar(Notificacion n) {
        if (demoraMs > 0) {
            try { Thread.sleep(demoraMs); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); return false; }
        }
        if (!disponible) return false;
        entregados.add("Para " + n.getDestinatario().getNombres() + " <" + n.getDestinatario().getCorreo() + ">: " + n.getMensaje());
        return true;
    }
}
