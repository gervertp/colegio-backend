package com.colegio.modules.curso.controller;

import com.colegio.modules.curso.dto.CursoRequest;
import com.colegio.modules.curso.dto.CursoResponse;
import com.colegio.modules.curso.dto.CursoUpdateRequest;
import com.colegio.modules.curso.service.CursoService;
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
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService cursoService;

    @PostMapping
    ResponseEntity<CursoResponse> crear(@Valid @RequestBody CursoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cursoService.crear(request));
    }

    @GetMapping
    List<CursoResponse> listar() {
        return cursoService.listar();
    }

    @GetMapping("/{id}")
    CursoResponse obtener(@PathVariable Integer id) {
        return cursoService.obtener(id);
    }

    @PutMapping("/{id}")
    CursoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody CursoUpdateRequest request) {
        return cursoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        cursoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
