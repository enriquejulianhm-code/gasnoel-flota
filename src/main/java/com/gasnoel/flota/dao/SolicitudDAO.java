package com.gasnoel.flota.dao;

import com.gasnoel.flota.model.EstadoSolicitud;
import com.gasnoel.flota.model.Proposito;
import com.gasnoel.flota.model.Solicitud;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de solicitudes (ASIG-01 / ASIG-03). */
public class SolicitudDAO {

    private Solicitud map(ResultSet rs) throws SQLException {
        Solicitud s = new Solicitud();
        s.setId(rs.getLong("id"));
        s.setVehiculoId(rs.getLong("vehiculo_id"));
        s.setSolicitanteId(rs.getLong("solicitante_id"));
        s.setProposito(Proposito.valueOf(rs.getString("proposito")));
        s.setPropositoDetalle(rs.getString("proposito_detalle"));
        s.setDestino(rs.getString("destino"));
        s.setFechaSalida(rs.getTimestamp("fecha_salida").toLocalDateTime());
        s.setFechaRegreso(rs.getTimestamp("fecha_regreso").toLocalDateTime());
        s.setEstado(EstadoSolicitud.valueOf(rs.getString("estado")));
        long apr = rs.getLong("aprobada_por");
        s.setAprobadaPor(rs.wasNull() ? null : apr);
        int oi = rs.getInt("odometro_inicial"); s.setOdometroInicial(rs.wasNull() ? null : oi);
        int of = rs.getInt("odometro_final");   s.setOdometroFinal(rs.wasNull() ? null : of);
        int km = rs.getInt("km_recorridos");    s.setKmRecorridos(rs.wasNull() ? null : km);
        s.setObservaciones(rs.getString("observaciones"));
        Timestamp ce = rs.getTimestamp("creado_en");
        s.setCreadoEn(ce == null ? null : ce.toLocalDateTime());
        Timestamp cr = rs.getTimestamp("cerrada_en");
        s.setCerradaEn(cr == null ? null : cr.toLocalDateTime());
        // Derivados si vienen en el JOIN
        try { s.setVehiculoEconomico(rs.getString("numero_economico")); } catch (SQLException ignore) { }
        try { s.setSolicitanteNombre(rs.getString("solicitante_nombre")); } catch (SQLException ignore) { }
        return s;
    }

    private static final String SELECT_JOIN =
            "SELECT s.*, v.numero_economico, u.nombre AS solicitante_nombre " +
            "FROM solicitud s " +
            "JOIN vehiculo v ON v.id = s.vehiculo_id " +
            "JOIN usuario u  ON u.id = s.solicitante_id ";

    /**
     * ASIG-01: verdadero si el vehiculo ya tiene una solicitud vigente
     * (PENDIENTE, APROBADA o EN_USO) que se traslapa con el rango dado.
     */
    public boolean existeTraslape(long vehiculoId, LocalDateTime salida, LocalDateTime regreso, Long excluirId) {
        String sql = "SELECT COUNT(*) FROM solicitud WHERE vehiculo_id=? " +
                "AND estado IN ('PENDIENTE','APROBADA','EN_USO') " +
                "AND fecha_salida < ? AND fecha_regreso > ? " +
                (excluirId != null ? "AND id <> ? " : "");
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, vehiculoId);
            ps.setTimestamp(2, Timestamp.valueOf(regreso));
            ps.setTimestamp(3, Timestamp.valueOf(salida));
            if (excluirId != null) ps.setLong(4, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error validando traslape", e);
        }
    }

    public long insert(Solicitud s) {
        String sql = "INSERT INTO solicitud (vehiculo_id, solicitante_id, proposito, proposito_detalle, " +
                "destino, fecha_salida, fecha_regreso, estado) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getVehiculoId());
            ps.setLong(2, s.getSolicitanteId());
            ps.setString(3, s.getProposito().name());
            ps.setString(4, s.getPropositoDetalle());
            ps.setString(5, s.getDestino());
            ps.setTimestamp(6, Timestamp.valueOf(s.getFechaSalida()));
            ps.setTimestamp(7, Timestamp.valueOf(s.getFechaRegreso()));
            ps.setString(8, s.getEstado().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando solicitud", e);
        }
    }

    public Optional<Solicitud> findById(long id) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_JOIN + "WHERE s.id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando solicitud", e);
        }
    }

    public List<Solicitud> findAll() {
        return query(SELECT_JOIN + "ORDER BY s.fecha_salida DESC", null);
    }

    public List<Solicitud> findBySolicitante(long usuarioId) {
        return query(SELECT_JOIN + "WHERE s.solicitante_id=? ORDER BY s.fecha_salida DESC", usuarioId);
    }

    private List<Solicitud> query(String sql, Long param) {
        List<Solicitud> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setLong(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando solicitudes", e);
        }
        return lista;
    }

    /** COMB-02: solicitud actualmente en uso de un vehiculo (para vincular la carga). */
    public Optional<Solicitud> findActivaPorVehiculo(long vehiculoId) {
        String sql = SELECT_JOIN + "WHERE s.vehiculo_id=? AND s.estado IN ('EN_USO','APROBADA') " +
                "ORDER BY s.fecha_salida DESC LIMIT 1";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, vehiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando solicitud activa", e);
        }
    }

    public void updateEstado(long id, EstadoSolicitud estado, Long aprobadaPor) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE solicitud SET estado=?, aprobada_por=? WHERE id=?")) {
            ps.setString(1, estado.name());
            if (aprobadaPor == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, aprobadaPor);
            ps.setLong(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando estado de solicitud", e);
        }
    }

    /** Reasignar a otro vehiculo (Administrador). */
    public void updateVehiculo(long id, long vehiculoId) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE solicitud SET vehiculo_id=? WHERE id=?")) {
            ps.setLong(1, vehiculoId);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error reasignando vehiculo", e);
        }
    }

    /** Registra el odometro inicial al iniciar el viaje (estado EN_USO). */
    public void updateOdometroInicial(long id, int odometroInicial) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE solicitud SET odometro_inicial=? WHERE id=?")) {
            ps.setInt(1, odometroInicial);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error registrando odometro inicial", e);
        }
    }

    /** ASIG-03: cierre con odometro inicial/final y km recorridos. */
    public void cerrar(Solicitud s) {
        String sql = "UPDATE solicitud SET estado='CERRADA', odometro_inicial=?, odometro_final=?, " +
                "km_recorridos=?, observaciones=?, cerrada_en=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (s.getOdometroInicial() == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, s.getOdometroInicial());
            ps.setInt(2, s.getOdometroFinal());
            ps.setInt(3, s.getKmRecorridos());
            ps.setString(4, s.getObservaciones());
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            ps.setLong(6, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error cerrando solicitud", e);
        }
    }
}
