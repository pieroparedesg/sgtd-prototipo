package pe.edu.unmsm.sgtd.persistencia;

import pe.edu.unmsm.sgtd.dominio.*;
import pe.edu.unmsm.sgtd.estrategia.DerivacionAccesoInformacion;
import pe.edu.unmsm.sgtd.estrategia.DerivacionLicencia;
import pe.edu.unmsm.sgtd.estrategia.DerivacionReclamo;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Carga datos ficticios de la Municipalidad Distrital de Los Olivos la primera vez que se ejecuta. */
@Component
public class DatosIniciales implements CommandLineRunner {
    private final AreaJpa areas; private final FuncionarioJpa funcionarios; private final TipoTramiteJpa tipoJpa;
    private final ReglaDerivacionJpa reglaJpa; private final RepositorioExpedientesJpa repo;
    private final Catalogo catalogo; private final Tipos tipos; private final Clock reloj;

    public DatosIniciales(AreaJpa areas, FuncionarioJpa funcionarios, TipoTramiteJpa tipoJpa, ReglaDerivacionJpa reglaJpa,
                          RepositorioExpedientesJpa repo, Catalogo catalogo, Tipos tipos, Clock reloj) {
        this.areas = areas; this.funcionarios = funcionarios; this.tipoJpa = tipoJpa; this.reglaJpa = reglaJpa;
        this.repo = repo; this.catalogo = catalogo; this.tipos = tipos; this.reloj = reloj;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (areas.count() > 0) return;

        AreaEntity mp = areas.save(new AreaEntity("Mesa de Partes"));
        AreaEntity lf = areas.save(new AreaEntity("Licencias y Fiscalización"));
        AreaEntity al = areas.save(new AreaEntity("Asesoría Legal"));
        AreaEntity sp = areas.save(new AreaEntity("Servicios Públicos"));
        AreaEntity sg = areas.save(new AreaEntity("Secretaría General"));

        funcionarios.save(new FuncionarioEntity("Rosa Quispe Huamán", "rosa@muni-losolivos.example", "Funcionario de Mesa de Partes", mp, true));
        funcionarios.save(new FuncionarioEntity("Carlos Mendoza Rojas", "carlos@muni-losolivos.example", "Funcionario de Área", lf, true));
        funcionarios.save(new FuncionarioEntity("Lucía Paredes Vega", "lucia@muni-losolivos.example", "Funcionario de Área", al, true));
        funcionarios.save(new FuncionarioEntity("Jorge Salazar Díaz", "jorge@muni-losolivos.example", "Funcionario de Área", sp, true));
        funcionarios.save(new FuncionarioEntity("Marta Contreras Ríos", "marta@muni-losolivos.example", "Funcionario de Área", sg, true));

        tipoJpa.save(new TipoTramiteEntity(DerivacionLicencia.TIPO, 15));
        tipoJpa.save(new TipoTramiteEntity(DerivacionReclamo.TIPO, 15));
        tipoJpa.save(new TipoTramiteEntity(DerivacionAccesoInformacion.TIPO, 10));

        reglaJpa.save(new ReglaDerivacionEntity(DerivacionLicencia.TIPO, mp, lf, 1, true));
        reglaJpa.save(new ReglaDerivacionEntity(DerivacionLicencia.TIPO, lf, al, 2, true));
        reglaJpa.save(new ReglaDerivacionEntity(DerivacionReclamo.TIPO, mp, sp, 1, true));
        reglaJpa.save(new ReglaDerivacionEntity(DerivacionReclamo.TIPO, sp, sg, 2, true));
        reglaJpa.save(new ReglaDerivacionEntity(DerivacionAccesoInformacion.TIPO, mp, sg, 1, true));

        // Expedientes de ejemplo
        repo.guardar(nuevo("EXP-2026-0001", "Reclamo por falta de alumbrado en la Av. Universitaria", DerivacionReclamo.TIPO, false, 1));
        repo.guardar(nuevo("EXP-2026-0002", "Licencia de funcionamiento de bodega", DerivacionLicencia.TIPO, true, 2));
        repo.guardar(nuevo("EXP-2026-0003", "Solicitud de copia del padrón de comerciantes", DerivacionAccesoInformacion.TIPO, false, 3));

        Expediente e4 = nuevo("EXP-2026-0004", "Reclamo por recojo de residuos", DerivacionReclamo.TIPO, false, 13); // vence en 2 días
        derivarSeed(e4, "Servicios Públicos"); repo.guardar(e4);

        Expediente e5 = nuevo("EXP-2026-0005", "Reclamo por cobro de arbitrios", DerivacionReclamo.TIPO, false, 5);
        derivarSeed(e5, "Servicios Públicos"); e5.observar("Falta copia del recibo"); repo.guardar(e5);

        Expediente e6 = nuevo("EXP-2026-0006", "Reclamo por poda de árboles", DerivacionReclamo.TIPO, false, 9);
        derivarSeed(e6, "Servicios Públicos"); e6.resolver(); repo.guardar(e6);

        Expediente e7 = nuevo("EXP-2026-0007", "Solicitud de información de obras públicas", DerivacionAccesoInformacion.TIPO, false, 4);
        derivarSeed(e7, "Secretaría General"); repo.guardar(e7);   // fin de ruta: sin regla siguiente (FE02)

        Expediente e8 = nuevo("EXP-2026-0008", "Licencia de funcionamiento de librería", DerivacionLicencia.TIPO, false, 6);
        derivarSeed(e8, "Licencias y Fiscalización"); repo.guardar(e8); // sin opinión legal: no pasa a Asesoría Legal (FE02)
    }

    private Expediente nuevo(String numero, String asunto, String tipo, boolean opinionLegal, int diasAtras) {
        TipoTramite t = tipos.tipo(tipoJpa.findByNombre(tipo).orElseThrow());
        Area mp = catalogo.area(areas.findByNombre("Mesa de Partes").orElseThrow());
        return new Expediente(numero, asunto, "Ciudadano de ejemplo", LocalDate.now(reloj).minusDays(diasAtras), t, mp, opinionLegal);
    }

    private void derivarSeed(Expediente e, String areaDestino) {
        Area origen = e.getAreaActual();
        String anterior = e.getEstado().getNombre();
        Area destino = catalogo.area(areas.findByNombre(areaDestino).orElseThrow());
        e.derivar(destino);
        e.agregarMovimiento(new Movimiento(LocalDateTime.now(reloj).minusDays(1), "Derivación", anterior,
                e.getEstado().getNombre(), origen, destino, "Rosa Quispe Huamán"));
    }
}
