package com.colegio.modules.alumno.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record AlumnoRequest(
        @NotNull(message = "El usuario es obligatorio")
        Integer idUsuario,

        @NotBlank(message = "El DNI del apoderado es obligatorio")
        @Pattern(regexp = "\\d{8}", message = "El DNI del apoderado debe tener 8 dígitos")
        String dniApoderado,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
        @Pattern(regexp = "^[0-9+() -]*$", message = "El teléfono solo admite números, espacios, guiones, paréntesis y +")
        String telefono,

        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
        LocalDate fechaNacimiento
) {
}
