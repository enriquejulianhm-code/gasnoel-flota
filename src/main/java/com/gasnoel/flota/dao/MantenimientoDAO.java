package com.gasnoel.flota.dao;

import com.gasnoel.flota.model.Mantenimiento;
import com.gasnoel.flota.model.TipoMantenimiento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de mantenimiento (MANT-01). */
public class MantenimientoDAO {

    private Mantenimiento map(ResultSet rs) throws SQLException {
        Mantenimiento m = new Mantenimiento();
        m.setId(rs.getLong("id"));
        m.setVehiculoId(rs.getLong("vehiculo_id"));
        m.setTipo(TipoMantenimiento.valueOf(rs.getString("tipo")));
        m.setDescripcion(rs.getString("descripcion"));
        m.setCosto(rs.getBigDecimal("costo"));
        m.setTaller(rs.getString("taller"));
        m.setTecnico(rs.getString("tecnico"));
        int od = rs.getInt("odometro"); m.setOdometro(rs.wasNull() ? null : od);
        Date fs = rs.getDate("fecha_servicio");
        m.setFechaServicio(fs == null ? null : fs.toLocalDate());
        Timestamp ce = rs.getTimestamp("creado_en");
        m.setCreadoEn(ce == null ? null : ce.toLocalDateTime());
        return m;
    }

    public long insert(Mantenimiento m) {
        String sql = "INSERT INTO mantenimiento (vehiculo_id, tipo, descripcion, costo, taller, tecnico, " +
                "odometro, fecha_servicio) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, m.getVehiculoId());
            ps.setString(2, m.getTipo().name());
            ps.setString(3, m.getDescripcion());
            ps.setBigDecimal(4, m.getCosto());
            ps.setString(5, m.getTaller());
            ps.setString(6, m.getTecnico());
            if (m.getOdometro() == null) ps.setNull(7, Types.INTEGER); else ps.setInt(7, m.getOdometro());
            ps.setDate(8, m.getFechaServicio() == null ? null : Date.valueOf(m.getFechaServicio()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando mantenimiento", e);
        }
    }

    public List<Mantenimiento> findByVehiculo(long vehiculoId) {
        List<Mantenimiento> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM mantenimiento WHERE vehiculo_id=? ORDER BY fecha_servicio DESC")) {
            ps.setLong(1, vehiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando mantenimientos", e);
        }
        return lista;
    }
}
