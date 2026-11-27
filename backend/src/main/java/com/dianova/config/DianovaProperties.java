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

    private Notificaciones notificaciones = new Notificaciones();

    public Notificaciones getNotificaciones() { return notificaciones; }
    public void setNotificaciones(Notificaciones notificaciones) { this.notificaciones = notificaciones; }

    /**
     * Correo (Postfix del VPS via JavaMailSender), SMS y WhatsApp (Twilio).
     * Cada canal se puede apagar: apagado, el mensaje se registra en la
     * tabla notificaciones como SIMULADO y no sale. Asi se desarrolla en
     * local sin credenciales y en el VPS se encienden.
     */
    public static class Notificaciones {
        /** URL publica del frontend, para armar el enlace de recuperacion. */
        private String frontendUrl = "http://localhost:5173";
        private Correo correo = new Correo();
        private Twilio twilio = new Twilio();
        private Recordatorios recordatorios = new Recordatorios();

        public String getFrontendUrl() { return frontendUrl; }
        public void setFrontendUrl(String frontendUrl) { this.frontendUrl = frontendUrl; }
        public Correo getCorreo() { return correo; }
        public void setCorreo(Correo correo) { this.correo = correo; }
        public Twilio getTwilio() { return twilio; }
        public void setTwilio(Twilio twilio) { this.twilio = twilio; }
        public Recordatorios getRecordatorios() { return recordatorios; }
        public void setRecordatorios(Recordatorios recordatorios) { this.recordatorios = recordatorios; }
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

    public static class Twilio {
        private boolean habilitado = false;
        private String accountSid;
        private String authToken;
        /** Numero de Twilio para SMS, formato E.164: +1XXXXXXXXXX */
        private String numeroSms;
        /** Numero de WhatsApp de Twilio (sandbox: +14155238886), sin el prefijo whatsapp: */
        private String numeroWhatsapp;
        private String urlApi = "https://api.twilio.com/2010-04-01";

        public boolean isHabilitado() { return habilitado; }
        public void setHabilitado(boolean habilitado) { this.habilitado = habilitado; }
        public String getAccountSid() { return accountSid; }
        public void setAccountSid(String accountSid) { this.accountSid = accountSid; }
        public String getAuthToken() { return authToken; }
        public void setAuthToken(String authToken) { this.authToken = authToken; }
        public String getNumeroSms() { return numeroSms; }
        public void setNumeroSms(String numeroSms) { this.numeroSms = numeroSms; }
        public String getNumeroWhatsapp() { return numeroWhatsapp; }
        public void setNumeroWhatsapp(String numeroWhatsapp) { this.numeroWhatsapp = numeroWhatsapp; }
        public String getUrlApi() { return urlApi; }
        public void setUrlApi(String urlApi) { this.urlApi = urlApi; }
    }

    /** Recordatorio automatico diario de tareas que vencen en las proximas 24 h. */
    public static class Recordatorios {
        private boolean habilitado = false;

        public boolean isHabilitado() { return habilitado; }
        public void setHabilitado(boolean habilitado) { this.habilitado = habilitado; }
    }
}
