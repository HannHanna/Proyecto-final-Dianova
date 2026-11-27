package com.dianova.web;

import com.dianova.dto.NotificacionDtos;
import com.dianova.dto.PaginaDto;
import com.dianova.service.notificacion.RecordatorioService;
import com.dianova.dto.TareaDtos;
import com.dianova.service.TareaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Tareas del usuario autenticado: CRUD, listado filtrado y calendario. */
@RestController
@RequestMapping("/tareas")
public class TareaController {

    private final TareaService tareas;
    private final RecordatorioService recordatorios;

    public TareaController(TareaService tareas, RecordatorioService recordatorios) {
        this.tareas = tareas;
        this.recordatorios = recordatorios;
    }

    /**
     * Listado con paginacion y filtros resueltos en el servidor.
     * Ejemplo: /api/tareas?q=derivadas&estado=PENDIENTE&materiaId=1&page=0&size=10&sort=fechaEntrega,asc
     */
    @GetMapping
    public PaginaDto<TareaDtos.TareaDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long materiaId,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String prioridad,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 10, sort = "fechaEntrega", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return tareas.listar(q, materiaId, estado, prioridad, desde, hasta, pageable);
    }

    /** Lo que dibuja el calendario: tareas agrupadas por dia de entrega. */
    @GetMapping("/calendario")
    public List<TareaDtos.DiaCalendarioDto> calendario(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return tareas.calendario(desde, hasta);
    }

    @GetMapping("/etiquetas")
    public List<TareaDtos.EtiquetaDto> etiquetas() {
        return tareas.catalogoEtiquetas();
    }

    @GetMapping("/{id}")
    public TareaDtos.TareaDto obtener(@PathVariable Long id) {
        return tareas.obtener(id);
    }

    @PostMapping
    public ResponseEntity<TareaDtos.TareaDto> crear(
            @Valid @RequestBody TareaDtos.TareaRequest peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tareas.crear(peticion));
    }

    @PutMapping("/{id}")
    public TareaDtos.TareaDto actualizar(
            @PathVariable Long id,
            @Valid @RequestBody TareaDtos.TareaRequest peticion) {
        return tareas.actualizar(id, peticion);
    }

    @PatchMapping("/{id}/completada")
    public TareaDtos.TareaDto cambiarCompletada(
            @PathVariable Long id,
            @Valid @RequestBody TareaDtos.CompletadaRequest peticion) {
        return tareas.cambiarCompletada(id, peticion.completada());
    }

    /**
     * Envia un recordatorio REAL de la tarea por correo, SMS o WhatsApp.
     * Body: {"canal": "WHATSAPP"}. 503 si el proveedor rechaza el envio.
     */
    @PostMapping("/{id}/recordatorio")
    public NotificacionDtos.NotificacionDto recordatorio(
            @PathVariable Long id,
            @Valid @RequestBody NotificacionDtos.RecordatorioRequest peticion) {
        return recordatorios.recordar(id, peticion.canal());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        tareas.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
