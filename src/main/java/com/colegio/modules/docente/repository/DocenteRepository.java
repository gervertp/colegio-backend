package com.colegio.modules.docente.repository;

import com.colegio.modules.docente.entity.Docente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocenteRepository extends JpaRepository<Docente, Integer> {

    @EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    Optional<Docente> findByIdDocente(Integer idDocente);

    @EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    List<Docente> findAllByOrderByIdDocenteAsc();

    boolean existsByUsuario_IdUsuario(Integer idUsuario);

    @EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    Optional<Docente> findByUsuario_IdUsuario(Integer idUsuario);
}
