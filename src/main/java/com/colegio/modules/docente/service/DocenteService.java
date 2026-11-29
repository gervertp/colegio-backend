package com.colegio.modules.docente.service;

import com.colegio.modules.alumno.repository.AlumnoRepository;
import com.colegio.modules.docente.dto.DocenteRequest;
import com.colegio.modules.docente.dto.DocenteRegistroRequest;
import com.colegio.modules.docente.dto.DocenteEdicionRequest;
import com.colegio.modules.usuario.dto.UsuarioRequest;
import com.colegio.modules.usuario.dto.UsuarioUpdateRequest;
import com.colegio.modules.usuario.service.UsuarioService;
import com.colegio.modules.docente.dto.DocenteResponse;
import com.colegio.modules.docente.dto.DocenteUpdateRequest;
import com.colegio.modules.docente.entity.Docente;
import com.colegio.modules.docente.repository.DocenteRepository;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import com.colegio.shared.exception.ReglaNegocioException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DocenteService {

    private static final String ROL_DOCENTE = "DOCENTE";

    private final DocenteRepository docenteRepository;
    private final AlumnoRepository alumnoRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    @Transactional
    public DocenteResponse registrar(DocenteRegistroRequest request) {
        var datos = request.usuario();
        var cuenta = usuarioService.crear(new UsuarioRequest(datos.dni(), datos.nombre(), datos.apellido(),
                datos.email(), datos.password(), "DOCENTE"));
        var ficha = request.ficha();
        return crear(new DocenteRequest(cuenta.idUsuario(), ficha.especialidad(), ficha.gradoAcademico(), ficha.telefono()));
    }

    @Transactional
    public DocenteResponse editarCompleto(Integer id, DocenteEdicionRequest request) {
        Usuario cuenta = buscarDocente(id).getUsuario();
        var datos = request.usuario();
        usuarioService.actualizar(cuenta.getIdUsuario(), new UsuarioUpdateRequest(datos.dni(), datos.nombre(),
                datos.apellido(), datos.email(), datos.password(), "DOCENTE", cuenta.getEstado()));
        return actualizar(id, request.ficha());
    }

    @Transactional
    public DocenteResponse crear(DocenteRequest request) {
        Usuario usuario = buscarUsuarioDocente(request.idUsuario());
        if (docenteRepository.existsByUsuario_IdUsuario(usuario.getIdUsuario())) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "Ese usuario ya tiene una ficha de docente");
        }
        if (alumnoRepository.existsByUsuario_IdUsuario(usuario.getIdUsuario())) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "Ese usuario ya tiene una ficha de alumno");
        }

        Docente docente = new Docente();
        docente.setUsuario(usuario);
        docente.setCodigo("T" + UUID.randomUUID().toString().substring(0, 8));
        docente.setEspecialidad(textoONulo(request.especialidad()));
        docente.setGradoAcademico(textoONulo(request.gradoAcademico()));
        docente.setTelefono(textoONulo(request.telefono()));
        Docente guardado = docenteRepository.saveAndFlush(docente);
        guardado.setCodigo(String.format("D-%04d", guardado.getIdDocente()));
        return aRespuesta(docenteRepository.save(guardado));
    }

    @Transactional(readOnly = true)
    public List<DocenteResponse> listar() {
        return docenteRepository.findAllByOrderByIdDocenteAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocenteResponse obtener(Integer idDocente) {
        return aRespuesta(buscarDocente(idDocente));
    }

    @Transactional
    public DocenteResponse actualizar(Integer idDocente, DocenteUpdateRequest request) {
        Docente docente = buscarDocente(idDocente);
        docente.setEspecialidad(textoONulo(request.especialidad()));
        docente.setGradoAcademico(textoONulo(request.gradoAcademico()));
        docente.setTelefono(textoONulo(request.telefono()));
        return aRespuesta(docenteRepository.save(docente));
    }

    @Transactional
    public void desactivar(Integer idDocente) {
        Docente docente = buscarDocente(idDocente);
        Usuario usuario = docente.getUsuario();
        usuario.setEstado(false);
        usuarioRepository.save(usuario);
    }

    private Docente buscarDocente(Integer idDocente) {
        return docenteRepository.findByIdDocente(idDocente)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Docente no encontrado"));
    }

    private Usuario buscarUsuarioDocente(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findByIdUsuario(idUsuario)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (!ROL_DOCENTE.equals(usuario.getRol().getNombreRol())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El usuario debe tener el rol DOCENTE");
        }
        return usuario;
    }

    private String textoONulo(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private DocenteResponse aRespuesta(Docente docente) {
        Usuario usuario = docente.getUsuario();
        return new DocenteResponse(
                docente.getIdDocente(),
                usuario.getIdUsuario(),
                docente.getCodigo(),
                usuario.getDni(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getEstado(),
                docente.getEspecialidad(),
                docente.getGradoAcademico(),
                docente.getTelefono()
        );
    }
}
