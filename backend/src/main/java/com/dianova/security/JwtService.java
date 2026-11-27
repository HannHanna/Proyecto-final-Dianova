package com.dianova.security;

import com.dianova.config.DianovaProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/** Emite y verifica los JWT (HS256). El secreto viene de application.properties. */
@Service
public class JwtService {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_VERSION = "tv";

    private final SecretKey clave;
    private final String emisor;
    private final long expiracionMinutos;

    public JwtService(DianovaProperties propiedades) {
        this.emisor = propiedades.getJwt().getEmisor();
        this.expiracionMinutos = propiedades.getJwt().getExpiracionMinutos();
        this.clave = construirClave(propiedades.getJwt().getSecreto());
    }

    private static SecretKey construirClave(String secreto) {
        if (secreto == null || secreto.isBlank()) {
            throw new IllegalStateException(
                    "Falta dianova.jwt.secreto en application.properties. "
                            + "Generalo con: openssl rand -base64 48");
        }
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(secreto);
        } catch (RuntimeException noEsBase64) {
            bytes = secreto.getBytes(StandardCharsets.UTF_8);
        }
        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "dianova.jwt.secreto es demasiado corto: HS256 necesita al menos 32 bytes. "
                            + "Generalo con: openssl rand -base64 48");
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    public String emitir(UsuarioPrincipal usuario) {
        Instant ahora = Instant.now();
        Instant vence = ahora.plusSeconds(expiracionMinutos * 60);
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(emisor)
                .subject(String.valueOf(usuario.getId()))
                .claim(CLAIM_ROL, usuario.getRol())
                .claim(CLAIM_VERSION, usuario.getTokenVersion())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(vence))
                .signWith(clave)
                .compact();
    }

    /** Devuelve los claims o null si el token es invalido, alterado o vencido. */
    public Claims leer(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(emisor)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException invalido) {
            return null;
        }
    }

    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }
}
