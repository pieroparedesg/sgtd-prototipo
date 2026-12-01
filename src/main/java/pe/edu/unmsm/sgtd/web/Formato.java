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
}
