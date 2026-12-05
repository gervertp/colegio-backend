package com.colegio.modules.curso.repository;

import com.colegio.modules.curso.entity.Curso;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CursoRepository extends JpaRepository<Curso, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Curso c where c.idCurso = :idCurso")
    Optional<Curso> bloquearParaRegistrarNota(@Param("idCurso") Integer idCurso);

    @EntityGraph(attributePaths = "seccion")
    Optional<Curso> findByIdCurso(Integer idCurso);

    @EntityGraph(attributePaths = "seccion")
    List<Curso> findAllByOrderByIdCursoAsc();

    @EntityGraph(attributePaths = "seccion")
    List<Curso> findBySeccion_IdSeccionOrderByIdCursoAsc(Integer idSeccion);

    boolean existsBySeccion_IdSeccionAndNombreIgnoreCaseAndEstadoTrue(Integer idSeccion, String nombre);

    boolean existsBySeccion_IdSeccionAndNombreIgnoreCaseAndEstadoTrueAndIdCursoNot(Integer idSeccion, String nombre, Integer idCurso);
}
