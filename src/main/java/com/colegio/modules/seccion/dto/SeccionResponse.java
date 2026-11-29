package com.colegio.modules.seccion.dto;

public record SeccionResponse(
        Integer idSeccion,
        String nombreSeccion,
        String nivel,
        String periodoAcademico,
        Integer capacidadMaxima,
        Boolean estado
) {
}
