package com.colegio.modules.alumno.repository;

import com.colegio.modules.alumno.entity.Alumno;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlumnoRepository extends JpaRepository<Alumno, Integer> {

    @EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    Optional<Alumno> findByIdAlumno(Integer idAlumno);

    @EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    List<Alumno> findAllByOrderByIdAlumnoAsc();

    boolean existsByUsuario_IdUsuario(Integer idUsuario);

    @EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    Optional<Alumno> findByUsuario_IdUsuario(Integer idUsuario);
}
