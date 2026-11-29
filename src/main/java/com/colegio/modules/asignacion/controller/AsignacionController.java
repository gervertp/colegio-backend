package com.colegio.modules.asignacion.controller;

import com.colegio.modules.asignacion.dto.AsignacionRequest;
import com.colegio.modules.asignacion.dto.AsignacionResponse;
import com.colegio.modules.asignacion.dto.AsignacionUpdateRequest;
import com.colegio.modules.asignacion.service.AsignacionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/asignaciones")
@RequiredArgsConstructor
public class AsignacionController {

    private final AsignacionService asignacionService;

    @PostMapping
    ResponseEntity<AsignacionResponse> crear(@Valid @RequestBody AsignacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(asignacionService.crear(request));
    }

    @GetMapping
    List<AsignacionResponse> listar() {
        return asignacionService.listar();
    }

    @GetMapping("/{id}")
    AsignacionResponse obtener(@PathVariable Integer id) {
        return asignacionService.obtener(id);
    }

    @PutMapping("/{id}")
    AsignacionResponse actualizar(@PathVariable Integer id, @Valid @RequestBody AsignacionUpdateRequest request) {
        return asignacionService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        asignacionService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
