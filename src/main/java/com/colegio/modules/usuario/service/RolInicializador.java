package com.colegio.modules.usuario.service;

import com.colegio.modules.usuario.entity.Rol;
import com.colegio.modules.usuario.repository.RolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class RolInicializador implements CommandLineRunner {

    private final RolRepository rolRepository;

    @Override
    public void run(String... args) {
        crearSiNoExiste("ADMIN", "Administra usuarios, estructura académica y consultas generales.");
        crearSiNoExiste("DOCENTE", "Consulta sus cursos y registra calificaciones.");
        crearSiNoExiste("ALUMNO", "Consulta sus cursos, calificaciones y promedios.");
    }

    private void crearSiNoExiste(String nombreRol, String descripcion) {
        if (rolRepository.findByNombreRol(nombreRol).isPresent()) {
            return;
        }
        Rol rol = new Rol();
        rol.setNombreRol(nombreRol);
        rol.setDescripcion(descripcion);
        rolRepository.save(rol);
    }
}
