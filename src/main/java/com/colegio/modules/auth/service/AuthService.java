package com.colegio.modules.auth.service;

import com.colegio.modules.auth.dto.LoginRequest;
import com.colegio.modules.auth.dto.LoginResponse;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import com.colegio.shared.exception.ReglaNegocioException;
import com.colegio.shared.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "El usuario está inactivo");
        }
        return new LoginResponse(
                jwtService.generar(usuario),
                "Bearer",
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getRol().getNombreRol(),
                jwtService.expiracionMs()
        );
    }
}
