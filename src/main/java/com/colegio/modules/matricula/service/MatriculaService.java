package com.colegio.modules.matricula.service;

import com.colegio.modules.alumno.entity.Alumno;
import com.colegio.modules.alumno.repository.AlumnoRepository;
import com.colegio.modules.matricula.dto.MatriculaRequest;
import com.colegio.modules.matricula.dto.MatriculaResponse;
import com.colegio.modules.matricula.dto.MatriculaUpdateRequest;
import com.colegio.modules.matricula.entity.Matricula;
import com.colegio.modules.matricula.repository.MatriculaRepository;
import com.colegio.modules.seccion.entity.Seccion;
import com.colegio.modules.seccion.repository.SeccionRepository;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.shared.exception.ReglaNegocioException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlumnoRepository alumnoRepository;
    private final SeccionRepository seccionRepository;

    @Transactional
    public MatriculaResponse crear(MatriculaRequest request) {
        Alumno alumno = buscarAlumnoActivo(request.idAlumno());
        Seccion seccion = buscarSeccionActiva(request.idSeccion());
        exigirSinOtraSeccionEnElPeriodo(alumno, seccion);
        Optional<Matricula> existente = matriculaRepository
                .findByAlumno_IdAlumnoAndSeccion_IdSeccion(alumno.getIdAlumno(), seccion.getIdSeccion());

        if (existente.isPresent()) {
            Matricula matricula = existente.get();
            if (Boolean.TRUE.equals(matricula.getEstado())) {
                throw new ReglaNegocioException(HttpStatus.CONFLICT, "El alumno ya está matriculado en esa sección");
            }
            asegurarCupo(seccion);
            matricula.setEstado(true);
            matricula.setFechaMatricula(LocalDate.now());
            return aRespuesta(matriculaRepository.save(matricula));
        }

        asegurarCupo(seccion);
        Matricula matricula = new Matricula();
        matricula.setAlumno(alumno);
        matricula.setSeccion(seccion);
        matricula.setFechaMatricula(LocalDate.now());
        matricula.setEstado(true);
        return aRespuesta(matriculaRepository.save(matricula));
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listar() {
        return matriculaRepository.findAllByOrderByIdMatriculaAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public MatriculaResponse obtener(Integer idMatricula) {
        return aRespuesta(buscar(idMatricula));
    }

    @Transactional
    public MatriculaResponse actualizar(Integer idMatricula, MatriculaUpdateRequest request) {
        Matricula matricula = buscar(idMatricula);
        if (Boolean.TRUE.equals(request.estado()) && !Boolean.TRUE.equals(matricula.getEstado())) {
            exigirSinOtraSeccionEnElPeriodo(matricula.getAlumno(), matricula.getSeccion());
            asegurarCupo(matricula.getSeccion());
        }
        matricula.setEstado(request.estado());
        return aRespuesta(matriculaRepository.save(matricula));
    }

    @Transactional
    public void desactivar(Integer idMatricula) {
        Matricula matricula = buscar(idMatricula);
        matricula.setEstado(false);
        matriculaRepository.save(matricula);
    }

    private void exigirSinOtraSeccionEnElPeriodo(Alumno alumno, Seccion seccion) {
        boolean ocupado = matriculaRepository.existsByAlumno_IdAlumnoAndSeccion_PeriodoAcademicoAndEstadoAndSeccion_IdSeccionNot(
                alumno.getIdAlumno(), seccion.getPeriodoAcademico(), true, seccion.getIdSeccion());
        if (ocupado) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "El alumno ya está matriculado en otra sección del periodo " + seccion.getPeriodoAcademico());
        }
    }

    private void asegurarCupo(Seccion seccion) {
        long ocupados = matriculaRepository.countBySeccion_IdSeccionAndEstado(seccion.getIdSeccion(), true);
        if (ocupados >= seccion.getCapacidadMaxima()) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "La sección alcanzó su capacidad máxima");
        }
    }

    private Matricula buscar(Integer idMatricula) {
        return matriculaRepository.findByIdMatricula(idMatricula)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Matrícula no encontrada"));
    }

    private Alumno buscarAlumnoActivo(Integer idAlumno) {
        Alumno alumno = alumnoRepository.findByIdAlumno(idAlumno)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Alumno no encontrado"));
        Usuario usuario = alumno.getUsuario();
        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El alumno está inactivo");
        }
        return alumno;
    }

    private Seccion buscarSeccionActiva(Integer idSeccion) {
        Seccion seccion = seccionRepository.findByIdSeccion(idSeccion)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Sección no encontrada"));
        if (!Boolean.TRUE.equals(seccion.getEstado())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "La sección está inactiva");
        }
        return seccion;
    }

    private MatriculaResponse aRespuesta(Matricula matricula) {
        Alumno alumno = matricula.getAlumno();
        Usuario usuario = alumno.getUsuario();
        Seccion seccion = matricula.getSeccion();
        return new MatriculaResponse(
                matricula.getIdMatricula(),
                alumno.getIdAlumno(),
                alumno.getCodigo(),
                usuario.getDni(),
                usuario.getNombre(),
                usuario.getApellido(),
                seccion.getIdSeccion(),
                seccion.getNombreSeccion(),
                seccion.getPeriodoAcademico(),
                matricula.getFechaMatricula(),
                matricula.getEstado()
        );
    }
}
