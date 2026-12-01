package pe.edu.unmsm.sgtd.servicio;

import pe.edu.unmsm.sgtd.dominio.Area;
import pe.edu.unmsm.sgtd.dominio.EventoDerivacion;
import pe.edu.unmsm.sgtd.dominio.Expediente;
import pe.edu.unmsm.sgtd.dominio.Funcionario;
import pe.edu.unmsm.sgtd.observador.ObservadorDerivacion;
import pe.edu.unmsm.sgtd.repositorio.IRepositorioExpedientes;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CU "Derivar expediente y notificar al destinatario". Sujeto del patrón Observer: avisa a sus observadores tras confirmar. */
public class ServicioDerivacion {
    private final IRepositorioExpedientes repo;
    private final Transaccion transaccion;
    private final Clock reloj;
    private final List<ObservadorDerivacion> observadores = new ArrayList<>();

    public ServicioDerivacion(IRepositorioExpedientes repo, Transaccion transaccion, Clock reloj) {
        this.repo = repo; this.transaccion = transaccion; this.reloj = reloj;
    }

    public void agregarObservador(ObservadorDerivacion o) { observadores.add(o); }

    public ResultadoDerivacion derivarExpediente(String numero, Funcionario usuario) {
        Expediente e = repo.buscarPorNumero(numero).orElseThrow(() ->
                new ErrorDerivacionException(CodigoError.EXPEDIENTE_NO_ENCONTRADO, "No existe el expediente " + numero));

        // Paso 4: validar el estado (State)
        if (!e.permiteDerivacion())
            throw new ErrorDerivacionException(CodigoError.ESTADO_NO_VALIDO,
                    "El expediente está en estado '" + e.getEstado().getNombre() + "' y no puede derivarse");

        // Paso 4 (cont.): solo deriva un funcionario del área donde está el expediente. Mesa de Partes deriva
        // los expedientes recién registrados y cada área re-deriva los suyos (FA01).
        if (usuario.getArea() == null || !usuario.getArea().equals(e.getAreaActual()))
            throw new ErrorDerivacionException(CodigoError.AREA_NO_AUTORIZADA,
                    "El expediente está en " + e.getAreaActual() + "; solo un funcionario de esa área puede derivarlo");

        // Paso 5: determinar el área de destino (Strategy)
        Optional<Area> destino = e.getTipoTramite().getEstrategia().determinarAreaDestino(e);
        if (destino.isEmpty())
            throw new ErrorDerivacionException(CodigoError.REGLA_NO_DISPONIBLE,
                    "No hay una regla de derivación vigente para el trámite '" + e.getTipoTramite().getNombre()
                            + "' desde el área '" + e.getAreaActual() + "'");

        // Pasos 6 a 8: derivación atómica (RNF05); el expediente registra su propio movimiento (Creador)
        Area origen = e.getAreaActual();
        String anterior = e.getEstado().getNombre();
        EventoDerivacion evento;
        transaccion.iniciar();
        try {
            LocalDateTime ahora = LocalDateTime.now(reloj);
            e.derivar(destino.get(), usuario.getNombres(), ahora);
            evento = new EventoDerivacion(e, origen, destino.get(), anterior, e.getEstado().getNombre(), usuario, ahora);
            repo.guardar(e);
            transaccion.confirmar();
        } catch (RuntimeException ex) {
            transaccion.revertir();                                  // FE03: no queda derivación incompleta
            throw new ErrorDerivacionException(CodigoError.ERROR_DERIVACION,
                    "No se pudo completar la derivación: " + ex.getMessage(), ex);
        }

        // Paso 9: fuera de la transacción; un fallo del canal no revierte la derivación (RNF10)
        try { notificarObservadores(evento); }
        catch (RuntimeException ex) { evento.marcarNotificacionPendiente(); }

        return new ResultadoDerivacion(e.getNumero(), destino.get(), e.getEstado().getNombre(), evento.isNotificacionPendiente());
    }

    private void notificarObservadores(EventoDerivacion evento) {
        for (ObservadorDerivacion o : observadores) o.alDerivar(evento);
    }
}
