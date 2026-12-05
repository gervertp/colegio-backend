package com.colegio.modules.matricula.repository;

import com.colegio.modules.matricula.entity.Matricula;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatriculaRepository extends JpaRepository<Matricula, Integer> {

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "seccion"})
    Optional<Matricula> findByIdMatricula(Integer idMatricula);

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "seccion"})
    List<Matricula> findAllByOrderByIdMatriculaAsc();

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "seccion"})
    Optional<Matricula> findByAlumno_IdAlumnoAndSeccion_IdSeccion(Integer idAlumno, Integer idSeccion);

    long countBySeccion_IdSeccionAndEstado(Integer idSeccion, Boolean estado);

    boolean existsByAlumno_IdAlumnoAndSeccion_IdSeccionAndEstado(Integer idAlumno, Integer idSeccion, Boolean estado);

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "seccion"})
    List<Matricula> findByAlumno_IdAlumnoAndEstado(Integer idAlumno, Boolean estado);

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "seccion"})
    List<Matricula> findBySeccion_IdSeccionAndEstado(Integer idSeccion, Boolean estado);

    boolean existsByAlumno_IdAlumnoAndSeccion_PeriodoAcademicoAndEstadoAndSeccion_IdSeccionNot(
            Integer idAlumno, String periodoAcademico, Boolean estado, Integer idSeccion);
}
