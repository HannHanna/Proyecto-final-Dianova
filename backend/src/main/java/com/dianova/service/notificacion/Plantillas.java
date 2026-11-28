package com.dianova.service.notificacion;

import com.dianova.domain.Usuario;
import org.springframework.web.util.HtmlUtils;

/**
 * Textos de los dos avisos del sistema:
 *   registro              -> correo con el enlace para verificar la cuenta
 *   contrasena olvidada   -> SMS con el enlace para restablecerla
 */
public final class Plantillas {

    private Plantillas() {
    }

    public static NotificacionService.Mensaje bienvenida(Usuario u, String enlace) {
        String saludo = "Hola " + nombre(u) + ", gracias por registrarte en Dianova. "
                + "Para activar tu cuenta confirma tu correo con el siguiente enlace.";
        String texto = saludo + "\n\n" + enlace
                + "\n\nSi tu no creaste esta cuenta, ignora este mensaje.";
        return new NotificacionService.Mensaje("Confirma tu correo en Dianova", texto,
                html("Confirma tu correo", saludo, "Activar mi cuenta", enlace));
    }

    /**
     * Contrasena olvidada: el enlace con el token viaja por SMS.
     * Corto a proposito: un SMS de mas de 160 caracteres se cobra doble.
     */
    public static NotificacionService.Mensaje recuperacionSms(String enlace, long minutos) {
        return new NotificacionService.Mensaje("Restablece tu contrasena",
                "Dianova: restablece tu contrasena (vence en " + minutos + " min): " + enlace, null);
    }

    private static String nombre(Usuario u) {
        String completo = u.getNombreCompleto() == null ? "" : u.getNombreCompleto().trim();
        int espacio = completo.indexOf(' ');
        return espacio > 0 ? completo.substring(0, espacio) : completo;
    }

    private static String html(String titulo, String cuerpo, String boton, String enlace) {
        String url = HtmlUtils.htmlEscape(enlace);
        return "<!doctype html><html><body style=\"margin:0;background:#F7F1E8;font-family:Arial,sans-serif\">"
                + "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"><tr><td align=\"center\" style=\"padding:32px 12px\">"
                + "<table width=\"560\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:#ffffff;border-radius:12px;"
                + "border-top:6px solid #C9A227\"><tr><td style=\"padding:32px\">"
                + "<h1 style=\"margin:0 0 16px;color:#6B4226;font-size:22px\">" + HtmlUtils.htmlEscape(titulo) + "</h1>"
                + "<p style=\"color:#3b2f27;font-size:15px;line-height:1.6\">" + HtmlUtils.htmlEscape(cuerpo) + "</p>"
                + "<p style=\"margin:24px 0\"><a href=\"" + url + "\" style=\"background:#6B4226;color:#ffffff;"
                + "padding:12px 22px;border-radius:8px;text-decoration:none;font-weight:bold\">"
                + HtmlUtils.htmlEscape(boton) + "</a></p>"
                + "<p style=\"color:#9a8a7c;font-size:12px;word-break:break-all\">Si el boton no funciona, copia este enlace: "
                + url + "</p>"
                + "</td></tr></table>"
                + "<p style=\"color:#9a8a7c;font-size:12px\">Dianova - organizador academico</p>"
                + "</td></tr></table></body></html>";
    }
}
