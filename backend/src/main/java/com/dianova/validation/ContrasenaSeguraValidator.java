package com.dianova.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ContrasenaSeguraValidator implements ConstraintValidator<ContrasenaSegura, String> {

    private static final String ESPECIALES = "!@#$%^&*()_+-=[]{};':\"\\|,.<>/?~`";

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        // null lo reporta @NotBlank; aqui solo validamos la fuerza.
        if (valor == null) {
            return true;
        }
        if (valor.length() < 8) {
            return false;
        }
        boolean mayuscula = false;
        boolean numero = false;
        boolean especial = false;
        for (char c : valor.toCharArray()) {
            if (Character.isUpperCase(c)) {
                mayuscula = true;
            } else if (Character.isDigit(c)) {
                numero = true;
            } else if (ESPECIALES.indexOf(c) >= 0) {
                especial = true;
            }
        }
        return mayuscula && numero && especial;
    }
}
