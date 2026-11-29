package com.colegio.modules.seccion.repository;

import com.colegio.modules.seccion.entity.Seccion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeccionRepository extends JpaRepository<Seccion, Integer> {

    Optional<Seccion> findByIdSeccion(Integer idSeccion);

    List<Seccion> findAllByOrderByIdSeccionAsc();
}
