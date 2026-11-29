package com.colegio.modules.calificacion.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NotaResponse(
        Integer idNota,
        Integer idCurso,
        String nombreCurso,
        Integer idAlumno,
        String codigo,
        String dni,
        String nombre,
        String apellido,
        String nombreEvaluacion,
        BigDecimal calificacion,
        BigDecimal ponderacion,
        LocalDateTime fechaRegistro
) {
}
