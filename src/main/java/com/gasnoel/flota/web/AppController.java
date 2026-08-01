package com.gasnoel.flota.web;

import com.gasnoel.flota.security.JwtUtil;
import com.gasnoel.flota.security.UsuarioPrincipal;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/**
 * Controlador MVC de la navegacion web. Protege las paginas del panel:
 * valida el JWT (cookie) y reenvia a la vista JSP correspondiente.
 */
@WebServlet("/panel/*")
public class AppController extends HttpServlet {

    private static final Set<String> VISTAS = Set.of(
            "dashboard", "vehiculos", "solicitudes", "calendario",
            "combustible", "mantenimiento", "bitacora", "reportes", "usuarios");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String token = leerToken(req);
        UsuarioPrincipal principal = null;
        if (token != null) {
            try {
                principal = JwtUtil.validar(token);
            } catch (Exception ignore) {
                // token invalido o expirado
            }
        }
        if (principal == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String path = req.getPathInfo();               // p.ej. /vehiculos
        String vista = (path == null || path.equals("/")) ? "dashboard" : path.substring(1);
        if (!VISTAS.contains(vista)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        // Solo el Administrador entra a la gestion de usuarios (AUTH-02).
        if (vista.equals("usuarios") && !principal.esAdministrador()) {
            resp.sendRedirect(req.getContextPath() + "/panel/dashboard");
            return;
        }

        req.setAttribute("usuarioNombre", principal.getNombre());
        req.setAttribute("usuarioRol", principal.getRol().name());
        req.setAttribute("esAdmin", principal.esAdministrador());
        req.setAttribute("vistaActual", vista);
        req.getRequestDispatcher("/WEB-INF/jsp/" + vista + ".jsp").forward(req, resp);
    }

    private String leerToken(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if ("token".equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
