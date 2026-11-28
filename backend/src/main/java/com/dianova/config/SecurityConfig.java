package com.dianova.config;

import com.dianova.security.JwtAuthenticationFilter;
import com.dianova.security.RespuestasSeguridad;
import com.dianova.security.UsuarioDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Seguridad de la API: sin estado (JWT), contrasenas con BCrypt y
 * restriccion de endpoints por rol.
 *
 * Los tres niveles de acceso:
 *   ADMIN      -> todo, incluida la gestion de usuarios.
 *   DOCENTE    -> sus materias y tareas; puede CONSULTAR el listado de
 *                 usuarios y el catalogo de roles, pero no modificarlos.
 *   ESTUDIANTE -> unicamente sus propias materias, tareas y calendario.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFiltro;
    private final RespuestasSeguridad respuestas;
    private final DianovaProperties propiedades;

    public SecurityConfig(JwtAuthenticationFilter jwtFiltro,
                          RespuestasSeguridad respuestas,
                          DianovaProperties propiedades) {
        this.jwtFiltro = jwtFiltro;
        this.respuestas = respuestas;
        this.propiedades = propiedades;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Coste 10: el mismo con el que se generaron los hashes del seed.
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public AuthenticationManager authenticationManager(UsuarioDetailsService detalles,
                                                       PasswordEncoder encoder) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();
        proveedor.setUserDetailsService(detalles);
        proveedor.setPasswordEncoder(encoder);
        // Para distinguir 401 "credenciales" de 401 "cuenta desactivada":
        proveedor.setHideUserNotFoundExceptions(true);
        return new org.springframework.security.authentication.ProviderManager(proveedor);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(propiedades.getCors().getOrigenes());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", config);
        return fuente;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(respuestas)
                        .accessDeniedHandler(respuestas))
                .authorizeHttpRequests(auth -> auth
                        // --- publico ---
                        .requestMatchers(
                                "/auth/login",
                                "/auth/registro",
                                "/auth/verificar",
                                "/auth/recuperar",
                                "/auth/restablecer",
                                "/salud").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // --- gestion de usuarios: leer ADMIN y DOCENTE, escribir solo ADMIN ---
                        .requestMatchers(HttpMethod.GET, "/usuarios", "/usuarios/**")
                            .hasAnyRole("ADMIN", "DOCENTE")
                        .requestMatchers(HttpMethod.GET, "/roles").hasAnyRole("ADMIN", "DOCENTE")
                        .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")
                        .requestMatchers("/roles", "/roles/**").hasRole("ADMIN")

                        // --- todo lo demas requiere sesion ---
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
