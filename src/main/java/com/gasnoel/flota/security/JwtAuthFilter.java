package com.gasnoel.flota.security;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

/**
 * AUTH-01 / SEG-01: valida el JWT (Bearer o cookie "token") en cada llamada REST.
 * Deja pasar sin token las rutas publicas de autenticacion.
 */
@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION)
public class JwtAuthFilter implements ContainerRequestFilter {

    public static final String PRINCIPAL = "gasnoel.principal";

    @Override
    public void filter(ContainerRequestContext ctx) throws IOException {
        String path = ctx.getUriInfo().getPath();
        if (path.startsWith("auth/login") || "OPTIONS".equalsIgnoreCase(ctx.getMethod())) {
            return; // ruta publica
        }

        String token = extraerToken(ctx);
        if (token == null) {
            ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\":\"Token ausente\"}").build());
            return;
        }
        try {
            UsuarioPrincipal principal = JwtUtil.validar(token);
            ctx.setProperty(PRINCIPAL, principal);
        } catch (Exception e) {
            ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\":\"Token invalido o expirado\"}").build());
        }
    }

    private String extraerToken(ContainerRequestContext ctx) {
        String auth = ctx.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7).trim();
        }
        if (ctx.getCookies().containsKey("token")) {
            return ctx.getCookies().get("token").getValue();
        }
        return null;
    }
}
