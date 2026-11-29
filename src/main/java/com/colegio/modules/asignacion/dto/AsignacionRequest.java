package com.colegio.modules.asignacion.dto;

import jakarta.validation.constraints.NotNull;

public record AsignacionRequest(
        @NotNull(message = "El docente es obligatorio")
        Integer idDocente,

        @NotNull(message = "El curso es obligatorio")
        Integer idCurso
) {
}
