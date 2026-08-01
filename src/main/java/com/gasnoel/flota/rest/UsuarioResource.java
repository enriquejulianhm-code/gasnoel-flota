package com.gasnoel.flota.rest;

import com.gasnoel.flota.model.Rol;
import com.gasnoel.flota.model.Usuario;
import com.gasnoel.flota.rest.dto.CrearUsuarioRequest;
import com.gasnoel.flota.service.NegocioException;
import com.gasnoel.flota.service.UsuarioService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** AUTH-02: gestion de usuarios (solo Administrador). */
@Path("usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    private final UsuarioService service = new UsuarioService();

    @GET
    public Response listar(@Context ContainerRequestContext ctx) {
        RestUtil.exigirAdmin(ctx);
        var usuarios = service.listar();
        usuarios.forEach(u -> u.setPasswordHash(null));
        return Response.ok(usuarios).build();
    }

    @POST
    public Response crear(@Context ContainerRequestContext ctx, CrearUsuarioRequest req) {
        RestUtil.exigirAdmin(ctx);
        Usuario u = new Usuario();
        u.setNombre(req.nombre);
        u.setCorreo(req.correo);
        u.setActivo(req.activo == null || req.activo);
        u.setRol(parseRol(req.rol));
        Usuario creado = service.crear(u, req.password);
        return Response.status(Response.Status.CREATED).entity(creado).build();
    }

    @PUT
    @Path("{id}")
    public Response actualizar(@Context ContainerRequestContext ctx,
                               @PathParam("id") long id, CrearUsuarioRequest req) {
        RestUtil.exigirAdmin(ctx);
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre(req.nombre);
        u.setCorreo(req.correo);
        u.setActivo(req.activo == null || req.activo);
        u.setRol(parseRol(req.rol));
        service.actualizar(u);
        if (req.password != null && !req.password.isBlank()) {
            service.cambiarPassword(id, req.password);
        }
        return Response.ok(java.util.Map.of("mensaje", "usuario actualizado")).build();
    }

    private Rol parseRol(String rol) {
        try {
            return Rol.valueOf(rol);
        } catch (Exception e) {
            throw new NegocioException("Rol invalido: " + rol);
        }
    }
}
