package com.gasnoel.flota.model;

import java.time.LocalDateTime;

/** Bitacora de viaje generada al cerrar una solicitud (BIT-01). */
public class Bitacora {
    private long id;
    private long solicitudId;
    private long vehiculoId;
    private long conductorId;
    private String proposito;
    private String destino;
    private LocalDateTime fechaSalida;
    private LocalDateTime fechaRegreso;
    private Integer odometroInicial;
    private Integer odometroFinal;
    private Integer kmRecorridos;
    private String notas;
    private LocalDateTime creadoEn;

    // Derivados para la vista
    private String vehiculoEconomico;
    private String conductorNombre;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(long v) { this.solicitudId = v; }
    public long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(long v) { this.vehiculoId = v; }
    public long getConductorId() { return conductorId; }
    public void setConductorId(long v) { this.conductorId = v; }
    public String getProposito() { return proposito; }
    public void setProposito(String v) { this.proposito = v; }
    public String getDestino() { return destino; }
    public void setDestino(String v) { this.destino = v; }
    public LocalDateTime getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDateTime v) { this.fechaSalida = v; }
    public LocalDateTime getFechaRegreso() { return fechaRegreso; }
    public void setFechaRegreso(LocalDateTime v) { this.fechaRegreso = v; }
    public Integer getOdometroInicial() { return odometroInicial; }
    public void setOdometroInicial(Integer v) { this.odometroInicial = v; }
    public Integer getOdometroFinal() { return odometroFinal; }
    public void setOdometroFinal(Integer v) { this.odometroFinal = v; }
    public Integer getKmRecorridos() { return kmRecorridos; }
    public void setKmRecorridos(Integer v) { this.kmRecorridos = v; }
    public String getNotas() { return notas; }
    public void setNotas(String v) { this.notas = v; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime v) { this.creadoEn = v; }
    public String getVehiculoEconomico() { return vehiculoEconomico; }
    public void setVehiculoEconomico(String v) { this.vehiculoEconomico = v; }
    public String getConductorNombre() { return conductorNombre; }
    public void setConductorNombre(String v) { this.conductorNombre = v; }
}
