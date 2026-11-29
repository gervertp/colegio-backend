package com.colegio.modules.docente.dto;

import com.colegio.modules.usuario.dto.CuentaEdicionRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record DocenteEdicionRequest(
        @Valid @NotNull CuentaEdicionRequest usuario,
        @Valid @NotNull DocenteUpdateRequest ficha
) {}
