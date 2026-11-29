package com.colegio.modules.usuario.repository;

import com.colegio.modules.usuario.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByEmail(String email);

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByIdUsuario(Integer idUsuario);

    @EntityGraph(attributePaths = "rol")
    List<Usuario> findAllByOrderByIdUsuarioAsc();

    boolean existsByDni(String dni);

    boolean existsByEmail(String email);

    boolean existsByDniAndIdUsuarioNot(String dni, Integer idUsuario);

    boolean existsByEmailAndIdUsuarioNot(String email, Integer idUsuario);
}
