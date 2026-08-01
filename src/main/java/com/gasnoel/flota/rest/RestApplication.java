package com.gasnoel.flota.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** Punto de montaje de la API REST: todas las rutas cuelgan de /api. */
@ApplicationPath("/api")
public class RestApplication extends Application {
    // El escaneo automatico de recursos y providers lo realiza el contenedor (GlassFish).
}
