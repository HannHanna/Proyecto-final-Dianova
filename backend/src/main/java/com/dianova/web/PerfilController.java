package com.dianova.web;

import com.dianova.dto.AuthDtos;
import com.dianova.dto.PerfilDtos;
import com.dianova.dto.UsuarioDtos;
import com.dianova.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** "Mi perfil": cualquier usuario autenticado, solo sobre su propia cuenta. */
@RestController
@RequestMapping("/perfil")
public class PerfilController {

    private final PerfilService perfil;

    public PerfilController(PerfilService perfil) {
        this.perfil = perfil;
    }

    @GetMapping
    public UsuarioDtos.UsuarioDto obtener() {
        return perfil.obtener();
    }

    @PutMapping
    public UsuarioDtos.UsuarioDto actualizar(@Valid @RequestBody PerfilDtos.PerfilRequest peticion) {
        return perfil.actualizar(peticion);
    }

    /** Responde con un token NUEVO: el anterior queda revocado. */
    @PutMapping("/contrasena")
    public AuthDtos.TokenRespuesta cambiarContrasena(
            @Valid @RequestBody PerfilDtos.CambiarContrasenaRequest peticion) {
        return perfil.cambiarContrasena(peticion);
    }
}
