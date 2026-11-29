package com.colegio.modules.usuario.dto;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Integer idUsuario,
        String dni,
        String nombre,
        String apellido,
        String email,
        Boolean estado,
        LocalDateTime fechaCreacion,
        String nombreRol
) {
}
