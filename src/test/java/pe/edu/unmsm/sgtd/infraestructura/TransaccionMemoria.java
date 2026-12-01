package pe.edu.unmsm.sgtd.infraestructura;

import pe.edu.unmsm.sgtd.servicio.Transaccion;

public class TransaccionMemoria implements Transaccion {
    private final RepositorioExpedientesMemoria repo;
    private boolean fallarAlConfirmar;
    private int reversiones;
    public TransaccionMemoria(RepositorioExpedientesMemoria repo) { this.repo = repo; }
    /** Solo para pruebas: simula un error al confirmar (FE03). */
    public void setFallarAlConfirmar(boolean f) { this.fallarAlConfirmar = f; }
    @Override public void iniciar() { repo.abrir(); }
    @Override public void confirmar() {
        if (fallarAlConfirmar) throw new IllegalStateException("Error simulado al confirmar la transacción");
        repo.confirmar();
    }
    /** Cantidad de veces que se revirtió la transacción (solo para pruebas). */
    public int getReversiones() { return reversiones; }
    @Override public void revertir() { reversiones++; repo.descartar(); }
}
