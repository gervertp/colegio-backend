package com.colegio.modules.docente.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocenteRequest(
        @NotNull(message = "El usuario es obligatorio")
        Integer idUsuario,

        @NotBlank(message = "La especialidad es obligatoria")
        @Size(max = 150, message = "La especialidad no puede superar 150 caracteres")
        String especialidad,

        @Size(max = 100, message = "El grado académico no puede superar 100 caracteres")
        String gradoAcademico,

        @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
        @Pattern(regexp = "^[0-9+() -]*$", message = "El teléfono solo admite números, espacios, guiones, paréntesis y +")
        String telefono
) {
}
