package com.gasnoel.flota.rest;

import com.gasnoel.flota.dao.BitacoraDAO;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** BIT-01: consulta de la bitacora consolidada de viajes. */
@Path("bitacora")
@Produces(MediaType.APPLICATION_JSON)
public class BitacoraResource {

    private final BitacoraDAO dao = new BitacoraDAO();

    @GET
    public Response listar(@Context ContainerRequestContext ctx) {
        RestUtil.principal(ctx);
        return Response.ok(dao.findAll()).build();
    }
}
