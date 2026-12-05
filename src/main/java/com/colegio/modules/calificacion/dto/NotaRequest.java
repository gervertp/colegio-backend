package com.colegio.modules.calificacion.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record NotaRequest(
        @NotNull(message = "El curso es obligatorio")
        Integer idCurso,

        @NotNull(message = "El alumno es obligatorio")
        Integer idAlumno,

        @NotBlank(message = "El nombre de la evaluación es obligatorio")
        @Size(max = 100, message = "El nombre de la evaluación no puede superar 100 caracteres")
        String nombreEvaluacion,

        @NotNull(message = "La calificación es obligatoria")
        @DecimalMin(value = "0.00", message = "La calificación debe estar entre 0 y 20")
        @DecimalMax(value = "20.00", message = "La calificación debe estar entre 0 y 20")
        @Digits(integer = 2, fraction = 2, message = "La calificación admite como máximo dos decimales")
        BigDecimal calificacion,

        // La ponderación la fija el sistema según la posición de la calificación; si llega, se ignora.
        @DecimalMin(value = "0.00", message = "La ponderación debe estar entre 0 y 100")
        @DecimalMax(value = "100.00", message = "La ponderación debe estar entre 0 y 100")
        @Digits(integer = 3, fraction = 2, message = "La ponderación admite como máximo dos decimales")
        BigDecimal ponderacion
) {
}
