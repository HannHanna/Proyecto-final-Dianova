package com.dianova.security;

import com.dianova.exception.AccesoDenegadoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Acceso corto al usuario autenticado del hilo actual. */
public final class Actual {

    private Actual() {
    }

    public static UsuarioPrincipal usuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new AccesoDenegadoException("No hay un usuario autenticado");
        }
        return principal;
    }

    public static Long id() {
        return usuario().getId();
    }
}
