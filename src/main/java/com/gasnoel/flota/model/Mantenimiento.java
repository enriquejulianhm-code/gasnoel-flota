package com.gasnoel.flota.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Servicio de mantenimiento realizado (MANT-01). */
public class Mantenimiento {
    private long id;
    private long vehiculoId;
    private TipoMantenimiento tipo;
    private String descripcion;
    private BigDecimal costo = BigDecimal.ZERO;
    private String taller;
    private String tecnico;
    private Integer odometro;
    private LocalDate fechaServicio;
    private LocalDateTime creadoEn;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(long v) { this.vehiculoId = v; }
    public TipoMantenimiento getTipo() { return tipo; }
    public void setTipo(TipoMantenimiento v) { this.tipo = v; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String v) { this.descripcion = v; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal v) { this.costo = v; }
    public String getTaller() { return taller; }
    public void setTaller(String v) { this.taller = v; }
    public String getTecnico() { return tecnico; }
    public void setTecnico(String v) { this.tecnico = v; }
    public Integer getOdometro() { return odometro; }
    public void setOdometro(Integer v) { this.odometro = v; }
    public LocalDate getFechaServicio() { return fechaServicio; }
    public void setFechaServicio(LocalDate v) { this.fechaServicio = v; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime v) { this.creadoEn = v; }
}
