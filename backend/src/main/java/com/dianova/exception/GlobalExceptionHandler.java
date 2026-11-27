package com.dianova.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un solo lugar para traducir excepciones a respuestas JSON con el codigo
 * HTTP correcto: 400, 401, 403, 404, 422 y 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------------- 400: peticion mal formada ----------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> validacion(MethodArgumentNotValidException ex,
                                               HttpServletRequest peticion) {
        List<Map<String, String>> detalles = new ArrayList<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            Map<String, String> detalle = new LinkedHashMap<>();
            detalle.put("campo", error.getField());
            detalle.put("mensaje", error.getDefaultMessage());
            detalles.add(detalle);
        }
        ex.getBindingResult().getGlobalErrors().forEach(error -> {
            Map<String, String> detalle = new LinkedHashMap<>();
            detalle.put("campo", error.getObjectName());
            detalle.put("mensaje", error.getDefaultMessage());
            detalles.add(detalle);
        });
        return respuesta(HttpStatus.BAD_REQUEST,
                "Hay campos invalidos en la peticion", peticion, detalles);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorApi> violaciones(ConstraintViolationException ex,
                                                HttpServletRequest peticion) {
        List<Map<String, String>> detalles = new ArrayList<>();
        for (ConstraintViolation<?> violacion : ex.getConstraintViolations()) {
            Map<String, String> detalle = new LinkedHashMap<>();
            detalle.put("campo", String.valueOf(violacion.getPropertyPath()));
            detalle.put("mensaje", violacion.getMessage());
            detalles.add(detalle);
        }
        return respuesta(HttpStatus.BAD_REQUEST,
                "Hay parametros invalidos en la peticion", peticion, detalles);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorApi> malFormada(Exception ex, HttpServletRequest peticion) {
        return respuesta(HttpStatus.BAD_REQUEST,
                "La peticion no se pudo leer: revisa el formato de los datos", peticion, null);
    }

    // ---------------- 401 y 403 ----------------

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorApi> credenciales(BadCredentialsException ex,
                                                 HttpServletRequest peticion) {
        return respuesta(HttpStatus.UNAUTHORIZED, "Correo o contrasena incorrectos", peticion, null);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorApi> desactivada(DisabledException ex,
                                                HttpServletRequest peticion) {
        return respuesta(HttpStatus.UNAUTHORIZED, "La cuenta esta desactivada", peticion, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorApi> noAutenticado(AuthenticationException ex,
                                                  HttpServletRequest peticion) {
        return respuesta(HttpStatus.UNAUTHORIZED, "No autenticado", peticion, null);
    }

    @ExceptionHandler({AccessDeniedException.class, AccesoDenegadoException.class})
    public ResponseEntity<ErrorApi> denegado(Exception ex, HttpServletRequest peticion) {
        return respuesta(HttpStatus.FORBIDDEN,
                ex.getMessage() == null ? "Acceso denegado" : ex.getMessage(), peticion, null);
    }

    // ---------------- 404 ----------------

    @ExceptionHandler({RecursoNoEncontradoException.class, NoHandlerFoundException.class,
            NoResourceFoundException.class})
    public ResponseEntity<ErrorApi> noEncontrado(Exception ex, HttpServletRequest peticion) {
        return respuesta(HttpStatus.NOT_FOUND,
                ex instanceof RecursoNoEncontradoException ? ex.getMessage() : "Ruta no encontrada",
                peticion, null);
    }

    // ---------------- 405 y 415 ----------------

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorApi> metodo(HttpRequestMethodNotSupportedException ex,
                                           HttpServletRequest peticion) {
        return respuesta(HttpStatus.METHOD_NOT_ALLOWED,
                "El metodo " + ex.getMethod() + " no esta permitido en esta ruta", peticion, null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorApi> tipoContenido(HttpMediaTypeNotSupportedException ex,
                                                  HttpServletRequest peticion) {
        return respuesta(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "El cuerpo debe enviarse como application/json", peticion, null);
    }

    // ---------------- 422: regla de negocio ----------------

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorApi> regla(ReglaNegocioException ex, HttpServletRequest peticion) {
        List<Map<String, String>> detalles = null;
        if (ex.getCampo() != null) {
            Map<String, String> detalle = new LinkedHashMap<>();
            detalle.put("campo", ex.getCampo());
            detalle.put("mensaje", ex.getMessage());
            detalles = List.of(detalle);
        }
        return respuesta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), peticion, detalles);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> integridad(DataIntegrityViolationException ex,
                                               HttpServletRequest peticion) {
        log.warn("Violacion de integridad en {}: {}", peticion.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return respuesta(HttpStatus.UNPROCESSABLE_ENTITY,
                "La operacion rompe una restriccion de la base de datos", peticion, null);
    }

    // ---------------- 503: correo o Twilio no disponibles ----------------

    @ExceptionHandler(ServicioExternoException.class)
    public ResponseEntity<ErrorApi> externo(ServicioExternoException ex, HttpServletRequest peticion) {
        log.warn("Fallo un servicio externo en {}: {}", peticion.getRequestURI(), ex.getMessage());
        return respuesta(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), peticion, null);
    }

    // ---------------- 500 ----------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApi> inesperado(Exception ex, HttpServletRequest peticion) {
        log.error("Error no controlado en {}", peticion.getRequestURI(), ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrio un error inesperado en el servidor", peticion, null);
    }

    private ResponseEntity<ErrorApi> respuesta(HttpStatus estado, String mensaje,
                                               HttpServletRequest peticion,
                                               List<Map<String, String>> detalles) {
        ErrorApi cuerpo = detalles == null
                ? ErrorApi.de(estado.value(), estado.getReasonPhrase(), mensaje, peticion.getRequestURI())
                : ErrorApi.conDetalles(estado.value(), estado.getReasonPhrase(), mensaje,
                        peticion.getRequestURI(), detalles);
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
