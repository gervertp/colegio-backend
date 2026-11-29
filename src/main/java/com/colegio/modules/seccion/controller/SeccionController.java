package com.colegio.modules.seccion.controller;

import com.colegio.modules.seccion.dto.SeccionRequest;
import com.colegio.modules.seccion.dto.SeccionResponse;
import com.colegio.modules.seccion.dto.SeccionUpdateRequest;
import com.colegio.modules.seccion.service.SeccionService;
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
@RequestMapping("/api/secciones")
@RequiredArgsConstructor
public class SeccionController {

    private final SeccionService seccionService;

    @PostMapping
    ResponseEntity<SeccionResponse> crear(@Valid @RequestBody SeccionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seccionService.crear(request));
    }

    @GetMapping
    List<SeccionResponse> listar() {
        return seccionService.listar();
    }

    @GetMapping("/{id}")
    SeccionResponse obtener(@PathVariable Integer id) {
        return seccionService.obtener(id);
    }

    @PutMapping("/{id}")
    SeccionResponse actualizar(@PathVariable Integer id, @Valid @RequestBody SeccionUpdateRequest request) {
        return seccionService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        seccionService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
