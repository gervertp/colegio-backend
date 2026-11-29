package com.colegio.modules.docente.dto;

import com.colegio.modules.usuario.dto.CuentaRegistroRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record DocenteRegistroRequest(
        @Valid @NotNull CuentaRegistroRequest usuario,
        @Valid @NotNull DocenteUpdateRequest ficha
) {}
