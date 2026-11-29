package com.colegio.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ReglaNegocioException extends RuntimeException {

    private final HttpStatus estado;

    public ReglaNegocioException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }
}
