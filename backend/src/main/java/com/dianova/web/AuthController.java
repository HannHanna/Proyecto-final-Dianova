package com.dianova.web;

import com.dianova.dto.AuthDtos;
import com.dianova.dto.UsuarioDtos;
import com.dianova.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autenticacion. Las rutas /login, /registro, /verificar, /recuperar y /restablecer son
 * publicas; /logout y /yo exigen el token en el header Authorization.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public AuthDtos.TokenRespuesta login(@Valid @RequestBody AuthDtos.LoginRequest peticion) {
        return auth.login(peticion);
    }

    /** 201: la cuenta queda creada pero sin verificar; el enlace llega por correo. */
    @PostMapping("/registro")
    public ResponseEntity<AuthDtos.AvisoRespuesta> registro(
            @Valid @RequestBody AuthDtos.RegistroRequest peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.registro(peticion));
    }

    @PostMapping("/verificar")
    public AuthDtos.MensajeRespuesta verificar(@Valid @RequestBody AuthDtos.VerificarRequest peticion) {
        return auth.verificar(peticion);
    }

    @PostMapping("/logout")
    public AuthDtos.MensajeRespuesta logout() {
        return auth.logout();
    }

    @GetMapping("/yo")
    public UsuarioDtos.UsuarioDto yo() {
        return auth.yo();
    }

    @PostMapping("/recuperar")
    public AuthDtos.AvisoRespuesta recuperar(
            @Valid @RequestBody AuthDtos.RecuperarRequest peticion) {
        return auth.recuperar(peticion);
    }

    @PostMapping("/restablecer")
    public AuthDtos.MensajeRespuesta restablecer(
            @Valid @RequestBody AuthDtos.RestablecerRequest peticion) {
        return auth.restablecer(peticion);
    }
}
