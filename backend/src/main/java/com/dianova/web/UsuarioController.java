package com.dianova.web;

import com.dianova.dto.PaginaDto;
import com.dianova.dto.UsuarioDtos;
import com.dianova.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * Gestion de usuarios.
 *   GET    -> ADMIN y DOCENTE (el DOCENTE solo ve estudiantes).
 *   POST / PUT / DELETE -> solo ADMIN.
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCENTE')")
    public PaginaDto<UsuarioDtos.UsuarioDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String rol,
            @RequestParam(required = false) Boolean activo,
            @PageableDefault(size = 10, sort = "nombreCompleto", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return usuarios.listar(q, rol, activo, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCENTE')")
    public UsuarioDtos.UsuarioDto obtener(@PathVariable Long id) {
        return usuarios.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioDtos.UsuarioDto> crear(
            @Valid @RequestBody UsuarioDtos.UsuarioCrearRequest peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarios.crear(peticion));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDtos.UsuarioDto actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioDtos.UsuarioActualizarRequest peticion) {
        return usuarios.actualizar(id, peticion);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarios.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
