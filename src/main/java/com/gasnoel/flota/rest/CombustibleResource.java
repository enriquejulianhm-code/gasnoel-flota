package com.gasnoel.flota.rest;

import com.gasnoel.flota.model.Combustible;
import com.gasnoel.flota.security.UsuarioPrincipal;
import com.gasnoel.flota.service.CombustibleService;
import com.gasnoel.flota.service.NegocioException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** COMB-01/02: registro de cargas y metricas de rendimiento. */
@Path("combustible")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CombustibleResource {

    private final CombustibleService service = new CombustibleService();

    @GET
    public Response listar(@Context ContainerRequestContext ctx) {
        RestUtil.principal(ctx);
        return Response.ok(service.listar()).build();
    }

    /** Registro de carga; el conductor se toma del token. */
    @POST
    public Response registrar(@Context ContainerRequestContext ctx, Combustible c) {
        UsuarioPrincipal p = RestUtil.principal(ctx);
        if (c.getVehiculoId() <= 0) throw new NegocioException("vehiculoId es obligatorio");
        return Response.status(Response.Status.CREATED)
                .entity(service.registrar(c, p.getId())).build();
    }

    /** COMB-02: rendimiento (km/l, costo/km) por vehiculo. */
    @GET
    @Path("rendimiento")
    public Response rendimiento(@Context ContainerRequestContext ctx, @QueryParam("vehiculoId") long vehiculoId) {
        RestUtil.principal(ctx);
        if (vehiculoId <= 0) throw new NegocioException("vehiculoId es obligatorio");
        return Response.ok(service.rendimientoPorVehiculo(vehiculoId)).build();
    }
}
