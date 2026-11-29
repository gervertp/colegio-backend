package com.colegio.modules.curso.dto;

import java.time.LocalDateTime;

public record CursoResponse(
        Integer idCurso,
        Integer idSeccion,
        String nombreSeccion,
        String periodoAcademico,
        String nombre,
        String descripcion,
        String nombresDocentes,
        Boolean estado,
        LocalDateTime fechaCreacion
) {
}
