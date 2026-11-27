package com.dianova.web;

import com.dianova.dto.ResumenDto;
import com.dianova.service.ResumenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Panel de resumen del usuario autenticado. */
@RestController
@RequestMapping("/resumen")
public class ResumenController {

    private final ResumenService resumen;

    public ResumenController(ResumenService resumen) {
        this.resumen = resumen;
    }

    @GetMapping
    public ResumenDto resumen() {
        return resumen.resumen();
    }
}
