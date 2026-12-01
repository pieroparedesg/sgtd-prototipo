package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.web.TareasProgramadas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.config.ScheduledTaskHolder;
import org.springframework.test.context.ActiveProfiles;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** PN4 y RNF10: con la programación activa, el control de plazos y los reintentos quedan agendados sin intervención de un usuario. */
@SpringBootTest(properties = "sgtd.programacion.activa=true")
@ActiveProfiles("test")
class TareasProgramadasTest {
    @Autowired List<ScheduledTaskHolder> agendas;
    @Autowired TareasProgramadas tareas;

    @Test @DisplayName("TP01 El control de plazos (cron) y la revisión de la cola (cada minuto) están agendados")
    void tareasAgendadas() {
        List<String> agendadas = agendas.stream().flatMap(h -> h.getScheduledTasks().stream())
                .map(t -> t.getTask().toString()).toList();
        assertTrue(agendadas.stream().anyMatch(t -> t.contains("TareasProgramadas.revisarPlazos")), agendadas.toString());
        assertTrue(agendadas.stream().anyMatch(t -> t.contains("TareasProgramadas.reintentarPendientes")), agendadas.toString());
        tareas.revisarPlazos();             // se ejecutan sin error sobre los datos iniciales
        tareas.reintentarPendientes();
    }
}
