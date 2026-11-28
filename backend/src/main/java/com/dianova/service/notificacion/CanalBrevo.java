package com.dianova.service.notificacion;

import com.dianova.config.DianovaProperties;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

/**
 * SMS transaccional con la API REST de Brevo:
 *   POST https://api.brevo.com/v3/transactionalSMS/send
 *   header api-key, cuerpo JSON {sender, recipient, content, type}
 * Se llama con RestClient de Spring: no hace falta ningun SDK.
 */
@Component
public class CanalBrevo {

    private final DianovaProperties.Brevo config;
    private final RestClient cliente;

    public CanalBrevo(DianovaProperties propiedades, RestClient.Builder builder) {
        this.config = propiedades.getNotificaciones().getBrevo();
        this.cliente = builder.baseUrl(config.getUrlApi()).build();
    }

    public boolean habilitado() {
        return config.isHabilitado();
    }

    /**
     * Envia el SMS y devuelve el messageId que asigna Brevo.
     * Brevo espera el numero con lada pero sin el "+": +525512345678 -> 525512345678.
     */
    public String enviarSms(String telefonoE164, String texto) {
        if (config.getApiKey() == null || config.getApiKey().isBlank()) {
            throw new IllegalStateException("Falta dianova.notificaciones.brevo.api-key en application.properties");
        }
        Map<String, Object> cuerpo = Map.of(
                "sender", config.getRemitente(),
                "recipient", telefonoE164.replace("+", ""),
                "content", texto,
                "type", "transactional");
        try {
            JsonNode respuesta = cliente.post()
                    .uri("/transactionalSMS/send")
                    .header("api-key", config.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .body(JsonNode.class);
            return respuesta == null ? null : respuesta.path("messageId").asText(null);
        } catch (RestClientResponseException rechazo) {
            // Brevo responde {"code": "...", "message": "..."}; se guarda en la bitacora.
            throw new IllegalStateException("Brevo respondio " + rechazo.getStatusCode().value()
                    + ": " + rechazo.getResponseBodyAsString());
        }
    }
}
