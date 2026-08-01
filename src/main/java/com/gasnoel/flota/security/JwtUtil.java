package com.gasnoel.flota.security;

import com.gasnoel.flota.dao.Database;
import com.gasnoel.flota.model.Rol;
import com.gasnoel.flota.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Generacion y validacion de JSON Web Tokens (AUTH-01). */
public final class JwtUtil {

    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(Database.prop("jwt.secret").getBytes(StandardCharsets.UTF_8));
    private static final long EXP_MS =
            Long.parseLong(Database.prop("jwt.expiration.hours")) * 60L * 60L * 1000L;

    private JwtUtil() { }

    public static String generar(Usuario u) {
        Date ahora = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(u.getId()))
                .claim("correo", u.getCorreo())
                .claim("nombre", u.getNombre())
                .claim("rol", u.getRol().name())
                .setIssuedAt(ahora)
                .setExpiration(new Date(ahora.getTime() + EXP_MS))
                .signWith(KEY)
                .compact();
    }

    /** Devuelve el principal si el token es valido; lanza excepcion si no. */
    public static UsuarioPrincipal validar(String token) {
        Claims c = Jwts.parserBuilder().setSigningKey(KEY).build()
                .parseClaimsJws(token).getBody();
        return new UsuarioPrincipal(
                Long.parseLong(c.getSubject()),
                c.get("correo", String.class),
                c.get("nombre", String.class),
                Rol.valueOf(c.get("rol", String.class)));
    }
}
