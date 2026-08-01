package com.gasnoel.flota.rest;

import com.gasnoel.flota.rest.dto.LoginRequest;
import com.gasnoel.flota.security.UsuarioPrincipal;
import com.gasnoel.flota.service.AuthService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.*;

import java.util.Map;

/** AUTH-01: login/logout y consulta del usuario en sesion. */
@Path("auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private final AuthService authService = new AuthService();

    @POST
    @Path("login")
    public Response login(LoginRequest req, @Context HttpHeaders headers) {
        String ip = headers.getHeaderString("X-Forwarded-For");
        String token = authService.login(req.correo, req.password, ip);

        // Cookie HttpOnly para la navegacion JSP; el cuerpo trae el token para clientes REST/moviles.
        NewCookie cookie = new NewCookie.Builder("token")
                .value(token).path("/").httpOnly(true).maxAge(8 * 3600).build();
        return Response.ok(Map.of("token", token)).cookie(cookie).build();
    }

    @POST
    @Path("logout")
    public Response logout() {
        NewCookie borrar = new NewCookie.Builder("token")
                .value("").path("/").httpOnly(true).maxAge(0).build();
        return Response.ok(Map.of("mensaje", "sesion cerrada")).cookie(borrar).build();
    }

    @GET
    @Path("me")
    public Response me(@Context ContainerRequestContext ctx) {
        UsuarioPrincipal p = RestUtil.principal(ctx);
        return Response.ok(Map.of(
                "id", p.getId(),
                "correo", p.getCorreo(),
                "nombre", p.getNombre(),
                "rol", p.getRol().name())).build();
    }
}
