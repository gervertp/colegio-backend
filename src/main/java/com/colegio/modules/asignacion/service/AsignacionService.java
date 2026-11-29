package com.colegio.modules.asignacion.service;

import com.colegio.modules.asignacion.dto.AsignacionRequest;
import com.colegio.modules.asignacion.dto.AsignacionResponse;
import com.colegio.modules.asignacion.dto.AsignacionUpdateRequest;
import com.colegio.modules.asignacion.entity.Asignacion;
import com.colegio.modules.asignacion.repository.AsignacionRepository;
import com.colegio.modules.curso.entity.Curso;
import com.colegio.modules.curso.repository.CursoRepository;
import com.colegio.modules.docente.entity.Docente;
import com.colegio.modules.docente.repository.DocenteRepository;
import com.colegio.modules.seccion.entity.Seccion;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.shared.exception.ReglaNegocioException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AsignacionService {

    private final AsignacionRepository asignacionRepository;
    private final DocenteRepository docenteRepository;
    private final CursoRepository cursoRepository;

    @Transactional
    public AsignacionResponse crear(AsignacionRequest request) {
        Docente docente = buscarDocenteActivo(request.idDocente());
        Curso curso = buscarCursoActivo(request.idCurso());
        Optional<Asignacion> existente = asignacionRepository
                .findByDocente_IdDocenteAndCurso_IdCurso(docente.getIdDocente(), curso.getIdCurso());

        if (existente.isPresent()) {
            Asignacion asignacion = existente.get();
            if (Boolean.TRUE.equals(asignacion.getEstado())) {
                throw new ReglaNegocioException(HttpStatus.CONFLICT, "Ese docente ya está asignado a ese curso");
            }
            asignacion.setEstado(true);
            asignacion.setFechaAsignacion(LocalDateTime.now());
            return aRespuesta(asignacionRepository.save(asignacion));
        }

        Asignacion asignacion = new Asignacion();
        asignacion.setDocente(docente);
        asignacion.setCurso(curso);
        asignacion.setEstado(true);
        asignacion.setFechaAsignacion(LocalDateTime.now());
        return aRespuesta(asignacionRepository.save(asignacion));
    }

    @Transactional(readOnly = true)
    public List<AsignacionResponse> listar() {
        return asignacionRepository.findAllByOrderByIdAsignacionAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public AsignacionResponse obtener(Integer idAsignacion) {
        return aRespuesta(buscar(idAsignacion));
    }

    @Transactional
    public AsignacionResponse actualizar(Integer idAsignacion, AsignacionUpdateRequest request) {
        Asignacion asignacion = buscar(idAsignacion);
        if (Boolean.TRUE.equals(request.estado()) && !Boolean.TRUE.equals(asignacion.getEstado())) {
            buscarCursoActivo(asignacion.getCurso().getIdCurso());
            buscarDocenteActivo(asignacion.getDocente().getIdDocente());
        }
        asignacion.setEstado(request.estado());
        return aRespuesta(asignacionRepository.save(asignacion));
    }

    @Transactional
    public void desactivar(Integer idAsignacion) {
        Asignacion asignacion = buscar(idAsignacion);
        asignacion.setEstado(false);
        asignacionRepository.save(asignacion);
    }

    private Asignacion buscar(Integer idAsignacion) {
        return asignacionRepository.findByIdAsignacion(idAsignacion)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Asignación no encontrada"));
    }

    private Docente buscarDocenteActivo(Integer idDocente) {
        Docente docente = docenteRepository.findByIdDocente(idDocente)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Docente no encontrado"));
        if (!Boolean.TRUE.equals(docente.getUsuario().getEstado())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El docente está inactivo");
        }
        return docente;
    }

    private Curso buscarCursoActivo(Integer idCurso) {
        Curso curso = cursoRepository.findByIdCurso(idCurso)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Curso no encontrado"));
        if (!Boolean.TRUE.equals(curso.getEstado())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El curso está inactivo");
        }
        return curso;
    }

    private AsignacionResponse aRespuesta(Asignacion asignacion) {
        Docente docente = asignacion.getDocente();
        Usuario usuario = docente.getUsuario();
        Curso curso = asignacion.getCurso();
        Seccion seccion = curso.getSeccion();
        return new AsignacionResponse(
                asignacion.getIdAsignacion(),
                docente.getIdDocente(),
                docente.getCodigo(),
                usuario.getDni(),
                usuario.getNombre(),
                usuario.getApellido(),
                curso.getIdCurso(),
                curso.getNombre(),
                seccion.getIdSeccion(),
                seccion.getNombreSeccion(),
                asignacion.getEstado(),
                asignacion.getFechaAsignacion()
        );
    }
}
