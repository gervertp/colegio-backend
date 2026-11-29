package com.colegio.modules.alumno.dto;

import java.time.LocalDate;

public record AlumnoResponse(
        Integer idAlumno,
        Integer idUsuario,
        String codigo,
        String dni,
        String nombre,
        String apellido,
        String email,
        Boolean estado,
        String dniApoderado,
        String telefono,
        LocalDate fechaNacimiento
) {
}
