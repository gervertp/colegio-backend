package com.colegio.modules.auth.dto;

public record LoginResponse(
        String token,
        String tipo,
        Integer idUsuario,
        String nombre,
        String apellido,
        String rol,
        long expiraEn
) {
}
