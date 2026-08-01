package com.gasnoel.flota.service;

import com.gasnoel.flota.dao.*;
import com.gasnoel.flota.model.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Flujo de solicitud/asignacion/devolucion (ASIG-01 / ASIG-03) y generacion
 * automatica de la bitacora al cerrar (BIT-01).
 */
public class SolicitudService {

    private final SolicitudDAO solicitudDAO = new SolicitudDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();
    private final AuditLogDAO auditDAO = new AuditLogDAO();
    private final VehiculoService vehiculoService = new VehiculoService();
    private final NotificacionService notificacion = new NotificacionService();

    public List<Solicitud> listar() { return solicitudDAO.findAll(); }

    public List<Solicitud> listarDeUsuario(long usuarioId) {
        return solicitudDAO.findBySolicitante(usuarioId);
    }

    public Solicitud obtener(long id) {
        return solicitudDAO.findById(id).orElseThrow(() -> new NegocioException("Solicitud no encontrada"));
    }

    /** ASIG-01: crear solicitud validando existencia, estado del vehiculo y traslape de horario. */
    public Solicitud crear(Solicitud s) {
        if (s.getFechaSalida() == null || s.getFechaRegreso() == null
                || !s.getFechaRegreso().isAfter(s.getFechaSalida())) {
            throw new NegocioException("El regreso debe ser posterior a la salida");
        }
        Vehiculo v = vehiculoDAO.findById(s.getVehiculoId())
                .orElseThrow(() -> new NegocioException("Vehiculo no encontrado"));
        if (v.getEstado() == EstadoVehiculo.EN_TALLER || v.getEstado() == EstadoVehiculo.INACTIVO) {
            throw new NegocioException("El vehiculo no esta disponible (" + v.getEstado() + ")");
        }
        if (solicitudDAO.existeTraslape(s.getVehiculoId(), s.getFechaSalida(), s.getFechaRegreso(), null)) {
            throw new NegocioException("El vehiculo ya tiene una reserva que se traslapa con ese horario");
        }
        s.setEstado(EstadoSolicitud.PENDIENTE);
        long id = solicitudDAO.insert(s);
        s.setId(id);
        return s;
    }

    /** Administrador aprueba: revalida traslape y marca el vehiculo como RESERVADO. */
    public void aprobar(long solicitudId, long adminId) {
        Solicitud s = obtener(solicitudId);
        exigirPendiente(s);
        if (solicitudDAO.existeTraslape(s.getVehiculoId(), s.getFechaSalida(), s.getFechaRegreso(), s.getId())) {
            throw new NegocioException("Conflicto de horario detectado al aprobar");
        }
        // MANT-02: bloquea la aprobacion si el vehiculo supero su umbral de mantenimiento.
        Vehiculo veh = vehiculoDAO.findById(s.getVehiculoId()).orElseThrow();
        VehiculoView vista = vehiculoService.construirVista(veh);
        if (vista.isMantenimientoVencido()) {
            notificacion.alertaMantenimiento(veh.getNumeroEconomico(), "mantenimiento vencido; aprobacion bloqueada");
            throw new NegocioException("El vehiculo supero el umbral de mantenimiento; realice el servicio antes de aprobar");
        }
        solicitudDAO.updateEstado(s.getId(), EstadoSolicitud.APROBADA, adminId);
        vehiculoDAO.updateEstado(s.getVehiculoId(), EstadoVehiculo.RESERVADO);
        auditDAO.registrar(adminId, null, "SOLICITUD_APROBADA", "solicitud #" + s.getId(), null);
    }

    public void rechazar(long solicitudId, long adminId) {
        Solicitud s = obtener(solicitudId);
        exigirPendiente(s);
        solicitudDAO.updateEstado(s.getId(), EstadoSolicitud.RECHAZADA, adminId);
        auditDAO.registrar(adminId, null, "SOLICITUD_RECHAZADA", "solicitud #" + s.getId(), null);
    }

