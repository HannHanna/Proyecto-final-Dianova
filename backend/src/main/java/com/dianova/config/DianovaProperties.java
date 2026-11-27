package com.dianova.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuracion propia de Dianova, leida del prefijo "dianova" en
 * application.properties. Nada de valores sensibles en el codigo.
 */
@ConfigurationProperties(prefix = "dianova")
public class DianovaProperties {

    private Jwt jwt = new Jwt();
    private Auth auth = new Auth();
    private Cors cors = new Cors();

    public Jwt getJwt() { return jwt; }
    public void setJwt(Jwt jwt) { this.jwt = jwt; }
    public Auth getAuth() { return auth; }
    public void setAuth(Auth auth) { this.auth = auth; }
    public Cors getCors() { return cors; }
    public void setCors(Cors cors) { this.cors = cors; }

    public static class Jwt {
        private String secreto;
        private long expiracionMinutos = 120;
        private String emisor = "dianova";

        public String getSecreto() { return secreto; }
        public void setSecreto(String secreto) { this.secreto = secreto; }
        public long getExpiracionMinutos() { return expiracionMinutos; }
        public void setExpiracionMinutos(long expiracionMinutos) { this.expiracionMinutos = expiracionMinutos; }
        public String getEmisor() { return emisor; }
        public void setEmisor(String emisor) { this.emisor = emisor; }
    }

    public static class Auth {
        private long minutosTokenRecuperacion = 30;
        private boolean exponerTokenRecuperacion = false;

        public long getMinutosTokenRecuperacion() { return minutosTokenRecuperacion; }
        public void setMinutosTokenRecuperacion(long minutosTokenRecuperacion) { this.minutosTokenRecuperacion = minutosTokenRecuperacion; }
        public boolean isExponerTokenRecuperacion() { return exponerTokenRecuperacion; }
        public void setExponerTokenRecuperacion(boolean exponerTokenRecuperacion) { this.exponerTokenRecuperacion = exponerTokenRecuperacion; }
    }

    public static class Cors {
        private List<String> origenes = List.of("http://localhost:5173");

        public List<String> getOrigenes() { return origenes; }
        public void setOrigenes(List<String> origenes) { this.origenes = origenes; }
    }
}
