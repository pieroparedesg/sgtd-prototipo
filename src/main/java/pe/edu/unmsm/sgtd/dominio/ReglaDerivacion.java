package pe.edu.unmsm.sgtd.dominio;

/**
 * Paso de la ruta de derivación de un tipo de trámite: origen, destino y orden.
 * Un paso "condicionado" solo se aplica si la estrategia del trámite lo habilita para el expediente
 * (por ejemplo, el paso a Asesoría Legal de una licencia que requiere opinión legal). Así las áreas
 * de cada ruta viven en los datos y no en el código.
 */
public class ReglaDerivacion {
    private final String tipoTramite;
    private final Area areaOrigen;
    private final Area areaDestino;
    private final int orden;
    private final boolean vigente;
    private final boolean condicionada;

    public ReglaDerivacion(String tipoTramite, Area areaOrigen, Area areaDestino, int orden, boolean vigente, boolean condicionada) {
        this.tipoTramite = tipoTramite; this.areaOrigen = areaOrigen; this.areaDestino = areaDestino;
        this.orden = orden; this.vigente = vigente; this.condicionada = condicionada;
    }
    public ReglaDerivacion(String tipoTramite, Area areaOrigen, Area areaDestino, int orden, boolean vigente) {
        this(tipoTramite, areaOrigen, areaDestino, orden, vigente, false);
    }
    public String getTipoTramite() { return tipoTramite; }
    public Area getAreaOrigen() { return areaOrigen; }
    public Area getAreaDestino() { return areaDestino; }
    public int getOrden() { return orden; }
    public boolean isVigente() { return vigente; }
    public boolean isCondicionada() { return condicionada; }
}
