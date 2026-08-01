package com.gasnoel.flota.dao;

import com.gasnoel.flota.model.EstadoVehiculo;
import com.gasnoel.flota.model.Vehiculo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de la flota (FLOTA-01). */
public class VehiculoDAO {

    private LocalDate toLd(Date d) { return d == null ? null : d.toLocalDate(); }
    private Date toDate(LocalDate d) { return d == null ? null : Date.valueOf(d); }

    private Vehiculo map(ResultSet rs) throws SQLException {
        Vehiculo v = new Vehiculo();
        v.setId(rs.getLong("id"));
        v.setNumeroEconomico(rs.getString("numero_economico"));
        v.setPlacas(rs.getString("placas"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnio(rs.getInt("anio"));
        v.setColor(rs.getString("color"));
        v.setVin(rs.getString("vin"));
        v.setPlantaBase(rs.getString("planta_base"));
        v.setEstado(EstadoVehiculo.valueOf(rs.getString("estado")));
        v.setOdometro(rs.getInt("odometro"));
        v.setFechaVerificacion(toLd(rs.getDate("fecha_verificacion")));
        v.setVenceVerificacion(toLd(rs.getDate("vence_verificacion")));
        v.setVenceSeguro(toLd(rs.getDate("vence_seguro")));
        v.setVenceTenencia(toLd(rs.getDate("vence_tenencia")));
        v.setIntervaloKm(rs.getInt("intervalo_km"));
        v.setIntervaloDias(rs.getInt("intervalo_dias"));
        v.setOdometroUltServicio(rs.getInt("odometro_ult_servicio"));
        v.setFechaUltServicio(toLd(rs.getDate("fecha_ult_servicio")));
        Timestamp ce = rs.getTimestamp("creado_en");
        v.setCreadoEn(ce == null ? null : ce.toLocalDateTime());
        return v;
    }

    public List<Vehiculo> findAll() {
        String sql = "SELECT * FROM vehiculo ORDER BY numero_economico";
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error listando vehiculos", e);
        }
        return lista;
    }

    public Optional<Vehiculo> findById(long id) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM vehiculo WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando vehiculo", e);
        }
    }

    public long insert(Vehiculo v) {
        String sql = "INSERT INTO vehiculo (numero_economico, placas, marca, modelo, anio, color, vin, " +
                "planta_base, estado, odometro, fecha_verificacion, vence_verificacion, vence_seguro, " +
                "vence_tenencia, intervalo_km, intervalo_dias, odometro_ult_servicio, fecha_ult_servicio) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, v);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando vehiculo", e);
        }
    }

    public void update(Vehiculo v) {
        String sql = "UPDATE vehiculo SET numero_economico=?, placas=?, marca=?, modelo=?, anio=?, color=?, " +
                "vin=?, planta_base=?, estado=?, odometro=?, fecha_verificacion=?, vence_verificacion=?, " +
                "vence_seguro=?, vence_tenencia=?, intervalo_km=?, intervalo_dias=?, odometro_ult_servicio=?, " +
                "fecha_ult_servicio=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, v);
            ps.setLong(19, v.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando vehiculo", e);
        }
    }

    private void bind(PreparedStatement ps, Vehiculo v) throws SQLException {
        ps.setString(1, v.getNumeroEconomico());
        ps.setString(2, v.getPlacas());
        ps.setString(3, v.getMarca());
        ps.setString(4, v.getModelo());
        ps.setInt(5, v.getAnio());
        ps.setString(6, v.getColor());
        ps.setString(7, v.getVin());
        ps.setString(8, v.getPlantaBase());
        ps.setString(9, v.getEstado().name());
        ps.setInt(10, v.getOdometro());
        ps.setDate(11, toDate(v.getFechaVerificacion()));
        ps.setDate(12, toDate(v.getVenceVerificacion()));
        ps.setDate(13, toDate(v.getVenceSeguro()));
        ps.setDate(14, toDate(v.getVenceTenencia()));
        ps.setInt(15, v.getIntervaloKm());
        ps.setInt(16, v.getIntervaloDias());
        ps.setInt(17, v.getOdometroUltServicio());
        ps.setDate(18, toDate(v.getFechaUltServicio()));
    }

    public void updateEstado(long id, EstadoVehiculo estado) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE vehiculo SET estado=? WHERE id=?")) {
            ps.setString(1, estado.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando estado de vehiculo", e);
        }
    }

    public void updateOdometro(long id, int odometro) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE vehiculo SET odometro=? WHERE id=?")) {
            ps.setInt(1, odometro);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando odometro", e);
        }
    }
}
