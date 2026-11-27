package com.dianova.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Envoltura de una pagina. La paginacion se resuelve en la base de datos
 * (LIMIT/OFFSET via Pageable); aqui solo se exponen los metadatos que el
 * frontend necesita para dibujar el paginador.
 */
public record PaginaDto<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas,
        boolean primera,
        boolean ultima
) {
    public static <E, T> PaginaDto<T> de(Page<E> pagina, Function<E, T> aDto) {
        return new PaginaDto<>(
                pagina.getContent().stream().map(aDto).toList(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast());
    }
}
