package com.gasnoel.flota.rest;

import com.gasnoel.flota.model.Proposito;
import com.gasnoel.flota.model.Solicitud;
import com.gasnoel.flota.rest.dto.AccionRequest;
import com.gasnoel.flota.rest.dto.SolicitudRequest;
import com.gasnoel.flota.security.UsuarioPrincipal;
import com.gasnoel.flota.service.NegocioException;
import com.gasnoel.flota.service.SolicitudService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

/** ASIG-01 / ASIG-03: solicitud, aprobacion, reasignacion, inicio y cierre. */
@Path("solicitudes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SolicitudResource {

    private final SolicitudService service = new SolicitudService();

    /** El Administrador ve todas; los demas roles solo las suyas. */
    @GET
    public Response listar(@Context ContainerRequestContext ctx) {
        UsuarioPrincipal p = RestUtil.principal(ctx);
        return Response.ok(p.esAdministrador()
                ? service.listar()
                : service.listarDeUsuario(p.getId())).build();
    }

    @GET
    @Path("{id}")
    public Response obtener(@Context ContainerRequestContext ctx, @PathParam("id") long id) {
        UsuarioPrincipal p = RestUtil.principal(ctx);
        Solicitud s = service.obtener(id);
        if (!p.esAdministrador() && s.getSolicitanteId() != p.getId()) {
            throw new NegocioException("No autorizado para ver esta solicitud");
        }
        return Response.ok(s).build();
    }

    @POST
    public Response crear(@Context ContainerRequestContext ctx, SolicitudRequest req) {
        UsuarioPrincipal p = RestUtil.principal(ctx);
        Solicitud s = new Solicitud();
        s.setVehiculoId(req.vehiculoId);
        s.setSolicitanteId(p.getId());
        s.setProposito(parseProposito(req.proposito));
        s.setPropositoDetalle(req.propositoDetalle);
        s.setDestino(req.destino);
        s.setFechaSalida(parseFecha(req.fechaSalida, "fechaSalida"));
        s.setFechaRegreso(parseFecha(req.fechaRegreso, "fechaRegreso"));
        return Response.status(Response.Status.CREATED).entity(service.crear(s)).build();
    }

    @POST
    @Path("{id}/aprobar")
    public Response aprobar(@Context ContainerRequestContext ctx, @PathParam("id") long id) {
        UsuarioPrincipal p = RestUtil.exigirAdmin(ctx);
        service.aprobar(id, p.getId());
        return Response.ok(Map.of("mensaje", "solicitud aprobada")).build();
    }

    @POST
    @Path("{id}/rechazar")
    public Response rechazar(@Context ContainerRequestContext ctx, @PathParam("id") long id) {
        UsuarioPrincipal p = RestUtil.exigirAdmin(ctx);
        service.rechazar(id, p.getId());
        return Response.ok(Map.of("mensaje", "solicitud rechazada")).build();
    }

    @POST
    @Path("{id}/reasignar")
    public Response reasignar(@Context ContainerRequestContext ctx,
                              @PathParam("id") long id, AccionRequest req) {
        UsuarioPrincipal p = RestUtil.exigirAdmin(ctx);
        if (req.vehiculoId == null) throw new NegocioException("vehiculoId es obligatorio");
        service.reasignar(id, req.vehiculoId, p.getId());
        return Response.ok(Map.of("mensaje", "solicitud reasignada")).build();
    }

    @POST
    @Path("{id}/iniciar")
    public Response iniciar(@Context ContainerRequestContext ctx,
                            @PathParam("id") long id, AccionRequest req) {
        RestUtil.principal(ctx);
        if (req.odometro == null) throw new NegocioException("odometro inicial es obligatorio");
        service.iniciar(id, req.odometro);
        return Response.ok(Map.of("mensaje", "viaje iniciado")).build();
    }

    /** ASIG-03 + BIT-01: cierra el viaje y devuelve la bitacora generada. */
    @POST
    @Path("{id}/cerrar")
    public Response cerrar(@Context ContainerRequestContext ctx,
                           @PathParam("id") long id, AccionRequest req) {
        RestUtil.principal(ctx);
        if (req.odometro == null) throw new NegocioException("odometro final es obligatorio");
        return Response.ok(service.cerrar(id, req.odometro, req.observaciones)).build();
    }

    private Proposito parseProposito(String v) {
        try {
            return Proposito.valueOf(v);
        } catch (Exception e) {
            throw new NegocioException("Proposito invalido: " + v);
        }
    }

    private LocalDateTime parseFecha(String v, String campo) {
        try {
            return LocalDateTime.parse(v);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new NegocioException("Formato de " + campo + " invalido (use ISO: 2026-08-01T09:00)");
        }
    }
}
