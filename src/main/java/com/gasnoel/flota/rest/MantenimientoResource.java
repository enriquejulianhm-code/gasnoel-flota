package com.gasnoel.flota.rest;

import com.gasnoel.flota.model.Mantenimiento;
import com.gasnoel.flota.model.TipoMantenimiento;
import com.gasnoel.flota.service.MantenimientoService;
import com.gasnoel.flota.service.NegocioException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.time.LocalDate;

/** MANT-01: historial y registro de servicios de mantenimiento. */
@Path("mantenimientos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MantenimientoResource {

    private final MantenimientoService service = new MantenimientoService();

    @GET
    public Response listar(@Context ContainerRequestContext ctx, @QueryParam("vehiculoId") long vehiculoId) {
        RestUtil.principal(ctx);
        if (vehiculoId <= 0) throw new NegocioException("vehiculoId es obligatorio");
        return Response.ok(service.listarPorVehiculo(vehiculoId)).build();
    }

    @POST
    public Response registrar(@Context ContainerRequestContext ctx, Mantenimiento m) {
        RestUtil.exigirAdmin(ctx);
        // Normalizacion basica de campos que JSON-B ya mapeo desde el modelo.
        if (m.getTipo() == null) throw new NegocioException("El tipo de mantenimiento es obligatorio");
        if (m.getCosto() == null) m.setCosto(BigDecimal.ZERO);
        if (m.getFechaServicio() == null) m.setFechaServicio(LocalDate.now());
        return Response.status(Response.Status.CREATED).entity(service.registrar(m)).build();
    }

    /** Endpoint auxiliar: catalogo de tipos para poblar formularios. */
    @GET
    @Path("tipos")
    public Response tipos(@Context ContainerRequestContext ctx) {
        RestUtil.principal(ctx);
        return Response.ok(TipoMantenimiento.values()).build();
    }
}
