package com.colegio.modules.calificacion.dto;

import java.math.BigDecimal;

public record PromedioResponse(
        Integer idAlumno,
        Integer idCurso,
        Integer cantidad,
        BigDecimal promedio
) {
}
