package com.dianova.security;

import com.dianova.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Lee el JWT del header "Authorization: Bearer ..." y, si es valido,
 * autentica la peticion.
 *
 * Ademas de la firma se comprueba que la version del token coincida con
 * usuarios.token_version: asi un token emitido antes de un logout (o de un
 * cambio de contrasena) queda invalidado aunque todavia no haya vencido.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final JwtService jwt;
    private final UsuarioRepository usuarios;

    public JwtAuthenticationFilter(JwtService jwt, UsuarioRepository usuarios) {
        this.jwt = jwt;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion,
                                    HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {

        String header = peticion.getHeader("Authorization");
        if (header == null || !header.startsWith(PREFIJO)) {
            cadena.doFilter(peticion, respuesta);
            return;
        }

        Claims claims = jwt.leer(header.substring(PREFIJO.length()).trim());
        if (claims == null) {
            cadena.doFilter(peticion, respuesta);
            return;
        }

        Long usuarioId;
        try {
            usuarioId = Long.valueOf(claims.getSubject());
        } catch (NumberFormatException malFormado) {
            cadena.doFilter(peticion, respuesta);
            return;
        }

        Integer versionToken = claims.get(JwtService.CLAIM_VERSION, Integer.class);

        usuarios.findWithRolById(usuarioId)
                .filter(usuario -> usuario.isActivo())
                .filter(usuario -> versionToken != null && usuario.getTokenVersion() == versionToken)
                .ifPresent(usuario -> {
                    UsuarioPrincipal principal = UsuarioPrincipal.de(usuario);
                    UsernamePasswordAuthenticationToken autenticacion =
                            new UsernamePasswordAuthenticationToken(
                                    principal, null, principal.getAuthorities());
                    autenticacion.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(peticion));
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                });

        cadena.doFilter(peticion, respuesta);
    }
}