    /** Reasignar la solicitud a otra unidad disponible. */
    public void reasignar(long solicitudId, long nuevoVehiculoId, long adminId) {
        Solicitud s = obtener(solicitudId);
        vehiculoDAO.findById(nuevoVehiculoId)
                .orElseThrow(() -> new NegocioException("Vehiculo destino no encontrado"));
        if (solicitudDAO.existeTraslape(nuevoVehiculoId, s.getFechaSalida(), s.getFechaRegreso(), s.getId())) {
            throw new NegocioException("El vehiculo destino tiene un traslape de horario");
        }
        // libera el vehiculo anterior si estaba reservado por esta solicitud
        vehiculoDAO.updateEstado(s.getVehiculoId(), EstadoVehiculo.DISPONIBLE);
        solicitudDAO.updateVehiculo(s.getId(), nuevoVehiculoId);
        auditDAO.registrar(adminId, null, "SOLICITUD_REASIGNADA",
                "solicitud #" + s.getId() + " -> vehiculo " + nuevoVehiculoId, null);
    }

    /** Registra la salida real: el vehiculo pasa a EN_USO con odometro inicial. */
    public void iniciar(long solicitudId, int odometroInicial) {
        Solicitud s = obtener(solicitudId);
        if (s.getEstado() != EstadoSolicitud.APROBADA) {
            throw new NegocioException("Solo se puede iniciar una solicitud aprobada");
        }
        s.setOdometroInicial(odometroInicial);
        solicitudDAO.updateEstado(s.getId(), EstadoSolicitud.EN_USO, s.getAprobadaPor());
        vehiculoDAO.updateEstado(s.getVehiculoId(), EstadoVehiculo.EN_USO);
        vehiculoDAO.updateOdometro(s.getVehiculoId(), odometroInicial);
        solicitudDAO.updateOdometroInicial(s.getId(), odometroInicial);
    }

    /**
     * ASIG-03: cierre con odometro final. Calcula km recorridos, actualiza el
     * odometro del vehiculo, lo regresa a DISPONIBLE y genera la bitacora (BIT-01).
     */
    public Bitacora cerrar(long solicitudId, int odometroFinal, String observaciones) {
        Solicitud s = obtener(solicitudId);
        if (s.getEstado() != EstadoSolicitud.EN_USO && s.getEstado() != EstadoSolicitud.APROBADA) {
            throw new NegocioException("Solo se puede cerrar una solicitud en uso o aprobada");
        }
        Integer odoIni = s.getOdometroInicial();
        if (odoIni == null) {
            Vehiculo v = vehiculoDAO.findById(s.getVehiculoId()).orElseThrow();
            odoIni = v.getOdometro();
            s.setOdometroInicial(odoIni);
        }
        if (odometroFinal < odoIni) {
            throw new NegocioException("El odometro final no puede ser menor al inicial");
        }
        int km = odometroFinal - odoIni;
        s.setOdometroFinal(odometroFinal);
        s.setKmRecorridos(km);
        s.setObservaciones(observaciones);
        solicitudDAO.cerrar(s);

        vehiculoDAO.updateOdometro(s.getVehiculoId(), odometroFinal);
        vehiculoDAO.updateEstado(s.getVehiculoId(), EstadoVehiculo.DISPONIBLE);

        // MANT-02: al actualizar el odometro puede dispararse la alerta de mantenimiento.
        Vehiculo veh = vehiculoDAO.findById(s.getVehiculoId()).orElseThrow();
        VehiculoView vista = vehiculoService.construirVista(veh);
        if (vista.isMantenimientoVencido()) {
            notificacion.alertaMantenimiento(veh.getNumeroEconomico(), "mantenimiento vencido tras el ultimo viaje");
        } else if (vista.isMantenimientoProximo()) {
            notificacion.alertaMantenimiento(veh.getNumeroEconomico(), "mantenimiento proximo");
        }

        // BIT-01: bitacora automatica
        Bitacora b = new Bitacora();
        b.setSolicitudId(s.getId());
        b.setVehiculoId(s.getVehiculoId());
        b.setConductorId(s.getSolicitanteId());
        b.setProposito(s.getProposito().name());
        b.setDestino(s.getDestino());
        b.setFechaSalida(s.getFechaSalida());
        b.setFechaRegreso(LocalDateTime.now());
        b.setOdometroInicial(odoIni);
        b.setOdometroFinal(odometroFinal);
        b.setKmRecorridos(km);
        b.setNotas(observaciones);
        long bid = bitacoraDAO.insert(b);
        b.setId(bid);
        auditDAO.registrar(s.getSolicitanteId(), null, "SOLICITUD_CERRADA",
                "solicitud #" + s.getId() + ", " + km + " km", null);
        return b;
    }

    private void exigirPendiente(Solicitud s) {
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new NegocioException("La solicitud no esta pendiente (estado actual: " + s.getEstado() + ")");
        }
    }
}
