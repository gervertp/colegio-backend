package com.colegio.modules.asignacion.dto;

import java.time.LocalDateTime;

public record AsignacionResponse(
        Integer idAsignacion,
        Integer idDocente,
        String codigo,
        String dni,
        String nombre,
        String apellido,
        Integer idCurso,
        String nombreCurso,
        Integer idSeccion,
        String nombreSeccion,
        Boolean estado,
        LocalDateTime fechaAsignacion
) {
}
