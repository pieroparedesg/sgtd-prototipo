package pe.edu.unmsm.sgtd.infraestructura;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Reloj controlable: permite avanzar el tiempo en las pruebas de plazos y reintentos. */
public class RelojManual extends Clock {
    private static final ZoneId ZONA = ZoneId.of("America/Lima");
    private Instant ahora;
    public RelojManual(LocalDateTime inicio) { this.ahora = inicio.atZone(ZONA).toInstant(); }
    public void avanzar(Duration d) { ahora = ahora.plus(d); }
    @Override public ZoneId getZone() { return ZONA; }
    @Override public Clock withZone(ZoneId zone) { return this; }
    @Override public Instant instant() { return ahora; }
}
