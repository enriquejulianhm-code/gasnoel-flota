package com.gasnoel.flota.service;

import com.gasnoel.flota.model.Vehiculo;

/**
 * Vista de un vehiculo con los indicadores calculados:
 * FLOTA-02 (semaforo documental) y MANT (mantenimiento proximo).
 * Semaforo: VERDE (todo vigente), AMARILLO (vence <= 30 dias),
 *           ROJO (vencido o mantenimiento superado).
 */
public class VehiculoView {
    private Vehiculo vehiculo;
    private String semaforoDocumental;   // VERDE | AMARILLO | ROJO
    private String detalleDocumental;
    private boolean mantenimientoProximo;
    private boolean mantenimientoVencido;

    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo v) { this.vehiculo = v; }
    public String getSemaforoDocumental() { return semaforoDocumental; }
    public void setSemaforoDocumental(String v) { this.semaforoDocumental = v; }
    public String getDetalleDocumental() { return detalleDocumental; }
    public void setDetalleDocumental(String v) { this.detalleDocumental = v; }
    public boolean isMantenimientoProximo() { return mantenimientoProximo; }
    public void setMantenimientoProximo(boolean v) { this.mantenimientoProximo = v; }
    public boolean isMantenimientoVencido() { return mantenimientoVencido; }
    public void setMantenimientoVencido(boolean v) { this.mantenimientoVencido = v; }
}
