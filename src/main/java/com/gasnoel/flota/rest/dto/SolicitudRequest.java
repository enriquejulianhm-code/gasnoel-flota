package com.gasnoel.flota.rest.dto;

public class SolicitudRequest {
    public long vehiculoId;
    public String proposito;         // VISITA_PLANTA, TRAMITE_CRE, ...
    public String propositoDetalle;
    public String destino;
    public String fechaSalida;       // ISO-8601: 2026-08-01T09:00
    public String fechaRegreso;
}
