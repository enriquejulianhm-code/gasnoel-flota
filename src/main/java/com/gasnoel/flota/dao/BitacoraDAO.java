package com.gasnoel.flota.dao;

import com.gasnoel.flota.model.Bitacora;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la bitacora de viajes (BIT-01). */
public class BitacoraDAO {

    private Bitacora map(ResultSet rs) throws SQLException {
        Bitacora b = new Bitacora();
        b.setId(rs.getLong("id"));
        b.setSolicitudId(rs.getLong("solicitud_id"));
        b.setVehiculoId(rs.getLong("vehiculo_id"));
        b.setConductorId(rs.getLong("conductor_id"));
        b.setProposito(rs.getString("proposito"));
        b.setDestino(rs.getString("destino"));
        b.setFechaSalida(rs.getTimestamp("fecha_salida").toLocalDateTime());
        b.setFechaRegreso(rs.getTimestamp("fecha_regreso").toLocalDateTime());
        int oi = rs.getInt("odometro_inicial"); b.setOdometroInicial(rs.wasNull() ? null : oi);
        int of = rs.getInt("odometro_final");   b.setOdometroFinal(rs.wasNull() ? null : of);
        int km = rs.getInt("km_recorridos");    b.setKmRecorridos(rs.wasNull() ? null : km);
        b.setNotas(rs.getString("notas"));
        Timestamp ce = rs.getTimestamp("creado_en");
        b.setCreadoEn(ce == null ? null : ce.toLocalDateTime());
        try { b.setVehiculoEconomico(rs.getString("numero_economico")); } catch (SQLException ignore) { }
        try { b.setConductorNombre(rs.getString("conductor_nombre")); } catch (SQLException ignore) { }
        return b;
    }

    private static final String SELECT_JOIN =
            "SELECT b.*, v.numero_economico, u.nombre AS conductor_nombre " +
            "FROM bitacora b " +
            "JOIN vehiculo v ON v.id = b.vehiculo_id " +
            "JOIN usuario u  ON u.id = b.conductor_id ";

    public long insert(Bitacora b) {
        String sql = "INSERT INTO bitacora (solicitud_id, vehiculo_id, conductor_id, proposito, destino, " +
                "fecha_salida, fecha_regreso, odometro_inicial, odometro_final, km_recorridos, notas) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, b.getSolicitudId());
            ps.setLong(2, b.getVehiculoId());
            ps.setLong(3, b.getConductorId());
            ps.setString(4, b.getProposito());
            ps.setString(5, b.getDestino());
            ps.setTimestamp(6, Timestamp.valueOf(b.getFechaSalida()));
            ps.setTimestamp(7, Timestamp.valueOf(b.getFechaRegreso()));
            if (b.getOdometroInicial() == null) ps.setNull(8, Types.INTEGER); else ps.setInt(8, b.getOdometroInicial());
            if (b.getOdometroFinal() == null) ps.setNull(9, Types.INTEGER); else ps.setInt(9, b.getOdometroFinal());
            if (b.getKmRecorridos() == null) ps.setNull(10, Types.INTEGER); else ps.setInt(10, b.getKmRecorridos());
            ps.setString(11, b.getNotas());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando bitacora", e);
        }
    }

    public List<Bitacora> findAll() {
        List<Bitacora> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_JOIN + "ORDER BY b.fecha_salida DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error listando bitacora", e);
        }
        return lista;
    }
}
