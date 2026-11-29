package com.colegio.modules.docente.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DocenteRequest(
        @NotNull(message = "El usuario es obligatorio")
        Integer idUsuario,

        @Size(max = 150, message = "La especialidad no puede superar 150 caracteres")
        String especialidad,

        @Size(max = 100, message = "El grado académico no puede superar 100 caracteres")
        String gradoAcademico,

        @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
        String telefono
) {
}
