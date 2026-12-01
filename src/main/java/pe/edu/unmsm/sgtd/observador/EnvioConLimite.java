package pe.edu.unmsm.sgtd.observador;

import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;

/**
 * RNF09: ejecuta el intento de envío en un hilo aparte y espera como máximo un tiempo límite.
 * Si el canal no responde a tiempo, la derivación no se retrasa: el intento se da por fallido y la
 * notificación, que ya está guardada en la cola, se reintenta después (RNF10).
 */
public class EnvioConLimite {
    private final ExecutorService hilos;
    private final Duration limite;

    public EnvioConLimite(ExecutorService hilos, Duration limite) { this.hilos = hilos; this.limite = limite; }

    public boolean intentar(BooleanSupplier envio) {
        Future<Boolean> resultado = hilos.submit(envio::getAsBoolean);
        try {
            return resultado.get(limite.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException ex) {
            resultado.cancel(true);
            return false;
        } catch (ExecutionException ex) {
            return false;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public Duration getLimite() { return limite; }
}
