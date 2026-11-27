package com.dianova.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Hace que 401 y 403 salgan como JSON con el mismo formato que el resto
 * de los errores de la API, en lugar del HTML por defecto de Spring.
 */
@Component
public class RespuestasSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper json;

    public RespuestasSeguridad(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public void commence(HttpServletRequest peticion,
                         HttpServletResponse respuesta,
                         org.springframework.security.core.AuthenticationException excepcion)
            throws IOException {
        escribir(peticion, respuesta, HttpStatus.UNAUTHORIZED,
                "Necesitas iniciar sesion y enviar el token en el header Authorization");
    }

    @Override
    public void handle(HttpServletRequest peticion,
                       HttpServletResponse respuesta,
                       org.springframework.security.access.AccessDeniedException excepcion)
            throws IOException {
        escribir(peticion, respuesta, HttpStatus.FORBIDDEN,
                "Tu rol no tiene permiso para esta operacion");
    }

    private void escribir(HttpServletRequest peticion, HttpServletResponse respuesta,
                          HttpStatus estado, String mensaje) throws IOException {
        respuesta.setStatus(estado.value());
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setCharacterEncoding("UTF-8");

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("momento", LocalDateTime.now().toString());
        cuerpo.put("estado", estado.value());
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("ruta", peticion.getRequestURI());

        json.writeValue(respuesta.getOutputStream(), cuerpo);
    }
}
