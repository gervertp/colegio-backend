package com.colegio.shared.security;

import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import com.colegio.shared.exception.ErrorResponse;
import tools.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        String encabezado = request.getHeader("Authorization");
        if (encabezado == null || !encabezado.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = encabezado.substring(7);
        try {
            String email = jwtService.leer(token).getSubject();
            Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
            if (usuario == null || !Boolean.TRUE.equals(usuario.getEstado())) {
                escribir(response, HttpStatus.UNAUTHORIZED, "Sesión no válida");
                return;
            }
            var autenticacion = new UsernamePasswordAuthenticationToken(
                    usuario.getEmail(),
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombreRol())));
            SecurityContextHolder.getContext().setAuthentication(autenticacion);
            filterChain.doFilter(request, response);
        } catch (ExpiredJwtException ex) {
            SecurityContextHolder.clearContext();
            escribir(response, HttpStatus.UNAUTHORIZED, "El token expiró");
        } catch (JwtException | IllegalArgumentException ex) {
            SecurityContextHolder.clearContext();
            escribir(response, HttpStatus.UNAUTHORIZED, "Token inválido");
        }
    }

    private void escribir(HttpServletResponse response, HttpStatus estado, String mensaje) throws IOException {
        response.setStatus(estado.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), new ErrorResponse(estado.value(), mensaje, null));
    }
}
