package pe.edu.unmsm.sgtd.infraestructura;

import pe.edu.unmsm.sgtd.dominio.Notificacion;
import pe.edu.unmsm.sgtd.observador.CanalNotificacion;
import java.util.ArrayList;
import java.util.List;

/** Canal simulado del prototipo (en lugar de correo real). Se puede poner no disponible para probar FA02. */
public class CanalSimulado implements CanalNotificacion {
    private boolean disponible = true;
    private final List<String> entregados = new ArrayList<>();

    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public boolean isDisponible() { return disponible; }
    public List<String> getEntregados() { return entregados; }

    @Override
    public boolean enviar(Notificacion n) {
        if (!disponible) return false;
        entregados.add("Para " + n.getDestinatario().getNombres() + " <" + n.getDestinatario().getCorreo() + ">: " + n.getMensaje());
        return true;
    }
}
