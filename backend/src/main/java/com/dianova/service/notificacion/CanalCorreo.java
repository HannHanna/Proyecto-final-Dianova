package com.dianova.service.notificacion;

import com.dianova.config.DianovaProperties;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Envio de correo con JavaMailSender. En el VPS apunta al Postfix local
 * (spring.mail.host=localhost, puerto 25), que firma con DKIM; no se usa
 * ningun servicio de terceros.
 */
@Component
public class CanalCorreo {

    private final ObjectProvider<JavaMailSender> remitente;
    private final DianovaProperties.Correo config;

    public CanalCorreo(ObjectProvider<JavaMailSender> remitente, DianovaProperties propiedades) {
        this.remitente = remitente;
        this.config = propiedades.getNotificaciones().getCorreo();
    }

    public boolean habilitado() {
        return config.isHabilitado();
    }

    /** Lanza excepcion si el servidor de correo rechaza el mensaje. */
    public void enviar(String para, String asunto, String textoPlano, String html) throws Exception {
        JavaMailSender mail = remitente.getIfAvailable();
        if (mail == null) {
            throw new IllegalStateException("Falta spring.mail.host en application.properties");
        }
        MimeMessage mensaje = mail.createMimeMessage();
        MimeMessageHelper ayudante = new MimeMessageHelper(mensaje, true, StandardCharsets.UTF_8.name());
        ayudante.setFrom(config.getRemitente(), config.getNombreRemitente());
        ayudante.setTo(para);
        ayudante.setSubject(asunto);
        // Texto plano + HTML: los filtros de spam penalizan los correos solo HTML.
        ayudante.setText(textoPlano, html);
        mail.send(mensaje);
    }
}
