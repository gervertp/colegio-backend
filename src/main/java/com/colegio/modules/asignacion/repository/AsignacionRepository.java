package com.colegio.modules.asignacion.repository;

import com.colegio.modules.asignacion.entity.Asignacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsignacionRepository extends JpaRepository<Asignacion, Integer> {

    @EntityGraph(attributePaths = {"docente", "docente.usuario", "curso", "curso.seccion"})
    Optional<Asignacion> findByIdAsignacion(Integer idAsignacion);

    @EntityGraph(attributePaths = {"docente", "docente.usuario", "curso", "curso.seccion"})
    List<Asignacion> findAllByOrderByIdAsignacionAsc();

    @EntityGraph(attributePaths = {"docente", "docente.usuario", "curso", "curso.seccion"})
    Optional<Asignacion> findByDocente_IdDocenteAndCurso_IdCurso(Integer idDocente, Integer idCurso);

    boolean existsByDocente_IdDocenteAndCurso_IdCursoAndEstado(Integer idDocente, Integer idCurso, Boolean estado);

    @EntityGraph(attributePaths = {"docente", "docente.usuario", "curso", "curso.seccion"})
    List<Asignacion> findByDocente_IdDocenteAndEstado(Integer idDocente, Boolean estado);

    @EntityGraph(attributePaths = {"docente", "docente.usuario", "curso", "curso.seccion"})
    List<Asignacion> findByCurso_IdCursoAndEstado(Integer idCurso, Boolean estado);
}
