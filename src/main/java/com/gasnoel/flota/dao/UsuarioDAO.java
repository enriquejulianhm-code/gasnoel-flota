package com.gasnoel.flota.dao;

import com.gasnoel.flota.model.Rol;
import com.gasnoel.flota.model.Usuario;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de usuarios (AUTH-01 / AUTH-02 / SEG-03). */
public class UsuarioDAO {

    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNombre(rs.getString("nombre"));
        u.setCorreo(rs.getString("correo"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        u.setActivo(rs.getBoolean("activo"));
        u.setIntentosFallidos(rs.getInt("intentos_fallidos"));
        Timestamp bh = rs.getTimestamp("bloqueado_hasta");
        u.setBloqueadoHasta(bh == null ? null : bh.toLocalDateTime());
        Timestamp ce = rs.getTimestamp("creado_en");
        u.setCreadoEn(ce == null ? null : ce.toLocalDateTime());
        return u;
    }

    public Optional<Usuario> findByCorreo(String correo) {
        String sql = "SELECT * FROM usuario WHERE correo = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando usuario por correo", e);
        }
    }

    public Optional<Usuario> findById(long id) {
        String sql = "SELECT * FROM usuario WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando usuario por id", e);
        }
    }

    public List<Usuario> findAll() {
        String sql = "SELECT * FROM usuario ORDER BY nombre";
        List<Usuario> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error listando usuarios", e);
        }
        return lista;
    }

    public long insert(Usuario u) {
        String sql = "INSERT INTO usuario (nombre, correo, password_hash, rol, activo) VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRol().name());
            ps.setBoolean(5, u.isActivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando usuario", e);
        }
    }

    public void update(Usuario u) {
        String sql = "UPDATE usuario SET nombre=?, correo=?, rol=?, activo=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            ps.setString(3, u.getRol().name());
            ps.setBoolean(4, u.isActivo());
            ps.setLong(5, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando usuario", e);
        }
    }

    public void updatePassword(long id, String hash) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE usuario SET password_hash=? WHERE id=?")) {
            ps.setString(1, hash);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando password", e);
        }
    }

    /** SEG-03: registra intentos fallidos y, en su caso, la fecha de bloqueo. */
    public void updateIntentos(long id, int intentos, LocalDateTime bloqueadoHasta) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE usuario SET intentos_fallidos=?, bloqueado_hasta=? WHERE id=?")) {
            ps.setInt(1, intentos);
            if (bloqueadoHasta == null) ps.setNull(2, Types.TIMESTAMP);
            else ps.setTimestamp(2, Timestamp.valueOf(bloqueadoHasta));
            ps.setLong(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando intentos", e);
        }
    }
}
