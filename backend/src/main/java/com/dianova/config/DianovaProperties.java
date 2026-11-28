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
        private boolean exponerTokenVerificacion = false;

        public long getMinutosTokenRecuperacion() { return minutosTokenRecuperacion; }
        public void setMinutosTokenRecuperacion(long minutosTokenRecuperacion) { this.minutosTokenRecuperacion = minutosTokenRecuperacion; }
        public boolean isExponerTokenRecuperacion() { return exponerTokenRecuperacion; }
        public void setExponerTokenRecuperacion(boolean exponerTokenRecuperacion) { this.exponerTokenRecuperacion = exponerTokenRecuperacion; }
        public boolean isExponerTokenVerificacion() { return exponerTokenVerificacion; }
        public void setExponerTokenVerificacion(boolean exponerTokenVerificacion) { this.exponerTokenVerificacion = exponerTokenVerificacion; }
    }

    public static class Cors {
        private List<String> origenes = List.of("http://localhost:5173");

        public List<String> getOrigenes() { return origenes; }
        public void setOrigenes(List<String> origenes) { this.origenes = origenes; }
    }

    private Notificaciones notificaciones = new Notificaciones();

    public Notificaciones getNotificaciones() { return notificaciones; }
    public void setNotificaciones(Notificaciones notificaciones) { this.notificaciones = notificaciones; }

    /**
     * Correo (Postfix del VPS via JavaMailSender) y SMS (Brevo).
     * Cada canal se puede apagar: apagado, el mensaje se registra en la
     * tabla notificaciones como SIMULADO y no sale. Asi se desarrolla en
     * local sin credenciales y en el VPS se encienden.
     */
    public static class Notificaciones {
        /** URL publica del frontend, para armar el enlace de recuperacion. */
        private String frontendUrl = "http://localhost:5173";
        private Correo correo = new Correo();
        private Brevo brevo = new Brevo();

        public String getFrontendUrl() { return frontendUrl; }
        public void setFrontendUrl(String frontendUrl) { this.frontendUrl = frontendUrl; }
        public Correo getCorreo() { return correo; }
        public void setCorreo(Correo correo) { this.correo = correo; }
        public Brevo getBrevo() { return brevo; }
        public void setBrevo(Brevo brevo) { this.brevo = brevo; }
    }

    public static class Correo {
        private boolean habilitado = false;
        private String remitente = "no-reply@localhost";
        private String nombreRemitente = "Dianova";

        public boolean isHabilitado() { return habilitado; }
        public void setHabilitado(boolean habilitado) { this.habilitado = habilitado; }
        public String getRemitente() { return remitente; }
        public void setRemitente(String remitente) { this.remitente = remitente; }
        public String getNombreRemitente() { return nombreRemitente; }
        public void setNombreRemitente(String nombreRemitente) { this.nombreRemitente = nombreRemitente; }
    }

    /** SMS transaccional con Brevo (contrasena olvidada). */
    public static class Brevo {
        private boolean habilitado = false;
        /** Llave de API: Brevo -> SMTP & API -> API Keys. */
        private String apiKey;
        /** Remitente que ve el usuario: hasta 11 caracteres alfanumericos. */
        private String remitente = "Dianova";
        private String urlApi = "https://api.brevo.com/v3";

        public boolean isHabilitado() { return habilitado; }
        public void setHabilitado(boolean habilitado) { this.habilitado = habilitado; }
        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public String getRemitente() { return remitente; }
        public void setRemitente(String remitente) { this.remitente = remitente; }
        public String getUrlApi() { return urlApi; }
        public void setUrlApi(String urlApi) { this.urlApi = urlApi; }
    }
}
