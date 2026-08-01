package com.gasnoel.flota.rest.dto;

/** Payload generico para acciones sobre una solicitud (iniciar, cerrar, reasignar). */
public class AccionRequest {
    public Integer odometro;       // iniciar / cerrar
    public String observaciones;   // cerrar
    public Long vehiculoId;        // reasignar
}
