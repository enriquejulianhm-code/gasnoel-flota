package com.gasnoel.flota.service;

import java.util.logging.Logger;

/**
 * MANT-02 (requerimiento externo): notificaciones al Administrador.
 * Punto de integracion con SMTP / SendGrid. En esta version registra el aviso
 * en el log del servidor; para produccion se sustituye enviarCorreo() por el
 * cliente de correo real (jakarta.mail o API de SendGrid).
 */
public class NotificacionService {

    private static final Logger LOG = Logger.getLogger(NotificacionService.class.getName());

    public void alertaMantenimiento(String economico, String motivo) {
        enviarCorreo("Alerta de mantenimiento - " + economico,
                "La unidad " + economico + " requiere atencion: " + motivo);
    }

    public void enviarCorreo(String asunto, String cuerpo) {
        // TODO produccion: integrar jakarta.mail o SendGrid.
        LOG.info("[NOTIFICACION] " + asunto + " | " + cuerpo);
    }
}
