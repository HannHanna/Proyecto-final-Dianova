package com.dianova.service.notificacion;

import com.dianova.domain.Tarea;
import com.dianova.domain.Usuario;
import org.springframework.web.util.HtmlUtils;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Textos de cada aviso. El HTML va con estilos en linea (los clientes de correo ignoran <style>). */
public final class Plantillas {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM, HH:mm", Locale.forLanguageTag("es-MX"));

    private Plantillas() {
    }

    public static NotificacionService.Mensaje bienvenida(Usuario u) {
        String texto = "Hola " + nombre(u) + ", tu cuenta de Dianova ya esta lista. "
                + "Registra tus materias y tareas y te avisaremos antes de cada entrega.";
        return new NotificacionService.Mensaje("Bienvenida a Dianova", texto,
                html("Bienvenida a Dianova", texto, null, null));
    }

    public static NotificacionService.Mensaje recuperacion(Usuario u, String enlace, long minutos) {
        String texto = "Hola " + nombre(u) + ", recibimos una solicitud para restablecer tu contrasena. "
                + "Abre este enlace (vence en " + minutos + " minutos): " + enlace
                + " . Si no fuiste tu, ignora este correo.";
        return new NotificacionService.Mensaje("Restablece tu contrasena", texto,
                html("Restablece tu contrasena",
                        "Hola " + nombre(u) + ", recibimos una solicitud para restablecer tu contrasena. "
                                + "El enlace vence en " + minutos + " minutos. Si no fuiste tu, ignora este correo.",
                        "Restablecer contrasena", enlace));
    }

    public static NotificacionService.Mensaje recuperacionSms(Usuario u) {
        return new NotificacionService.Mensaje("Solicitud de recuperacion",
                "Dianova: se solicito restablecer la contrasena de " + u.getCorreo()
                        + ". Revisa tu correo. Si no fuiste tu, ignora este mensaje.", null);
    }

    public static NotificacionService.Mensaje contrasenaCambiada(Usuario u) {
        String texto = "Dianova: la contrasena de " + u.getCorreo()
                + " acaba de cambiar y se cerraron tus otras sesiones. Si no fuiste tu, contacta al administrador.";
        return new NotificacionService.Mensaje("Tu contrasena cambio", texto,
                html("Tu contrasena cambio", texto, null, null));
    }

    public static NotificacionService.Mensaje recordatorio(Tarea t) {
        String materia = t.getMateria() == null ? "" : " (" + t.getMateria().getNombre() + ")";
        String texto = "Dianova: recuerda tu tarea \"" + t.getTitulo() + "\"" + materia
                + ", prioridad " + t.getPrioridad() + ". Entrega: " + FECHA.format(t.getFechaEntrega()) + ".";
        return new NotificacionService.Mensaje("Recordatorio: " + t.getTitulo(), texto,
                html("Recordatorio de entrega", texto, null, null));
    }

    public static NotificacionService.Mensaje resumenDiario(Usuario u, List<Tarea> tareas) {
        StringBuilder texto = new StringBuilder("Dianova: hola " + nombre(u) + ", en las proximas 24 h vencen "
                + tareas.size() + (tareas.size() == 1 ? " tarea" : " tareas") + ":");
        for (Tarea t : tareas) {
            texto.append("\n- ").append(t.getTitulo()).append(" (").append(FECHA.format(t.getFechaEntrega())).append(")");
        }
        return new NotificacionService.Mensaje("Tus entregas de las proximas 24 h", texto.toString(),
                html("Tus entregas de las proximas 24 h", texto.toString(), null, null));
    }

    private static String nombre(Usuario u) {
        String completo = u.getNombreCompleto() == null ? "" : u.getNombreCompleto().trim();
        int espacio = completo.indexOf(' ');
        return espacio > 0 ? completo.substring(0, espacio) : completo;
    }

    private static String html(String titulo, String cuerpo, String boton, String enlace) {
        String accion = boton == null ? "" :
                "<p style=\"margin:28px 0\"><a href=\"" + HtmlUtils.htmlEscape(enlace) + "\" "
                        + "style=\"background:#8C5A3B;color:#ffffff;padding:12px 22px;border-radius:8px;"
                        + "text-decoration:none;font-weight:bold\">" + HtmlUtils.htmlEscape(boton) + "</a></p>"
                        + "<p style=\"font-size:12px;color:#7a6a5c\">Si el boton no funciona, copia este enlace:<br>"
                        + HtmlUtils.htmlEscape(enlace) + "</p>";
        return "<!doctype html><html><body style=\"margin:0;background:#F7F1E8;font-family:Arial,sans-serif\">"
                + "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"><tr><td align=\"center\" style=\"padding:32px 12px\">"
                + "<table width=\"560\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:#ffffff;border-radius:12px;"
                + "border-top:6px solid #C9A227\"><tr><td style=\"padding:32px\">"
                + "<h1 style=\"margin:0 0 16px;color:#6B4226;font-size:22px\">" + HtmlUtils.htmlEscape(titulo) + "</h1>"
                + "<p style=\"color:#3b2f27;font-size:15px;line-height:1.6;white-space:pre-line\">"
                + HtmlUtils.htmlEscape(cuerpo) + "</p>" + accion
                + "</td></tr></table>"
                + "<p style=\"color:#9a8a7c;font-size:12px\">Dianova - organizador academico</p>"
                + "</td></tr></table></body></html>";
    }
}
