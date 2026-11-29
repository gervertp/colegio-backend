package com.colegio.modules.docente.dto;

public record DocenteResponse(
        Integer idDocente,
        Integer idUsuario,
        String codigo,
        String dni,
        String nombre,
        String apellido,
        String email,
        Boolean estado,
        String especialidad,
        String gradoAcademico,
        String telefono
) {
}
