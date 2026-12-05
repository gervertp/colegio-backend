package com.colegio.modules.seccion.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SeccionUpdateRequest(
        @NotBlank(message = "El nombre de la sección es obligatorio")
        @Size(max = 50, message = "El nombre de la sección no puede superar 50 caracteres")
        String nombreSeccion,

        @NotBlank(message = "El nivel es obligatorio")
        @Pattern(regexp = "PRIMARIA|SECUNDARIA", message = "El nivel debe ser Primaria o Secundaria")
        String nivel,

        @NotBlank(message = "El periodo académico es obligatorio")
        @Pattern(regexp = "\\d{4}", message = "El periodo académico debe ser un año de 4 dígitos, por ejemplo 2026")
        String periodoAcademico,

        @NotNull(message = "La capacidad máxima es obligatoria")
        @Min(value = 1, message = "La capacidad máxima debe ser al menos 1")
        Integer capacidadMaxima,

        @NotNull(message = "El estado es obligatorio")
        Boolean estado
) {
}
