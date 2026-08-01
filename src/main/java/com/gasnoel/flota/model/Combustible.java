package com.gasnoel.flota.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Carga de combustible (COMB-01). */
public class Combustible {
    private long id;
    private long vehiculoId;
    private Long solicitudId;   // vinculo automatico al viaje activo (COMB-02)
    private Long conductorId;
    private LocalDateTime fecha;
    private BigDecimal litros;
    private BigDecimal costo;
    private String estacion;
    private int odometro;
    private String ticketUrl;
    private LocalDateTime creadoEn;

    // Derivados para la vista
    private String vehiculoEconomico;
    private String conductorNombre;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(long v) { this.vehiculoId = v; }
    public Long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(Long v) { this.solicitudId = v; }
    public Long getConductorId() { return conductorId; }
    public void setConductorId(Long v) { this.conductorId = v; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime v) { this.fecha = v; }
    public BigDecimal getLitros() { return litros; }
    public void setLitros(BigDecimal v) { this.litros = v; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal v) { this.costo = v; }
    public String getEstacion() { return estacion; }
    public void setEstacion(String v) { this.estacion = v; }
    public int getOdometro() { return odometro; }
    public void setOdometro(int v) { this.odometro = v; }
    public String getTicketUrl() { return ticketUrl; }
    public void setTicketUrl(String v) { this.ticketUrl = v; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime v) { this.creadoEn = v; }
    public String getVehiculoEconomico() { return vehiculoEconomico; }
    public void setVehiculoEconomico(String v) { this.vehiculoEconomico = v; }
    public String getConductorNombre() { return conductorNombre; }
    public void setConductorNombre(String v) { this.conductorNombre = v; }
}
