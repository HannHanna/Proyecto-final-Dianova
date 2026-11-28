package com.dianova.validation;

import com.dianova.dto.AuthDtos;
import com.dianova.dto.PerfilDtos;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Politica de contrasena: 8+ caracteres, una mayuscula, un numero y un especial. */
class ContrasenaSeguraValidatorTest {

    private static Validator validador;
    private final ContrasenaSeguraValidator politica = new ContrasenaSeguraValidator();

    @BeforeAll
    static void preparar() {
        validador = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Dianova#2026", "Alumno#2026", "Abcdef1!", "X9_yyyyyy"})
    void aceptaContrasenasQueCumplen(String contrasena) {
        assertThat(politica.isValid(contrasena, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ab1!",          // menos de 8
            "dianova#2026",  // sin mayuscula
            "Dianova#xxxx",  // sin numero
            "Dianova2026",   // sin especial
            ""
    })
    void rechazaContrasenasDebiles(String contrasena) {
        assertThat(politica.isValid(contrasena, null)).isFalse();
    }

    @Test
    void registroReportaCampoContrasena() {
        var peticion = new AuthDtos.RegistroRequest("Ana Torres", "ana@alumno.mx", "debil", "+525512345678");
        Set<ConstraintViolation<AuthDtos.RegistroRequest>> errores = validador.validate(peticion);
        assertThat(errores).extracting(v -> v.getPropertyPath().toString()).containsExactly("contrasena");
    }

    @Test
    void registroRechazaCorreoYTelefonoInvalidos() {
        var peticion = new AuthDtos.RegistroRequest("Ana Torres", "no-es-correo", "Alumno#2026", "5512345678");
        Set<ConstraintViolation<AuthDtos.RegistroRequest>> errores = validador.validate(peticion);
        assertThat(errores).extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("correo", "telefono");
    }

    @Test
    void cambioDeContrasenaExigeConfirmacionIgual() {
        var distinta = new PerfilDtos.CambiarContrasenaRequest("Alumno#2026", "Nueva#2027", "Otra#2027");
        assertThat(validador.validate(distinta))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("confirmacionCoincide");

        var igual = new PerfilDtos.CambiarContrasenaRequest("Alumno#2026", "Nueva#2027", "Nueva#2027");
        assertThat(validador.validate(igual)).isEmpty();
    }
}
