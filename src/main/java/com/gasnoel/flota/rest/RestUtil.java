package com.gasnoel.flota.rest;

import com.gasnoel.flota.security.JwtAuthFilter;
import com.gasnoel.flota.security.UsuarioPrincipal;
import com.gasnoel.flota.service.NegocioException;
import jakarta.ws.rs.container.ContainerRequestContext;

/** Utilidades comunes de la capa REST: obtener y validar el usuario autenticado. */
public final class RestUtil {

    private RestUtil() { }

    public static UsuarioPrincipal principal(ContainerRequestContext ctx) {
        Object p = ctx.getProperty(JwtAuthFilter.PRINCIPAL);
        if (p == null) throw new NegocioException("Sesion no valida");
        return (UsuarioPrincipal) p;
    }

    /** AUTH-02: exige rol ADMINISTRADOR para operaciones de gestion. */
    public static UsuarioPrincipal exigirAdmin(ContainerRequestContext ctx) {
        UsuarioPrincipal p = principal(ctx);
        if (!p.esAdministrador()) {
            throw new NegocioException("Operacion permitida solo al Administrador");
        }
        return p;
    }
}
