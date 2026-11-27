package com.dianova.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/** Endpoint publico para comprobar que la API responde. */
@RestController
@RequestMapping("/salud")
public class SaludController {

    @GetMapping
    public Map<String, Object> salud() {
        return Map.of(
                "estado", "ok",
                "servicio", "dianova-api",
                "momento", LocalDateTime.now().toString());
    }
}
