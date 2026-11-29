package com.colegio.modules.matricula.dto;

import java.time.LocalDate;

public record MatriculaResponse(
        Integer idMatricula,
        Integer idAlumno,
        String codigo,
        String dni,
        String nombre,
        String apellido,
        Integer idSeccion,
        String nombreSeccion,
        String periodoAcademico,
        LocalDate fechaMatricula,
        Boolean estado
) {
}
