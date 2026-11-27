package com.dianova.exception;

/**
 * 422: la peticion esta bien formada pero rompe una regla del dominio
 * (correo repetido, materia duplicada, token de recuperacion vencido...).
 */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;

    public ReglaNegocioException(String mensaje) {
        this(null, mensaje);
    }

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
