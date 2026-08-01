package com.gasnoel.flota.rest;

import com.gasnoel.flota.model.Vehiculo;
import com.gasnoel.flota.service.VehiculoService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** FLOTA-01 / FLOTA-02: registro de flota e indicadores documentales. */
@Path("vehiculos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VehiculoResource {

    private final VehiculoService service = new VehiculoService();

    /** Lista con semaforo documental y estado de mantenimiento (FLOTA-02). */
    @GET
    public Response listar(@Context ContainerRequestContext ctx) {
        RestUtil.principal(ctx);
        return Response.ok(service.listarConIndicadores()).build();
    }

    @GET
    @Path("{id}")
    public Response obtener(@Context ContainerRequestContext ctx, @PathParam("id") long id) {
        RestUtil.principal(ctx);
        return Response.ok(service.construirVista(service.obtener(id))).build();
    }

    @POST
    public Response crear(@Context ContainerRequestContext ctx, Vehiculo v) {
        RestUtil.exigirAdmin(ctx);
        return Response.status(Response.Status.CREATED).entity(service.crear(v)).build();
    }

    @PUT
    @Path("{id}")
    public Response actualizar(@Context ContainerRequestContext ctx,
                               @PathParam("id") long id, Vehiculo v) {
        RestUtil.exigirAdmin(ctx);
        v.setId(id);
        service.actualizar(v);
        return Response.ok(java.util.Map.of("mensaje", "vehiculo actualizado")).build();
    }
}
