package com.gasnoel.flota.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/** SEG-02: registro de auditoria de acciones sensibles. */
public class AuditLogDAO {

    public void registrar(Long usuarioId, String correo, String accion, String detalle, String ip) {
        String sql = "INSERT INTO audit_log (usuario_id, correo, accion, detalle, ip) VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (usuarioId == null) ps.setNull(1, Types.BIGINT); else ps.setLong(1, usuarioId);
            ps.setString(2, correo);
            ps.setString(3, accion);
            ps.setString(4, detalle);
            ps.setString(5, ip);
            ps.executeUpdate();
        } catch (SQLException e) {
            // La auditoria no debe interrumpir la operacion del negocio: solo se registra el fallo.
            System.err.println("No se pudo escribir audit_log: " + e.getMessage());
        }
    }
}
