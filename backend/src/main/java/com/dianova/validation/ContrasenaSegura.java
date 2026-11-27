package com.dianova.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Politica de contrasena del proyecto: minimo 8 caracteres, una mayuscula,
 * un numero y un caracter especial. Se aplica con Bean Validation en los
 * DTOs de entrada, nunca con ifs dentro del controlador.
 */
@Documented
@Constraint(validatedBy = ContrasenaSeguraValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ContrasenaSegura {

    String message() default "La contrasena debe tener al menos 8 caracteres, una mayuscula, un numero y un caracter especial";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
