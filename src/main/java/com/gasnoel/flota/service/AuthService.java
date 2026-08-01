package com.gasnoel.flota.service;

import com.gasnoel.flota.dao.AuditLogDAO;
import com.gasnoel.flota.dao.UsuarioDAO;
import com.gasnoel.flota.model.Usuario;
import com.gasnoel.flota.security.JwtUtil;
import com.gasnoel.flota.security.PasswordUtil;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Autenticacion (AUTH-01) con bloqueo por intentos (SEG-03) y auditoria (SEG-02).
 */
public class AuthService {

    private static final int MAX_INTENTOS = 5;
    private static final int MINUTOS_BLOQUEO = 15;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final AuditLogDAO auditDAO = new AuditLogDAO();

    /** Devuelve el JWT si las credenciales son validas. Mensaje generico ante error. */
    public String login(String correo, String password, String ip) {
        Optional<Usuario> opt = usuarioDAO.findByCorreo(correo);

        // Mensaje generico: no revela si el correo existe.
        if (opt.isEmpty()) {
            auditDAO.registrar(null, correo, "LOGIN_FALLIDO", "correo inexistente", ip);
            throw new NegocioException("Credenciales invalidas");
        }

        Usuario u = opt.get();

        if (!u.isActivo()) {
            auditDAO.registrar(u.getId(), correo, "LOGIN_BLOQUEADO", "cuenta inactiva", ip);
            throw new NegocioException("Credenciales invalidas");
        }

        // SEG-03: cuenta bloqueada temporalmente
        if (u.getBloqueadoHasta() != null && u.getBloqueadoHasta().isAfter(LocalDateTime.now())) {
            auditDAO.registrar(u.getId(), correo, "LOGIN_BLOQUEADO", "bloqueo temporal vigente", ip);
            throw new NegocioException("Cuenta bloqueada temporalmente. Intente mas tarde.");
        }

        if (!PasswordUtil.matches(password, u.getPasswordHash())) {
            int intentos = u.getIntentosFallidos() + 1;
            LocalDateTime bloqueo = null;
            String detalle = "intento " + intentos + "/" + MAX_INTENTOS;
            if (intentos >= MAX_INTENTOS) {
                bloqueo = LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEO);
                intentos = 0; // se reinicia el contador tras aplicar el bloqueo
                detalle = "cuenta bloqueada " + MINUTOS_BLOQUEO + " min";
            }
            usuarioDAO.updateIntentos(u.getId(), intentos, bloqueo);
            auditDAO.registrar(u.getId(), correo, "LOGIN_FALLIDO", detalle, ip);
            throw new NegocioException("Credenciales invalidas");
        }

        // Login correcto: reinicia intentos y audita.
        usuarioDAO.updateIntentos(u.getId(), 0, null);
        auditDAO.registrar(u.getId(), correo, "LOGIN_OK", "inicio de sesion", ip);
        return JwtUtil.generar(u);
    }
}
