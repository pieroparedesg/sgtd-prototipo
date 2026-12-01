package pe.edu.unmsm.sgtd;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.infraestructura.EscenarioDemo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Caja blanca del patrón Strategy: cada estrategia se prueba aislada, sin el servicio. */
class EstrategiasTest {
    EscenarioDemo s;
    @BeforeEach void preparar() { s = new EscenarioDemo(); }

    @Test @DisplayName("CB10 DerivacionReclamo: Mesa de Partes → Servicios Públicos → Secretaría General → sin paso siguiente")
    void reclamo() {
        Expediente e = s.nuevoExpediente("EXP-200", s.reclamo, false);
        assertEquals(s.serviciosPublicos, s.reclamo.getEstrategia().determinarAreaDestino(e).orElseThrow());
        e.asignarArea(s.serviciosPublicos);
        assertEquals(s.secretaria, s.reclamo.getEstrategia().determinarAreaDestino(e).orElseThrow());
        e.asignarArea(s.secretaria);
        assertTrue(s.reclamo.getEstrategia().determinarAreaDestino(e).isEmpty());
    }

    @Test @DisplayName("CB11 DerivacionLicencia: Asesoría Legal solo si requiere opinión legal")
    void licencia() {
        Expediente con = s.nuevoExpediente("EXP-201", s.licencia, true);
        Expediente sin = s.nuevoExpediente("EXP-202", s.licencia, false);
        con.asignarArea(s.licencias); sin.asignarArea(s.licencias);
        assertEquals(s.legal, s.licencia.getEstrategia().determinarAreaDestino(con).orElseThrow());
        assertTrue(s.licencia.getEstrategia().determinarAreaDestino(sin).isEmpty());
    }

    @Test @DisplayName("CB12 DerivacionAccesoInformacion: directo a Secretaría General")
    void acceso() {
        Expediente e = s.nuevoExpediente("EXP-203", s.acceso, false);
        assertEquals(s.secretaria, s.acceso.getEstrategia().determinarAreaDestino(e).orElseThrow());
    }

    @Test @DisplayName("CB13 Sin regla vigente para el tipo de trámite, la estrategia no devuelve área")
    void sinReglasVigentes() {
        var vacio = new pe.edu.unmsm.sgtd.infraestructura.RepositoriosMemoriaVarios.Reglas();
        vacio.agregar(new ReglaDerivacion(s.reclamo.getNombre(), s.mesaPartes, s.serviciosPublicos, 1, false)); // no vigente
        var estrategia = new pe.edu.unmsm.sgtd.estrategia.DerivacionPorRuta(TipoTramite.RECLAMO, vacio);
        Expediente e = s.nuevoExpediente("EXP-204", s.reclamo, false);
        assertTrue(estrategia.determinarAreaDestino(e).isEmpty());
    }

    @Test @DisplayName("CB19 DerivacionPorRuta (ruta simple) no aplica pasos condicionados; DerivacionLicencia sí, con opinión legal")
    void pasoCondicionado() {
        var reglas = new pe.edu.unmsm.sgtd.infraestructura.RepositoriosMemoriaVarios.Reglas();
        reglas.agregar(new ReglaDerivacion(TipoTramite.LICENCIA, s.licencias, s.legal, 1, true, true));
        Expediente e = s.nuevoExpediente("EXP-205", s.licencia, true);
        e.asignarArea(s.licencias);
        assertTrue(new pe.edu.unmsm.sgtd.estrategia.DerivacionPorRuta(TipoTramite.LICENCIA, reglas).determinarAreaDestino(e).isEmpty());
        assertEquals(s.legal, new pe.edu.unmsm.sgtd.estrategia.DerivacionLicencia(reglas).determinarAreaDestino(e).orElseThrow());
    }
}
