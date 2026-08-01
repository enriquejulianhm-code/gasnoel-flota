package com.gasnoel.flota.service;

import com.gasnoel.flota.model.Combustible;

import java.math.BigDecimal;
import java.util.List;

/** COMB-02: cargas de un vehiculo con metricas de rendimiento calculadas. */
public class RendimientoView {
    private List<Combustible> cargas;
    private BigDecimal litrosTotales;
    private BigDecimal gastoTotal;
    private Integer kmRecorridos;
    private Double kmPorLitro;      // rendimiento
    private BigDecimal costoPorKm;

    public List<Combustible> getCargas() { return cargas; }
    public void setCargas(List<Combustible> v) { this.cargas = v; }
    public BigDecimal getLitrosTotales() { return litrosTotales; }
    public void setLitrosTotales(BigDecimal v) { this.litrosTotales = v; }
    public BigDecimal getGastoTotal() { return gastoTotal; }
    public void setGastoTotal(BigDecimal v) { this.gastoTotal = v; }
    public Integer getKmRecorridos() { return kmRecorridos; }
    public void setKmRecorridos(Integer v) { this.kmRecorridos = v; }
    public Double getKmPorLitro() { return kmPorLitro; }
    public void setKmPorLitro(Double v) { this.kmPorLitro = v; }
    public BigDecimal getCostoPorKm() { return costoPorKm; }
    public void setCostoPorKm(BigDecimal v) { this.costoPorKm = v; }
}
