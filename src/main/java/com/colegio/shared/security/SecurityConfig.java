package com.colegio.shared.security;

import com.colegio.shared.exception.ErrorResponse;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsAngular()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .anonymous(AbstractHttpConfigurer::disable)
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((request, response, ex) ->
                                escribir(response, HttpStatus.UNAUTHORIZED, "Sesión no válida"))
                        .accessDeniedHandler((request, response, ex) ->
                                escribir(response, HttpStatus.FORBIDDEN, "No tienes permiso para esta operación")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/alumnos/**").hasAnyRole("ADMIN", "DOCENTE")
                        .requestMatchers("/api/usuarios/**", "/api/alumnos/**", "/api/docentes/**",
                                "/api/secciones/**", "/api/matriculas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/asignaciones/**").hasAnyRole("ADMIN", "DOCENTE")
                        .requestMatchers("/api/asignaciones/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/cursos/**").hasAnyRole("ADMIN", "DOCENTE", "ALUMNO")
                        .requestMatchers("/api/cursos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/calificaciones/**").hasAnyRole("ADMIN", "DOCENTE", "ALUMNO")
                        .requestMatchers(HttpMethod.POST, "/api/calificaciones/**").hasRole("DOCENTE")
                        .requestMatchers(HttpMethod.PUT, "/api/calificaciones/**").hasRole("DOCENTE")
                        .requestMatchers(HttpMethod.DELETE, "/api/calificaciones/**").hasRole("DOCENTE")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registro = new FilterRegistrationBean<>(filter);
        registro.setEnabled(false);
        return registro;
    }

    private CorsConfigurationSource corsAngular() {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(List.of("http://localhost:4200", "http://127.0.0.1:4200"));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("*"));
        return request -> configuracion;
    }

    private void escribir(HttpServletResponse response, HttpStatus estado, String mensaje) throws IOException {
        response.setStatus(estado.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), new ErrorResponse(estado.value(), mensaje, null));
    }
}
