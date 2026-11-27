package com.dianova.web;

import com.dianova.dto.NotificacionDtos;
import com.dianova.dto.PaginaDto;
import com.dianova.service.notificacion.NotificacionService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Bitacora de correos, SMS y WhatsApp enviados.
 * ADMIN: todas (filtro opcional ?usuarioId=). Los demas: solo las suyas.
 */
@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

    private final NotificacionService notificaciones;

    public NotificacionController(NotificacionService notificaciones) {
        this.notificaciones = notificaciones;
    }

    @GetMapping
    public PaginaDto<NotificacionDtos.NotificacionDto> listar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String canal,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10, sort = "creadoEn", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return notificaciones.listar(usuarioId, canal, estado, q, pageable);
    }
}
