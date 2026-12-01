package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.servicio.Transaccion;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/** Transacción de la derivación sobre MySQL: la derivación y el movimiento se guardan juntos o ninguno (RNF05). */
@Component
public class TransaccionSpring implements Transaccion {
    private final PlatformTransactionManager tm;
    private final ThreadLocal<TransactionStatus> actual = new ThreadLocal<>();

    public TransaccionSpring(PlatformTransactionManager tm) { this.tm = tm; }

    @Override public void iniciar() { actual.set(tm.getTransaction(new DefaultTransactionDefinition())); }

    @Override public void confirmar() {
        TransactionStatus s = actual.get();
        actual.remove();
        tm.commit(s);
    }

    @Override public void revertir() {
        TransactionStatus s = actual.get();
        actual.remove();
        if (s != null && !s.isCompleted()) tm.rollback(s);
    }
}
