package com.colegio.modules.alumno.dto;

import com.colegio.modules.usuario.dto.CuentaEdicionRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AlumnoEdicionRequest(
        @Valid @NotNull CuentaEdicionRequest usuario,
        @Valid @NotNull AlumnoUpdateRequest ficha
) {}
