package com.dianova.exception;

/** 403: el usuario esta autenticado pero no puede hacer esta operacion. */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
