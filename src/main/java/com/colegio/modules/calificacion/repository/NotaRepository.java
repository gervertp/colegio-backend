package com.colegio.modules.calificacion.repository;

import com.colegio.modules.calificacion.entity.Nota;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotaRepository extends JpaRepository<Nota, Integer> {

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "curso", "curso.seccion"})
    Optional<Nota> findByIdNota(Integer idNota);

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "curso", "curso.seccion"})
    List<Nota> findAllByOrderByIdNotaAsc();

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "curso", "curso.seccion"})
    List<Nota> findByCurso_IdCursoOrderByIdNotaAsc(Integer idCurso);

    @EntityGraph(attributePaths = {"alumno", "alumno.usuario", "curso", "curso.seccion"})
    List<Nota> findByAlumno_IdAlumnoAndCurso_IdCursoOrderByIdNotaAsc(Integer idAlumno, Integer idCurso);

    long countByAlumno_IdAlumnoAndCurso_IdCurso(Integer idAlumno, Integer idCurso);
}
