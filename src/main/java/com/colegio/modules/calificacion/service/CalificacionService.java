package com.colegio.modules.calificacion.service;

import com.colegio.modules.alumno.entity.Alumno;
import com.colegio.modules.alumno.repository.AlumnoRepository;
import com.colegio.modules.asignacion.repository.AsignacionRepository;
import com.colegio.modules.calificacion.dto.NotaRequest;
import com.colegio.modules.calificacion.dto.NotaResponse;
import com.colegio.modules.calificacion.dto.NotaUpdateRequest;
import com.colegio.modules.calificacion.dto.PromedioResponse;
import com.colegio.modules.calificacion.entity.Nota;
import com.colegio.modules.calificacion.repository.NotaRepository;
import com.colegio.modules.curso.entity.Curso;
import com.colegio.modules.curso.repository.CursoRepository;
import com.colegio.modules.docente.entity.Docente;
import com.colegio.modules.docente.repository.DocenteRepository;
import com.colegio.modules.matricula.repository.MatriculaRepository;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.shared.exception.ReglaNegocioException;
import com.colegio.shared.security.UsuarioActual;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CalificacionService {

    private static final int MAXIMO_NOTAS = 3;
    /** Peso fijo de cada calificación según su posición: la 1.ª y la 2.ª valen 20 % y la 3.ª, 60 %. */
    private static final List<BigDecimal> PONDERACIONES = List.of(
            new BigDecimal("20.00"), new BigDecimal("20.00"), new BigDecimal("60.00"));

    private final NotaRepository notaRepository;
    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final AsignacionRepository asignacionRepository;
    private final DocenteRepository docenteRepository;
    private final UsuarioActual usuarioActual;

    @Transactional
    public NotaResponse crear(NotaRequest request) {
        Curso curso = buscarCursoActivo(request.idCurso());
        Alumno alumno = buscarAlumno(request.idAlumno());
        Docente docente = docenteDeLaSesion();
        exigirDocenteAsignado(docente.getIdDocente(), curso.getIdCurso());
        exigirMatriculaActiva(alumno.getIdAlumno(), curso);
        long registradas = notaRepository.countByAlumno_IdAlumnoAndCurso_IdCurso(alumno.getIdAlumno(), curso.getIdCurso());
        if (registradas >= MAXIMO_NOTAS) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "El alumno ya tiene tres calificaciones en ese curso");
        }

        Nota nota = new Nota();
        nota.setCurso(curso);
        nota.setAlumno(alumno);
        nota.setNombreEvaluacion(request.nombreEvaluacion().trim());
        nota.setCalificacion(request.calificacion());
        nota.setPonderacion(PONDERACIONES.get((int) registradas));
        return aRespuesta(notaRepository.save(nota));
    }

    @Transactional(readOnly = true)
    public List<NotaResponse> listar(Integer idAlumno, Integer idCurso) {
        List<Nota> notas;
        if (idAlumno != null && idCurso != null) {
            notas = notaRepository.findByAlumno_IdAlumnoAndCurso_IdCursoOrderByIdNotaAsc(idAlumno, idCurso);
        } else if (idCurso != null) {
            notas = notaRepository.findByCurso_IdCursoOrderByIdNotaAsc(idCurso);
        } else {
            notas = notaRepository.findAllByOrderByIdNotaAsc();
        }
        if (idAlumno != null) {
            notas = notas.stream().filter(nota -> nota.getAlumno().getIdAlumno().equals(idAlumno)).toList();
        }
        Usuario usuario = usuarioActual.requerir();
        if ("DOCENTE".equals(usuario.getRol().getNombreRol())) {
            Docente docente = docenteDeLaSesion();
            if (idCurso != null) {
                exigirDocenteAsignado(docente.getIdDocente(), idCurso);
            }
            Set<Integer> cursosPermitidos = asignacionRepository
                    .findByDocente_IdDocenteAndEstado(docente.getIdDocente(), true).stream()
                    .map(asignacion -> asignacion.getCurso().getIdCurso())
                    .collect(Collectors.toSet());
            notas = notas.stream().filter(nota -> cursosPermitidos.contains(nota.getCurso().getIdCurso())).toList();
        } else if ("ALUMNO".equals(usuario.getRol().getNombreRol())) {
            Integer propio = alumnoDe(usuario).getIdAlumno();
            if (idAlumno != null && !propio.equals(idAlumno)) {
                throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
            }
            notas = notas.stream().filter(nota -> nota.getAlumno().getIdAlumno().equals(propio)).toList();
        } else if (!"ADMIN".equals(usuario.getRol().getNombreRol())) {
            throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
        }
        return notas.stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public NotaResponse obtener(Integer idNota) {
        Nota nota = buscar(idNota);
        usuarioActual.actual().ifPresent(usuario -> restringirConsulta(usuario, nota.getAlumno().getIdAlumno(), nota.getCurso().getIdCurso()));
        return aRespuesta(nota);
    }

    @Transactional
    public NotaResponse actualizar(Integer idNota, NotaUpdateRequest request) {
        Nota nota = buscar(idNota);
        Docente docente = docenteDeLaSesion();
        exigirDocenteAsignado(docente.getIdDocente(), nota.getCurso().getIdCurso());
        nota.setNombreEvaluacion(request.nombreEvaluacion().trim());
        nota.setCalificacion(request.calificacion());
        return aRespuesta(notaRepository.save(nota));
    }

    @Transactional
    public void eliminar(Integer idNota) {
        Nota nota = buscar(idNota);
        Docente docente = docenteDeLaSesion();
        exigirDocenteAsignado(docente.getIdDocente(), nota.getCurso().getIdCurso());
        Integer idAlumno = nota.getAlumno().getIdAlumno();
        Integer idCurso = nota.getCurso().getIdCurso();
        notaRepository.delete(nota);
        notaRepository.flush();
        reasignarPonderaciones(idAlumno, idCurso);
    }

    /** Tras borrar una nota, las restantes suben de posición y toman el peso que les corresponde. */
    private void reasignarPonderaciones(Integer idAlumno, Integer idCurso) {
        List<Nota> restantes = notaRepository.findByAlumno_IdAlumnoAndCurso_IdCursoOrderByIdNotaAsc(idAlumno, idCurso);
        for (int i = 0; i < restantes.size(); i++) {
            restantes.get(i).setPonderacion(PONDERACIONES.get(i));
        }
        notaRepository.saveAll(restantes);
    }

    @Transactional(readOnly = true)
    public PromedioResponse promedio(Integer idAlumno, Integer idCurso) {
        Curso curso = cursoRepository.findByIdCurso(idCurso)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Curso no encontrado"));
        if (alumnoRepository.findByIdAlumno(idAlumno).isEmpty()) {
            throw new ReglaNegocioException(HttpStatus.NOT_FOUND, "Alumno no encontrado");
        }
        usuarioActual.actual().ifPresent(usuario -> restringirConsulta(usuario, idAlumno, idCurso));
        exigirMatriculaActiva(idAlumno, curso);
        List<Nota> notas = notaRepository.findByAlumno_IdAlumnoAndCurso_IdCursoOrderByIdNotaAsc(idAlumno, idCurso);
        if (notas.isEmpty()) {
            return new PromedioResponse(idAlumno, idCurso, 0, null);
        }
        BigDecimal peso = notas.stream()
                .map(Nota::getPonderacion)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal acumulado = notas.stream()
                .map(nota -> nota.getCalificacion().multiply(nota.getPonderacion()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (peso.compareTo(BigDecimal.ZERO) == 0) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Las ponderaciones del curso suman cero");
        }
        BigDecimal promedio = acumulado.divide(peso, 2, RoundingMode.HALF_UP);
        return new PromedioResponse(idAlumno, idCurso, notas.size(), promedio);
    }

    private void restringirConsulta(Usuario usuario, Integer idAlumno, Integer idCurso) {
        switch (usuario.getRol().getNombreRol()) {
            case "ADMIN" -> {
            }
            case "DOCENTE" -> {
                if (idCurso == null) {
                    throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
                }
                Docente docente = docenteRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                        .orElseThrow(() -> new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación"));
                exigirDocenteAsignado(docente.getIdDocente(), idCurso);
            }
            case "ALUMNO" -> {
                Alumno propio = alumnoDe(usuario);
                if (idAlumno != null && !propio.getIdAlumno().equals(idAlumno)) {
                    throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
                }
            }
            default -> throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
        }
    }

    private Alumno alumnoDe(Usuario usuario) {
        return alumnoRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación"));
    }

    private Docente docenteDeLaSesion() {
        Usuario usuario = usuarioActual.requerir();
        if (!"DOCENTE".equals(usuario.getRol().getNombreRol())) {
            throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
        }
        return docenteRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación"));
    }

    private Nota buscar(Integer idNota) {
        return notaRepository.findByIdNota(idNota)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Calificación no encontrada"));
    }

    private Curso buscarCursoActivo(Integer idCurso) {
        // El bloqueo se mantiene hasta confirmar la transacción: el conteo y el alta son atómicos.
        Curso curso = cursoRepository.bloquearParaRegistrarNota(idCurso)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Curso no encontrado"));
        if (!Boolean.TRUE.equals(curso.getEstado())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El curso está inactivo");
        }
        return curso;
    }

    private Alumno buscarAlumno(Integer idAlumno) {
        Alumno alumno = alumnoRepository.findByIdAlumno(idAlumno)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Alumno no encontrado"));
        if (!Boolean.TRUE.equals(alumno.getUsuario().getEstado())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El alumno está inactivo");
        }
        return alumno;
    }

    private void exigirDocenteAsignado(Integer idDocente, Integer idCurso) {
        boolean asignado = asignacionRepository
                .existsByDocente_IdDocenteAndCurso_IdCursoAndEstado(idDocente, idCurso, true);
        if (!asignado) {
            throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "El docente no está asignado a ese curso");
        }
    }

    private void exigirMatriculaActiva(Integer idAlumno, Curso curso) {
        boolean matriculado = matriculaRepository.existsByAlumno_IdAlumnoAndSeccion_IdSeccionAndEstado(
                idAlumno, curso.getSeccion().getIdSeccion(), true);
        if (!matriculado) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El alumno no está matriculado en la sección del curso");
        }
    }

    private NotaResponse aRespuesta(Nota nota) {
        Alumno alumno = nota.getAlumno();
        Usuario usuario = alumno.getUsuario();
        Curso curso = nota.getCurso();
        return new NotaResponse(
                nota.getIdNota(),
                curso.getIdCurso(),
                curso.getNombre(),
                alumno.getIdAlumno(),
                alumno.getCodigo(),
                usuario.getDni(),
                usuario.getNombre(),
                usuario.getApellido(),
                nota.getNombreEvaluacion(),
                nota.getCalificacion(),
                nota.getPonderacion(),
                nota.getFechaRegistro()
        );
    }
}
