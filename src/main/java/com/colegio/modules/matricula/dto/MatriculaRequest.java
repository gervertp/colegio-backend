package com.colegio.modules.matricula.dto;

import jakarta.validation.constraints.NotNull;

public record MatriculaRequest(
        @NotNull(message = "El alumno es obligatorio")
        Integer idAlumno,

        @NotNull(message = "La sección es obligatoria")
        Integer idSeccion
) {
}
