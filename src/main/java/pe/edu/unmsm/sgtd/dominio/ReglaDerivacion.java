package pe.edu.unmsm.sgtd.dominio;

/** Paso de la ruta de derivación de un tipo de trámite: origen, destino y orden. */
public class ReglaDerivacion {
    private final String tipoTramite;
    private final Area areaOrigen;
    private final Area areaDestino;
    private final int orden;
    private final boolean vigente;

    public ReglaDerivacion(String tipoTramite, Area areaOrigen, Area areaDestino, int orden, boolean vigente) {
        this.tipoTramite = tipoTramite; this.areaOrigen = areaOrigen; this.areaDestino = areaDestino;
        this.orden = orden; this.vigente = vigente;
    }
    public String getTipoTramite() { return tipoTramite; }
    public Area getAreaOrigen() { return areaOrigen; }
    public Area getAreaDestino() { return areaDestino; }
    public int getOrden() { return orden; }
    public boolean isVigente() { return vigente; }
}
