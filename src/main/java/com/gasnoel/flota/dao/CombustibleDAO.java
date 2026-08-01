package com.gasnoel.flota.dao;

import com.gasnoel.flota.model.Combustible;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos del control de combustible (COMB-01/02). */
public class CombustibleDAO {

    private Combustible map(ResultSet rs) throws SQLException {
        Combustible c = new Combustible();
        c.setId(rs.getLong("id"));
        c.setVehiculoId(rs.getLong("vehiculo_id"));
        long sol = rs.getLong("solicitud_id"); c.setSolicitudId(rs.wasNull() ? null : sol);
        long con = rs.getLong("conductor_id"); c.setConductorId(rs.wasNull() ? null : con);
        c.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        c.setLitros(rs.getBigDecimal("litros"));
        c.setCosto(rs.getBigDecimal("costo"));
        c.setEstacion(rs.getString("estacion"));
        c.setOdometro(rs.getInt("odometro"));
        c.setTicketUrl(rs.getString("ticket_url"));
        Timestamp ce = rs.getTimestamp("creado_en");
        c.setCreadoEn(ce == null ? null : ce.toLocalDateTime());
        try { c.setVehiculoEconomico(rs.getString("numero_economico")); } catch (SQLException ignore) { }
        try { c.setConductorNombre(rs.getString("conductor_nombre")); } catch (SQLException ignore) { }
        return c;
    }

    private static final String SELECT_JOIN =
            "SELECT c.*, v.numero_economico, u.nombre AS conductor_nombre " +
            "FROM combustible c " +
            "JOIN vehiculo v ON v.id = c.vehiculo_id " +
            "LEFT JOIN usuario u ON u.id = c.conductor_id ";

    public long insert(Combustible c) {
        String sql = "INSERT INTO combustible (vehiculo_id, solicitud_id, conductor_id, fecha, litros, " +
                "costo, estacion, odometro, ticket_url) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.getVehiculoId());
            if (c.getSolicitudId() == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, c.getSolicitudId());
            if (c.getConductorId() == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, c.getConductorId());
            ps.setTimestamp(4, Timestamp.valueOf(c.getFecha()));
            ps.setBigDecimal(5, c.getLitros());
            ps.setBigDecimal(6, c.getCosto());
            ps.setString(7, c.getEstacion());
            ps.setInt(8, c.getOdometro());
            ps.setString(9, c.getTicketUrl());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando carga de combustible", e);
        }
    }

    public List<Combustible> findByVehiculo(long vehiculoId) {
        return query(SELECT_JOIN + "WHERE c.vehiculo_id=? ORDER BY c.fecha DESC, c.odometro DESC", vehiculoId);
    }

    public List<Combustible> findAll() {
        return query(SELECT_JOIN + "ORDER BY c.fecha DESC", null);
    }

    private List<Combustible> query(String sql, Long param) {
        List<Combustible> lista = new ArrayList<>();
        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (param != null) ps.setLong(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando combustible", e);
        }
        return lista;
    }
}
