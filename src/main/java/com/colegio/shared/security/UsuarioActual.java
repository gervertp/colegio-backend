package com.colegio.shared.security;

import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import com.colegio.shared.exception.ReglaNegocioException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioActual {

    private final UsuarioRepository usuarioRepository;

    public Optional<Usuario> actual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated() || autenticacion.getName() == null
                || "anonymousUser".equals(autenticacion.getName())) {
            return Optional.empty();
        }
        return usuarioRepository.findByEmail(autenticacion.getName());
    }

    public Usuario requerir() {
        return actual().orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "Sesión no válida"));
    }
}
