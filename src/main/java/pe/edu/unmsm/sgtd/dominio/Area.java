package pe.edu.unmsm.sgtd.dominio;

import java.util.Objects;

/** Unidad orgánica de la municipalidad que recibe y atiende expedientes. */
public class Area {
    private final String nombre;
    private Funcionario responsable;

    public Area(String nombre) { this.nombre = nombre; }
    public String getNombre() { return nombre; }
    public Funcionario getResponsable() { return responsable; }
    public void setResponsable(Funcionario responsable) { this.responsable = responsable; }
    @Override public boolean equals(Object o) { return o instanceof Area a && a.nombre.equals(nombre); }
    @Override public int hashCode() { return Objects.hash(nombre); }
    @Override public String toString() { return nombre; }
}
