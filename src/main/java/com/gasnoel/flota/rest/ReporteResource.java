package com.gasnoel.flota.rest;

import com.gasnoel.flota.dao.ReporteDAO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** DASH-02: reportes exportables (uso, mantenimiento, combustible, documentos). */
@Path("reportes")
@Produces(MediaType.APPLICATION_JSON)
public class ReporteResource {

    private final ReporteDAO dao = new ReporteDAO();

    @GET
    @Path("uso")
    public Response uso(@Context ContainerRequestContext ctx,
                        @QueryParam("desde") @DefaultValue("2000-01-01") String desde,
                        @QueryParam("hasta") @DefaultValue("2999-12-31") String hasta) {
        RestUtil.principal(ctx);
        return Response.ok(dao.usoPorProposito(desde + " 00:00:00", hasta + " 23:59:59")).build();
    }

    @GET
    @Path("mantenimiento")
    public Response mantenimiento(@Context ContainerRequestContext ctx) {
        RestUtil.principal(ctx);
        return Response.ok(dao.costoMantenimientoPorUnidad()).build();
    }

    @GET
    @Path("combustible")
    public Response combustible(@Context ContainerRequestContext ctx) {
        RestUtil.principal(ctx);
        return Response.ok(dao.combustiblePorVehiculo()).build();
    }

    @GET
    @Path("documentos")
    public Response documentos(@Context ContainerRequestContext ctx,
                               @QueryParam("dias") @DefaultValue("30") int dias) {
        RestUtil.principal(ctx);
        return Response.ok(dao.documentosPorVencer(dias)).build();
    }
}
