package com.colegio.modules.alumno.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record AlumnoRequest(
        @NotNull(message = "El usuario es obligatorio")
        Integer idUsuario,

        @Pattern(regexp = "^$|\\d{8}", message = "El DNI del apoderado debe tener 8 dígitos")
        String dniApoderado,

        @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
        String telefono,

        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
        LocalDate fechaNacimiento
) {
}
