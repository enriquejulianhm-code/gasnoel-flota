package com.gasnoel.flota.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Vehiculo utilitario (FLOTA-01). */
public class Vehiculo {
    private long id;
    private String numeroEconomico;
    private String placas;
    private String marca;
    private String modelo;
    private int anio;
    private String color;
    private String vin;
    private String plantaBase;
    private EstadoVehiculo estado = EstadoVehiculo.DISPONIBLE;
    private int odometro;
    private LocalDate fechaVerificacion;
    private LocalDate venceVerificacion;
    private LocalDate venceSeguro;
    private LocalDate venceTenencia;
    // MANT-01
    private int intervaloKm = 10000;
    private int intervaloDias = 180;
    private int odometroUltServicio;
    private LocalDate fechaUltServicio;
    private LocalDateTime creadoEn;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNumeroEconomico() { return numeroEconomico; }
    public void setNumeroEconomico(String v) { this.numeroEconomico = v; }
    public String getPlacas() { return placas; }
    public void setPlacas(String v) { this.placas = v; }
    public String getMarca() { return marca; }
    public void setMarca(String v) { this.marca = v; }
    public String getModelo() { return modelo; }
    public void setModelo(String v) { this.modelo = v; }
    public int getAnio() { return anio; }
    public void setAnio(int v) { this.anio = v; }
    public String getColor() { return color; }
    public void setColor(String v) { this.color = v; }
    public String getVin() { return vin; }
    public void setVin(String v) { this.vin = v; }
    public String getPlantaBase() { return plantaBase; }
    public void setPlantaBase(String v) { this.plantaBase = v; }
    public EstadoVehiculo getEstado() { return estado; }
    public void setEstado(EstadoVehiculo v) { this.estado = v; }
    public int getOdometro() { return odometro; }
    public void setOdometro(int v) { this.odometro = v; }
    public LocalDate getFechaVerificacion() { return fechaVerificacion; }
    public void setFechaVerificacion(LocalDate v) { this.fechaVerificacion = v; }
    public LocalDate getVenceVerificacion() { return venceVerificacion; }
    public void setVenceVerificacion(LocalDate v) { this.venceVerificacion = v; }
    public LocalDate getVenceSeguro() { return venceSeguro; }
    public void setVenceSeguro(LocalDate v) { this.venceSeguro = v; }
    public LocalDate getVenceTenencia() { return venceTenencia; }
    public void setVenceTenencia(LocalDate v) { this.venceTenencia = v; }
    public int getIntervaloKm() { return intervaloKm; }
    public void setIntervaloKm(int v) { this.intervaloKm = v; }
    public int getIntervaloDias() { return intervaloDias; }
    public void setIntervaloDias(int v) { this.intervaloDias = v; }
    public int getOdometroUltServicio() { return odometroUltServicio; }
    public void setOdometroUltServicio(int v) { this.odometroUltServicio = v; }
    public LocalDate getFechaUltServicio() { return fechaUltServicio; }
    public void setFechaUltServicio(LocalDate v) { this.fechaUltServicio = v; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime v) { this.creadoEn = v; }
}
