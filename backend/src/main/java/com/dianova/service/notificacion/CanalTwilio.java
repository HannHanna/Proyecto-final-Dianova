package com.dianova.service.notificacion;

import com.dianova.config.DianovaProperties;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * SMS y WhatsApp con la API REST de Twilio (POST /Accounts/{sid}/Messages.json).
 * Se llama con RestClient de Spring: no hace falta el SDK de Twilio.
 * WhatsApp usa el mismo endpoint con el prefijo "whatsapp:" en los numeros.
 */
@Component
public class CanalTwilio {

    private final DianovaProperties.Twilio config;
    private final RestClient cliente;

    public CanalTwilio(DianovaProperties propiedades, RestClient.Builder builder) {
        this.config = propiedades.getNotificaciones().getTwilio();
        this.cliente = builder.baseUrl(config.getUrlApi()).build();
    }

    public boolean habilitado() {
        return config.isHabilitado();
    }

    /** Devuelve el SID del mensaje que asigna Twilio. */
    public String enviarSms(String para, String texto) {
        return enviar(config.getNumeroSms(), para, texto);
    }

    public String enviarWhatsapp(String para, String texto) {
        return enviar("whatsapp:" + config.getNumeroWhatsapp(), "whatsapp:" + para, texto);
    }

    private String enviar(String desde, String para, String texto) {
        if (config.getAccountSid() == null || config.getAuthToken() == null) {
            throw new IllegalStateException("Faltan las credenciales de Twilio en application.properties");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("From", desde);
        form.add("To", para);
        form.add("Body", texto);

        try {
            JsonNode respuesta = cliente.post()
                    .uri("/Accounts/{sid}/Messages.json", config.getAccountSid())
                    .headers(h -> h.setBasicAuth(config.getAccountSid(), config.getAuthToken()))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(JsonNode.class);
            return respuesta == null ? null : respuesta.path("sid").asText(null);
        } catch (RestClientResponseException rechazo) {
            // Twilio responde {"code": 21608, "message": "..."}; se guarda el mensaje.
            String detalle = rechazo.getResponseBodyAsString();
            throw new IllegalStateException("Twilio respondio " + rechazo.getStatusCode().value() + ": " + detalle);
        }
    }
}
