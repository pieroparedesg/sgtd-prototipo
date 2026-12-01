package pe.edu.unmsm.sgtd.web;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

/** Ayudante de formato para las plantillas: ${@formato.fechaHora(x)}. */
@Component("formato")
public class Formato {
    private static final DateTimeFormatter FH = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public String fechaHora(LocalDateTime t) { return t == null ? "—" : t.format(FH); }
    public String fecha(LocalDate d) { return d == null ? "—" : d.format(F); }

    /**
     * Avatar de persona (ilustración plana) para la cabecera y la tabla de Usuarios. Única regla del avatar:
     * el administrador tiene el suyo; para las demás cuentas, si el primer nombre termina en "a" → funcionaria,
     * si no → funcionario (misma regla que antes, solo para elegir el dibujo).
     */
    public String avatar(pe.edu.unmsm.sgtd.dominio.Usuario u) {
        if (u == null) return "/img/avatar-hombre.svg";
        if (u.rol() == pe.edu.unmsm.sgtd.dominio.RolUsuario.ADMIN) return "/img/avatar-admin.svg";
        String nombre = u.nombreCompleto() == null ? "" : u.nombreCompleto().trim();
        String primero = nombre.isEmpty() ? "" : nombre.split("\\s+")[0].toLowerCase(java.util.Locale.ROOT);
        return primero.endsWith("a") ? "/img/avatar-mujer.svg" : "/img/avatar-hombre.svg";
    }

    /** Palabras que no dan inicial ("Administrador del Sistema" → "AS"). */
    private static final java.util.Set<String> UNIONES = java.util.Set.of("de", "del", "la", "las", "los", "y", "e");

    /**
     * Iniciales para el monograma de la cabecera: primera letra del primer nombre y de la siguiente palabra con
     * contenido ("Rosa Quispe Huamán" → "RQ"). Una sola palabra da una letra; vacío o null da "?".
     */
    public String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) return "?";
        java.util.List<String> partes = java.util.Arrays.stream(nombre.trim().split("\\s+"))
                .filter(p -> !UNIONES.contains(p.toLowerCase(java.util.Locale.ROOT))).toList();
        if (partes.isEmpty()) partes = java.util.List.of(nombre.trim());
        StringBuilder sb = new StringBuilder().appendCodePoint(partes.get(0).codePointAt(0));
        if (partes.size() > 1) sb.appendCodePoint(partes.get(1).codePointAt(0));
        return sb.toString().toUpperCase(java.util.Locale.ROOT);
    }
}
