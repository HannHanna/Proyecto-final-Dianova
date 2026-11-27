package com.dianova.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Utilidades compartidas para filtros y ordenamiento del lado del servidor. */
public final class Consultas {

    private Consultas() {
    }

    /** Convierte "" o "   " en null para que los filtros opcionales no se apliquen. */
    public static String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String recortado = texto.trim();
        return recortado.isEmpty() ? null : recortado;
    }

    /**
     * Solo deja pasar las propiedades de ordenamiento permitidas. Sin esto,
     * un ?sort=cualquierCosa del cliente reventaria la consulta JPQL.
     */
    public static Pageable sanear(Pageable pageable, Set<String> permitidas, String porDefecto) {
        List<Sort.Order> ordenes = new ArrayList<>();
        for (Sort.Order orden : pageable.getSort()) {
            if (permitidas.contains(orden.getProperty())) {
                ordenes.add(orden);
            }
        }
        if (ordenes.isEmpty()) {
            ordenes.add(Sort.Order.asc(porDefecto));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(ordenes));
    }
}
