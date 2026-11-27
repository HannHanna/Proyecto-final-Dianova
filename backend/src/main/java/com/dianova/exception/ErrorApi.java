package com.dianova.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Cuerpo JSON uniforme para todos los errores de la API. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorApi(
        LocalDateTime momento,
        int estado,
        String error,
        String mensaje,
        String ruta,
        List<Map<String, String>> detalles
) {
    public static ErrorApi de(int estado, String error, String mensaje, String ruta) {
        return new ErrorApi(LocalDateTime.now(), estado, error, mensaje, ruta, null);
    }

    public static ErrorApi conDetalles(int estado, String error, String mensaje, String ruta,
                                       List<Map<String, String>> detalles) {
        return new ErrorApi(LocalDateTime.now(), estado, error, mensaje, ruta, detalles);
    }
}
