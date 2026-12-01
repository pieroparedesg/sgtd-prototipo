package pe.edu.unmsm.sgtd.dominio;

import java.time.LocalDate;

/** Motivo por el que un funcionario observa el expediente. */
public class Observacion {
    private final String motivo;
    private final LocalDate fecha;
    private Subsanacion subsanacion;

    public Observacion(String motivo, LocalDate fecha) { this.motivo = motivo; this.fecha = fecha; }
    public String getMotivo() { return motivo; }
    public LocalDate getFecha() { return fecha; }
    public Subsanacion getSubsanacion() { return subsanacion; }
    public boolean estaSubsanada() { return subsanacion != null; }
    public void subsanar(Subsanacion s) { this.subsanacion = s; }
}
