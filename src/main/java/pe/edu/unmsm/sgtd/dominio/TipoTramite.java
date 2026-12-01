package pe.edu.unmsm.sgtd.dominio;

import pe.edu.unmsm.sgtd.estrategia.EstrategiaDerivacion;

/** Clasificación del expediente; define su plazo de atención y su estrategia de derivación. */
public class TipoTramite {
    private final String nombre;
    private final int plazoDias;
    private EstrategiaDerivacion estrategia;

    public TipoTramite(String nombre, int plazoDias) { this.nombre = nombre; this.plazoDias = plazoDias; }
    public String getNombre() { return nombre; }
    public int getPlazoDias() { return plazoDias; }
    public EstrategiaDerivacion getEstrategia() { return estrategia; }
    public void setEstrategia(EstrategiaDerivacion estrategia) { this.estrategia = estrategia; }
    @Override public String toString() { return nombre; }
}
