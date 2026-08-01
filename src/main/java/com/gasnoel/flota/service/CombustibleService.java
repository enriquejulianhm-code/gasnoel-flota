package com.gasnoel.flota.service;

import com.gasnoel.flota.dao.CombustibleDAO;
import com.gasnoel.flota.dao.SolicitudDAO;
import com.gasnoel.flota.dao.VehiculoDAO;
import com.gasnoel.flota.model.Combustible;
import com.gasnoel.flota.model.Solicitud;
import com.gasnoel.flota.model.Vehiculo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Control de combustible (COMB-01) y metricas de rendimiento (COMB-02). */
public class CombustibleService {

    private final CombustibleDAO dao = new CombustibleDAO();
    private final SolicitudDAO solicitudDAO = new SolicitudDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    /**
     * Registra una carga. Si el vehiculo tiene un viaje activo, la vincula
     * automaticamente (COMB-02) y actualiza el odometro del vehiculo.
     */
    public Combustible registrar(Combustible c, long conductorId) {
        Vehiculo v = vehiculoDAO.findById(c.getVehiculoId())
                .orElseThrow(() -> new NegocioException("Vehiculo no encontrado"));
        if (c.getLitros() == null || c.getLitros().signum() <= 0)
            throw new NegocioException("Los litros deben ser mayores a cero");
        if (c.getCosto() == null || c.getCosto().signum() < 0)
            throw new NegocioException("El costo no puede ser negativo");
        if (c.getFecha() == null) c.setFecha(LocalDateTime.now());
        c.setConductorId(conductorId);

        Optional<Solicitud> activa = solicitudDAO.findActivaPorVehiculo(c.getVehiculoId());
        activa.ifPresent(s -> c.setSolicitudId(s.getId()));

        long id = dao.insert(c);
        c.setId(id);

        if (c.getOdometro() > v.getOdometro()) {
            vehiculoDAO.updateOdometro(v.getId(), c.getOdometro());
        }
        return c;
    }

    public List<Combustible> listar() {
        return dao.findAll();
    }

    /** COMB-02: rendimiento del vehiculo (km/l y costo por km) a partir del historial. */
    public RendimientoView rendimientoPorVehiculo(long vehiculoId) {
        List<Combustible> cargas = dao.findByVehiculo(vehiculoId);
        RendimientoView r = new RendimientoView();
        r.setCargas(cargas);

        BigDecimal litros = BigDecimal.ZERO;
        BigDecimal gasto = BigDecimal.ZERO;
        int odoMin = Integer.MAX_VALUE, odoMax = Integer.MIN_VALUE;
        for (Combustible c : cargas) {
            litros = litros.add(c.getLitros());
            gasto = gasto.add(c.getCosto());
            odoMin = Math.min(odoMin, c.getOdometro());
            odoMax = Math.max(odoMax, c.getOdometro());
        }
        r.setLitrosTotales(litros);
        r.setGastoTotal(gasto);

        if (cargas.size() >= 2 && odoMax > odoMin) {
            int km = odoMax - odoMin;
            r.setKmRecorridos(km);
            // El rendimiento excluye la primera carga (no se sabe cuanto rindio antes).
            BigDecimal litrosConsumidos = litros;
            if (!cargas.isEmpty()) {
                // resta la ultima carga cronologica (la mas reciente aun no se ha consumido)
                litrosConsumidos = litros.subtract(mayorPorFecha(cargas).getLitros());
            }
            if (litrosConsumidos.signum() > 0) {
                r.setKmPorLitro(BigDecimal.valueOf(km)
                        .divide(litrosConsumidos, 2, RoundingMode.HALF_UP).doubleValue());
            }
            if (km > 0) {
                r.setCostoPorKm(gasto.divide(BigDecimal.valueOf(km), 2, RoundingMode.HALF_UP));
            }
        }
        return r;
    }

    private Combustible mayorPorFecha(List<Combustible> cargas) {
        Combustible max = cargas.get(0);
        for (Combustible c : cargas) {
            if (c.getFecha().isAfter(max.getFecha())) max = c;
        }
        return max;
    }
}
