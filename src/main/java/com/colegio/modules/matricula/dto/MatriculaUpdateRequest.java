package com.colegio.modules.matricula.dto;

import jakarta.validation.constraints.NotNull;

public record MatriculaUpdateRequest(
        @NotNull(message = "El estado es obligatorio")
        Boolean estado
) {
}
