package com.gasnoel.flota.model;

import java.time.LocalDateTime;

/** Solicitud / asignacion / devolucion de vehiculo (ASIG-01 / ASIG-03). */
public class Solicitud {
    private long id;
    private long vehiculoId;
    private long solicitanteId;
    private Proposito proposito;
    private String propositoDetalle;
    private String destino;
    private LocalDateTime fechaSalida;
    private LocalDateTime fechaRegreso;
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;
    private Long aprobadaPor;
    private Integer odometroInicial;
    private Integer odometroFinal;
    private Integer kmRecorridos;
    private String observaciones;
    private LocalDateTime creadoEn;
    private LocalDateTime cerradaEn;

    // Campos derivados (solo lectura, para la vista)
    private String vehiculoEconomico;
    private String solicitanteNombre;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(long v) { this.vehiculoId = v; }
    public long getSolicitanteId() { return solicitanteId; }
    public void setSolicitanteId(long v) { this.solicitanteId = v; }
    public Proposito getProposito() { return proposito; }
    public void setProposito(Proposito v) { this.proposito = v; }
    public String getPropositoDetalle() { return propositoDetalle; }
    public void setPropositoDetalle(String v) { this.propositoDetalle = v; }
    public String getDestino() { return destino; }
    public void setDestino(String v) { this.destino = v; }
    public LocalDateTime getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDateTime v) { this.fechaSalida = v; }
    public LocalDateTime getFechaRegreso() { return fechaRegreso; }
    public void setFechaRegreso(LocalDateTime v) { this.fechaRegreso = v; }
    public EstadoSolicitud getEstado() { return estado; }
    public void setEstado(EstadoSolicitud v) { this.estado = v; }
    public Long getAprobadaPor() { return aprobadaPor; }
    public void setAprobadaPor(Long v) { this.aprobadaPor = v; }
    public Integer getOdometroInicial() { return odometroInicial; }
    public void setOdometroInicial(Integer v) { this.odometroInicial = v; }
    public Integer getOdometroFinal() { return odometroFinal; }
    public void setOdometroFinal(Integer v) { this.odometroFinal = v; }
    public Integer getKmRecorridos() { return kmRecorridos; }
    public void setKmRecorridos(Integer v) { this.kmRecorridos = v; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String v) { this.observaciones = v; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime v) { this.creadoEn = v; }
    public LocalDateTime getCerradaEn() { return cerradaEn; }
    public void setCerradaEn(LocalDateTime v) { this.cerradaEn = v; }
    public String getVehiculoEconomico() { return vehiculoEconomico; }
    public void setVehiculoEconomico(String v) { this.vehiculoEconomico = v; }
    public String getSolicitanteNombre() { return solicitanteNombre; }
    public void setSolicitanteNombre(String v) { this.solicitanteNombre = v; }
}
