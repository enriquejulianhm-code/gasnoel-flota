package com.gasnoel.flota.service;

import com.gasnoel.flota.dao.MantenimientoDAO;
import com.gasnoel.flota.dao.VehiculoDAO;
import com.gasnoel.flota.model.Mantenimiento;
import com.gasnoel.flota.model.Vehiculo;

import java.util.List;

/** Registro de mantenimiento preventivo/correctivo (MANT-01). */
public class MantenimientoService {

    private final MantenimientoDAO dao = new MantenimientoDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    public List<Mantenimiento> listarPorVehiculo(long vehiculoId) {
        return dao.findByVehiculo(vehiculoId);
    }

    /**
     * Registra un servicio y actualiza el punto de referencia del vehiculo
     * (odometro y fecha del ultimo servicio), reiniciando el conteo del intervalo.
     */
    public Mantenimiento registrar(Mantenimiento m) {
        Vehiculo v = vehiculoDAO.findById(m.getVehiculoId())
                .orElseThrow(() -> new NegocioException("Vehiculo no encontrado"));
        if (m.getFechaServicio() == null) {
            throw new NegocioException("La fecha de servicio es obligatoria");
        }
        long id = dao.insert(m);
        m.setId(id);

        if (m.getOdometro() != null) {
            v.setOdometroUltServicio(m.getOdometro());
            if (m.getOdometro() > v.getOdometro()) v.setOdometro(m.getOdometro());
        }
        v.setFechaUltServicio(m.getFechaServicio());
        vehiculoDAO.update(v);
        return m;
    }
}
