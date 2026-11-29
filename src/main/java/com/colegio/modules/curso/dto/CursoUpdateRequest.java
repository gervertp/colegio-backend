package com.colegio.modules.curso.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CursoUpdateRequest(
        @NotNull(message = "La sección es obligatoria")
        Integer idSeccion,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "El estado es obligatorio")
        Boolean estado
) {
}
