package com.gasnoel.flota.rest.dto;

public class CrearUsuarioRequest {
    public String nombre;
    public String correo;
    public String rol;       // ADMINISTRADOR | MANDO_MEDIO | MANDO_ALTO | SOLO_CONSULTA
    public String password;
    public Boolean activo;
}
