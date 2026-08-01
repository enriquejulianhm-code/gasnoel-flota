package com.gasnoel.flota.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Consultas agregadas para el modulo de reportes (DASH-01/02).
 * Devuelve filas genericas (columna -> valor) listas para serializar a JSON.
 */
public class ReporteDAO {

    private List<Map<String, Object>> ejecutar(String sql, Object... params) {
        List<Map<String, Object>> filas = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> fila = new LinkedHashMap<>();
                    for (int i = 1; i <= n; i++) {
                        Object val = rs.getObject(i);
                        // Normaliza tipos temporales de SQL a texto para una serializacion JSON limpia.
                        if (val instanceof java.sql.Date || val instanceof java.sql.Timestamp
                                || val instanceof java.sql.Time) {
                            val = val.toString();
                        }
                        fila.put(md.getColumnLabel(i), val);
                    }
                    filas.add(fila);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error ejecutando reporte", e);
        }
        return filas;
    }

    /** (a) Uso de flota por proposito en un rango de fechas. */
    public List<Map<String, Object>> usoPorProposito(String desde, String hasta) {
        return ejecutar(
            "SELECT proposito, COUNT(*) AS viajes, COALESCE(SUM(km_recorridos),0) AS km_totales " +
            "FROM solicitud WHERE estado='CERRADA' AND fecha_salida BETWEEN ? AND ? " +
            "GROUP BY proposito ORDER BY viajes DESC", desde, hasta);
    }

    /** (b) Costo de mantenimiento acumulado por unidad. */
    public List<Map<String, Object>> costoMantenimientoPorUnidad() {
        return ejecutar(
            "SELECT v.numero_economico, COUNT(m.id) AS servicios, COALESCE(SUM(m.costo),0) AS costo_total " +
            "FROM vehiculo v LEFT JOIN mantenimiento m ON m.vehiculo_id=v.id " +
            "GROUP BY v.id, v.numero_economico ORDER BY costo_total DESC");
    }

    /** (c) Consumo y gasto de combustible por vehiculo. */
    public List<Map<String, Object>> combustiblePorVehiculo() {
        return ejecutar(
            "SELECT v.numero_economico, COUNT(c.id) AS cargas, COALESCE(SUM(c.litros),0) AS litros, " +
            "COALESCE(SUM(c.costo),0) AS gasto " +
            "FROM vehiculo v LEFT JOIN combustible c ON c.vehiculo_id=v.id " +
            "GROUP BY v.id, v.numero_economico ORDER BY gasto DESC");
    }

    /** (e) Vehiculos con documentos por vencer en los proximos N dias. */
    public List<Map<String, Object>> documentosPorVencer(int dias) {
        return ejecutar(
            "SELECT numero_economico, vence_seguro, vence_tenencia, vence_verificacion " +
            "FROM vehiculo WHERE " +
            "(vence_seguro     IS NOT NULL AND vence_seguro     <= DATE_ADD(CURDATE(), INTERVAL ? DAY)) OR " +
            "(vence_tenencia   IS NOT NULL AND vence_tenencia   <= DATE_ADD(CURDATE(), INTERVAL ? DAY)) OR " +
            "(vence_verificacion IS NOT NULL AND vence_verificacion <= DATE_ADD(CURDATE(), INTERVAL ? DAY)) " +
            "ORDER BY numero_economico", dias, dias, dias);
    }
}
