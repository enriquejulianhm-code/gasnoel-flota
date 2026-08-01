package com.gasnoel.flota.service;

import com.gasnoel.flota.dao.UsuarioDAO;
import com.gasnoel.flota.model.Usuario;
import com.gasnoel.flota.security.PasswordUtil;

import java.util.List;

/** Gestion de usuarios (AUTH-02), exclusiva del Administrador. */
public class UsuarioService {

    private final UsuarioDAO dao = new UsuarioDAO();

    public List<Usuario> listar() {
        return dao.findAll();
    }

    public Usuario crear(Usuario u, String passwordPlano) {
        if (u.getCorreo() == null || !u.getCorreo().contains("@")) {
            throw new NegocioException("Correo invalido");
        }
        if (dao.findByCorreo(u.getCorreo()).isPresent()) {
            throw new NegocioException("Ya existe un usuario con ese correo");
        }
        if (passwordPlano == null || passwordPlano.length() < 8) {
            throw new NegocioException("La contrasena debe tener al menos 8 caracteres");
        }
        u.setPasswordHash(PasswordUtil.hash(passwordPlano));
        long id = dao.insert(u);
        u.setId(id);
        u.setPasswordHash(null);
        return u;
    }

    public void actualizar(Usuario u) {
        dao.findById(u.getId()).orElseThrow(() -> new NegocioException("Usuario no encontrado"));
        dao.update(u);
    }

    public void cambiarPassword(long id, String passwordPlano) {
        if (passwordPlano == null || passwordPlano.length() < 8) {
            throw new NegocioException("La contrasena debe tener al menos 8 caracteres");
        }
        dao.updatePassword(id, PasswordUtil.hash(passwordPlano));
    }
}
