package pe.edu.unmsm.sgtd.servicio;

/** Límite transaccional: la implementación depende de la infraestructura (memoria, JPA). */
public interface Transaccion {
    void iniciar();
    void confirmar();
    void revertir();
}
