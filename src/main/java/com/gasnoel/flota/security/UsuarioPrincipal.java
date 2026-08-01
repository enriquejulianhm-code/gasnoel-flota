package com.gasnoel.flota.security;

import com.gasnoel.flota.model.Rol;

/** Identidad del usuario autenticado, extraida del JWT. */
public class UsuarioPrincipal {
    private final long id;
    private final String correo;
    private final String nombre;
    private final Rol rol;

    public UsuarioPrincipal(long id, String correo, String nombre, Rol rol) {
        this.id = id;
        this.correo = correo;
        this.nombre = nombre;
        this.rol = rol;
    }

    public long getId() { return id; }
    public String getCorreo() { return correo; }
    public String getNombre() { return nombre; }
    public Rol getRol() { return rol; }
    public boolean esAdministrador() { return rol == Rol.ADMINISTRADOR; }
}
