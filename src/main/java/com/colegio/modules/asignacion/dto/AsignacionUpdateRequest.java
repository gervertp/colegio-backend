package com.colegio.modules.asignacion.dto;

import jakarta.validation.constraints.NotNull;

public record AsignacionUpdateRequest(
        @NotNull(message = "El estado es obligatorio")
        Boolean estado
) {
}
