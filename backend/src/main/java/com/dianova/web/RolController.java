package com.dianova.web;

import com.dianova.dto.UsuarioDtos;
import com.dianova.service.UsuarioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catalogo de roles, para los combos del panel de administracion. */
@RestController
@RequestMapping("/roles")
public class RolController {

    private final UsuarioService usuarios;

    public RolController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCENTE')")
    public List<UsuarioDtos.RolDto> listar() {
        return usuarios.roles();
    }
}
