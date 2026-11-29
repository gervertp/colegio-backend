package com.colegio.modules.matricula.controller;

import com.colegio.modules.matricula.dto.MatriculaRequest;
import com.colegio.modules.matricula.dto.MatriculaResponse;
import com.colegio.modules.matricula.dto.MatriculaUpdateRequest;
import com.colegio.modules.matricula.service.MatriculaService;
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
@RequestMapping("/api/matriculas")
@RequiredArgsConstructor
public class MatriculaController {

    private final MatriculaService matriculaService;

    @PostMapping
    ResponseEntity<MatriculaResponse> crear(@Valid @RequestBody MatriculaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matriculaService.crear(request));
    }

    @GetMapping
    List<MatriculaResponse> listar() {
        return matriculaService.listar();
    }

    @GetMapping("/{id}")
    MatriculaResponse obtener(@PathVariable Integer id) {
        return matriculaService.obtener(id);
    }

    @PutMapping("/{id}")
    MatriculaResponse actualizar(@PathVariable Integer id, @Valid @RequestBody MatriculaUpdateRequest request) {
        return matriculaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        matriculaService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
