package com.gasnoel.flota.service;

/** Excepcion de reglas de negocio; se traduce a HTTP 400/409 en la capa REST. */
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
