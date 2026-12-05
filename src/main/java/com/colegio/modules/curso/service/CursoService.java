package com.colegio.modules.curso.service;

import com.colegio.modules.alumno.entity.Alumno;
import com.colegio.modules.alumno.repository.AlumnoRepository;
import com.colegio.modules.asignacion.entity.Asignacion;
import com.colegio.modules.asignacion.repository.AsignacionRepository;
import com.colegio.modules.curso.dto.CursoRequest;
import com.colegio.modules.curso.dto.CursoResponse;
import com.colegio.modules.curso.dto.CursoUpdateRequest;
import com.colegio.modules.curso.entity.Curso;
import com.colegio.modules.curso.repository.CursoRepository;
import com.colegio.modules.docente.entity.Docente;
import com.colegio.modules.docente.repository.DocenteRepository;
import com.colegio.modules.matricula.entity.Matricula;
import com.colegio.modules.matricula.repository.MatriculaRepository;
import com.colegio.modules.seccion.entity.Seccion;
import com.colegio.modules.seccion.repository.SeccionRepository;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.shared.exception.ReglaNegocioException;
import com.colegio.shared.security.UsuarioActual;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;
    private final SeccionRepository seccionRepository;
    private final UsuarioActual usuarioActual;
    private final DocenteRepository docenteRepository;
    private final AlumnoRepository alumnoRepository;
    private final AsignacionRepository asignacionRepository;
    private final MatriculaRepository matriculaRepository;

    @Transactional
    public CursoResponse crear(CursoRequest request) {
        exigirNombreLibre(request.idSeccion(), request.nombre(), null);
        Curso curso = new Curso();
        curso.setSeccion(buscarSeccionActiva(request.idSeccion()));
        curso.setNombre(request.nombre().trim());
        curso.setDescripcion(textoONulo(request.descripcion()));
        curso.setEstado(true);
        return aRespuesta(cursoRepository.save(curso));
    }

    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        return usuarioActual.actual()
                .map(this::listarPara)
                .orElseGet(() -> todos().stream().map(this::aRespuesta).toList());
    }

    @Transactional(readOnly = true)
    public CursoResponse obtener(Integer idCurso) {
        Curso curso = buscar(idCurso);
        usuarioActual.actual().ifPresent(usuario -> exigirPuedeVer(usuario, curso));
        return aRespuesta(curso);
    }

    @Transactional
    public CursoResponse actualizar(Integer idCurso, CursoUpdateRequest request) {
        Curso curso = buscar(idCurso);
        if (Boolean.TRUE.equals(request.estado())) {
            exigirNombreLibre(request.idSeccion(), request.nombre(), idCurso);
        }
        curso.setSeccion(buscarSeccionActiva(request.idSeccion()));
        curso.setNombre(request.nombre().trim());
        curso.setDescripcion(textoONulo(request.descripcion()));
        curso.setEstado(request.estado());
        return aRespuesta(cursoRepository.save(curso));
    }

    @Transactional
    public void desactivar(Integer idCurso) {
        Curso curso = buscar(idCurso);
        curso.setEstado(false);
        cursoRepository.save(curso);
    }

    private List<CursoResponse> listarPara(Usuario usuario) {
        return switch (usuario.getRol().getNombreRol()) {
            case "DOCENTE" -> cursosDelDocente(usuario).stream().map(this::aRespuesta).toList();
            case "ALUMNO" -> cursosDelAlumno(usuario).stream().map(this::aRespuesta).toList();
            default -> todos().stream().map(this::aRespuesta).toList();
        };
    }

    private List<Curso> todos() {
        return cursoRepository.findAllByOrderByIdCursoAsc();
    }

    private List<Curso> cursosDelDocente(Usuario usuario) {
        Docente docente = docenteRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación"));
        return asignacionRepository.findByDocente_IdDocenteAndEstado(docente.getIdDocente(), true).stream()
                .map(Asignacion::getCurso)
                .toList();
    }

    private List<Curso> cursosDelAlumno(Usuario usuario) {
        Alumno alumno = alumnoRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación"));
        return matriculaRepository.findByAlumno_IdAlumnoAndEstado(alumno.getIdAlumno(), true).stream()
                .map(Matricula::getSeccion)
                .flatMap(seccion -> cursoRepository.findBySeccion_IdSeccionOrderByIdCursoAsc(seccion.getIdSeccion()).stream())
                .toList();
    }

    private void exigirPuedeVer(Usuario usuario, Curso curso) {
        boolean permitido = switch (usuario.getRol().getNombreRol()) {
            case "ADMIN" -> true;
            case "DOCENTE" -> cursosDelDocente(usuario).stream()
                    .anyMatch(propio -> propio.getIdCurso().equals(curso.getIdCurso()));
            case "ALUMNO" -> cursosDelAlumno(usuario).stream()
                    .anyMatch(propio -> propio.getIdCurso().equals(curso.getIdCurso()));
            default -> false;
        };
        if (!permitido) {
            throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
        }
    }

    private void exigirNombreLibre(Integer idSeccion, String nombre, Integer idActual) {
        String n = nombre.trim();
        boolean existe = idActual == null
                ? cursoRepository.existsBySeccion_IdSeccionAndNombreIgnoreCaseAndEstadoTrue(idSeccion, n)
                : cursoRepository.existsBySeccion_IdSeccionAndNombreIgnoreCaseAndEstadoTrueAndIdCursoNot(idSeccion, n, idActual);
        if (existe) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "Ya existe el curso " + n + " en esa sección");
        }
    }

    private Curso buscar(Integer idCurso) {
        return cursoRepository.findByIdCurso(idCurso)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Curso no encontrado"));
    }

    private Seccion buscarSeccionActiva(Integer idSeccion) {
        Seccion seccion = seccionRepository.findByIdSeccion(idSeccion)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Sección no encontrada"));
        if (!Boolean.TRUE.equals(seccion.getEstado())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "La sección está inactiva");
        }
        return seccion;
    }

    private String textoONulo(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private CursoResponse aRespuesta(Curso curso) {
        Seccion seccion = curso.getSeccion();
        String docentes = asignacionRepository.findByCurso_IdCursoAndEstado(curso.getIdCurso(), true).stream()
                .map(asignacion -> asignacion.getDocente().getUsuario().getNombre() + " "
                        + asignacion.getDocente().getUsuario().getApellido())
                .distinct()
                .collect(Collectors.joining(", "));
        return new CursoResponse(
                curso.getIdCurso(),
                seccion.getIdSeccion(),
                seccion.getNombreSeccion(),
                seccion.getPeriodoAcademico(),
                curso.getNombre(),
                curso.getDescripcion(),
                docentes,
                curso.getEstado(),
                curso.getFechaCreacion()
        );
    }
}
