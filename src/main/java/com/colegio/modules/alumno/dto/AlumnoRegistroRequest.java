package com.colegio.modules.alumno.dto;

import com.colegio.modules.usuario.dto.CuentaRegistroRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AlumnoRegistroRequest(
        @Valid @NotNull CuentaRegistroRequest usuario,
        @Valid @NotNull AlumnoUpdateRequest ficha
) {}
