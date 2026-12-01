package pe.edu.unmsm.sgtd.dominio;

/** Servidor municipal que opera el sistema según su rol. */
public class Funcionario {
    private final String nombres;
    private final String correo;
    private final String rol;
    private Area area;

    public Funcionario(String nombres, String correo, String rol, Area area) {
        this.nombres = nombres; this.correo = correo; this.rol = rol; this.area = area;
    }
    public String getNombres() { return nombres; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public Area getArea() { return area; }
    @Override public String toString() { return nombres; }
}
