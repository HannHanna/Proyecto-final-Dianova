package com.dianova.web;

import com.dianova.dto.MateriaDtos;
import com.dianova.dto.PaginaDto;
import com.dianova.service.MateriaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Materias del usuario autenticado. */
@RestController
@RequestMapping("/materias")
public class MateriaController {

    private final MateriaService materias;

    public MateriaController(MateriaService materias) {
        this.materias = materias;
    }

    /** Listado paginado con busqueda; ?usuarioId= solo lo respeta el ADMIN. */
    @GetMapping
    public PaginaDto<MateriaDtos.MateriaDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long usuarioId,
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return materias.listar(q, usuarioId, pageable);
    }

    /** Lista completa sin paginar, para el combo del formulario de tareas. */
    @GetMapping("/mias")
    public List<MateriaDtos.MateriaDto> mias() {
        return materias.misMaterias();
    }

    @GetMapping("/{id}")
    public MateriaDtos.MateriaDto obtener(@PathVariable Long id) {
        return materias.obtener(id);
    }

    @GetMapping("/{id}/conteo-tareas")
    public Map<String, Long> conteoTareas(@PathVariable Long id) {
        return Map.of("tareas", materias.tareasDe(id));
    }

    @PostMapping
    public ResponseEntity<MateriaDtos.MateriaDto> crear(
            @Valid @RequestBody MateriaDtos.MateriaRequest peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materias.crear(peticion));
    }

    @PutMapping("/{id}")
    public MateriaDtos.MateriaDto actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MateriaDtos.MateriaRequest peticion) {
        return materias.actualizar(id, peticion);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        materias.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
