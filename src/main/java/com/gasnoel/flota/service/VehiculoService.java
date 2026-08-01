package com.gasnoel.flota.service;

import com.gasnoel.flota.dao.VehiculoDAO;
import com.gasnoel.flota.model.Vehiculo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Registro de flota (FLOTA-01) e indicadores (FLOTA-02 semaforo, MANT proximidad). */
public class VehiculoService {

    private static final int DIAS_ALERTA = 30;

    private final VehiculoDAO dao = new VehiculoDAO();

    public List<Vehiculo> listar() {
        return dao.findAll();
    }

    public Vehiculo obtener(long id) {
        return dao.findById(id).orElseThrow(() -> new NegocioException("Vehiculo no encontrado"));
    }

    public Vehiculo crear(Vehiculo v) {
        validar(v);
        long id = dao.insert(v);
        v.setId(id);
        return v;
    }

    public void actualizar(Vehiculo v) {
        obtener(v.getId());
        validar(v);
        dao.update(v);
    }

    private void validar(Vehiculo v) {
        if (v.getNumeroEconomico() == null || v.getNumeroEconomico().isBlank())
            throw new NegocioException("El numero economico es obligatorio");
        if (v.getPlacas() == null || v.getPlacas().isBlank())
            throw new NegocioException("Las placas son obligatorias");
        if (v.getAnio() < 1980 || v.getAnio() > LocalDate.now().getYear() + 1)
            throw new NegocioException("Anio del vehiculo fuera de rango");
    }

    /** Lista de vehiculos con semaforo documental y estado de mantenimiento calculados. */
    public List<VehiculoView> listarConIndicadores() {
        List<VehiculoView> vistas = new ArrayList<>();
        for (Vehiculo v : dao.findAll()) {
            vistas.add(construirVista(v));
        }
        return vistas;
    }

    public VehiculoView construirVista(Vehiculo v) {
        VehiculoView vw = new VehiculoView();
        vw.setVehiculo(v);
        evaluarSemaforo(vw, v);
        evaluarMantenimiento(vw, v);
        return vw;
    }

    /** FLOTA-02: verde/amarillo/rojo segun la vigencia mas critica de los documentos. */
    private void evaluarSemaforo(VehiculoView vw, Vehiculo v) {
        LocalDate hoy = LocalDate.now();
        String color = "VERDE";
        StringBuilder detalle = new StringBuilder();

        LocalDate[] fechas = { v.getVenceSeguro(), v.getVenceTenencia(), v.getVenceVerificacion() };
        String[] etiquetas = { "Seguro", "Tenencia", "Verificacion" };

        for (int i = 0; i < fechas.length; i++) {
            LocalDate f = fechas[i];
            if (f == null) continue;
            long dias = ChronoUnit.DAYS.between(hoy, f);
            if (dias < 0) {
                color = "ROJO";
                detalle.append(etiquetas[i]).append(" vencida; ");
            } else if (dias <= DIAS_ALERTA) {
                if (!color.equals("ROJO")) color = "AMARILLO";
                detalle.append(etiquetas[i]).append(" vence en ").append(dias).append(" dias; ");
            }
        }
        vw.setSemaforoDocumental(color);
        vw.setDetalleDocumental(detalle.length() == 0 ? "Documentos vigentes" : detalle.toString().trim());
    }

    /** MANT: determina si el vehiculo esta proximo o vencido en su mantenimiento preventivo. */
    private void evaluarMantenimiento(VehiculoView vw, Vehiculo v) {
        int kmDesdeServicio = v.getOdometro() - v.getOdometroUltServicio();
        boolean vencidoKm = kmDesdeServicio >= v.getIntervaloKm();
        boolean proximoKm = kmDesdeServicio >= (int) (v.getIntervaloKm() * 0.9);

        boolean vencidoDias = false, proximoDias = false;
        if (v.getFechaUltServicio() != null) {
            long dias = ChronoUnit.DAYS.between(v.getFechaUltServicio(), LocalDate.now());
            vencidoDias = dias >= v.getIntervaloDias();
            proximoDias = dias >= (int) (v.getIntervaloDias() * 0.9);
        }
        vw.setMantenimientoVencido(vencidoKm || vencidoDias);
        vw.setMantenimientoProximo(proximoKm || proximoDias);
    }
}
