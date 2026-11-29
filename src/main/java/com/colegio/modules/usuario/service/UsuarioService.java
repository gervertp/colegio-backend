package com.colegio.modules.usuario.service;

import com.colegio.modules.usuario.dto.UsuarioRequest;
import com.colegio.modules.usuario.dto.UsuarioResponse;
import com.colegio.modules.usuario.dto.UsuarioUpdateRequest;
import com.colegio.modules.usuario.entity.Rol;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.modules.usuario.repository.RolRepository;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import com.colegio.shared.exception.ReglaNegocioException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final com.colegio.modules.alumno.repository.AlumnoRepository alumnoRepository;
    private final com.colegio.modules.docente.repository.DocenteRepository docenteRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String dni = request.dni().trim();
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByDni(dni)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "El DNI ya está registrado");
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setDni(dni);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setEstado(true);
        usuario.setRol(buscarRol(request.nombreRol()));
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByIdUsuarioAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Integer idUsuario) {
        return aRespuesta(buscarUsuario(idUsuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Integer idUsuario, UsuarioUpdateRequest request) {
        Usuario usuario = buscarUsuario(idUsuario);
        String dni = request.dni().trim();
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByDniAndIdUsuarioNot(dni, idUsuario)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "El DNI ya está registrado");
        }
        if (usuarioRepository.existsByEmailAndIdUsuarioNot(email, idUsuario)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        usuario.setDni(dni);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        Rol nuevoRol = buscarRol(request.nombreRol());
        if ((alumnoRepository.existsByUsuario_IdUsuario(idUsuario) && !"ALUMNO".equals(nuevoRol.getNombreRol()))
                || (docenteRepository.existsByUsuario_IdUsuario(idUsuario) && !"DOCENTE".equals(nuevoRol.getNombreRol()))) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "No puedes cambiar el rol de una cuenta con ficha de alumno o docente");
        }
        usuario.setEstado(request.estado());
        usuario.setRol(nuevoRol);
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Transactional
    public void desactivar(Integer idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);
        usuario.setEstado(false);
        usuarioRepository.save(usuario);
    }

    private Usuario buscarUsuario(Integer idUsuario) {
        return usuarioRepository.findByIdUsuario(idUsuario)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Rol buscarRol(String nombreRol) {
        return rolRepository.findByNombreRol(nombreRol.trim().toUpperCase())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El rol no existe"));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    private UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getDni(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getEstado(),
                usuario.getFechaCreacion(),
                usuario.getRol().getNombreRol()
        );
    }
}
