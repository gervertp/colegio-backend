package com.colegio.modules.docente.controller;

import com.colegio.modules.docente.dto.DocenteRequest;
import com.colegio.modules.docente.dto.DocenteRegistroRequest;
import com.colegio.modules.docente.dto.DocenteEdicionRequest;
import com.colegio.modules.docente.dto.DocenteResponse;
import com.colegio.modules.docente.dto.DocenteUpdateRequest;
import com.colegio.modules.docente.service.DocenteService;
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
@RequestMapping("/api/docentes")
@RequiredArgsConstructor
public class DocenteController {

    private final DocenteService docenteService;

    @PostMapping("/registro")
    ResponseEntity<DocenteResponse> registrar(@Valid @RequestBody DocenteRegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(docenteService.registrar(request));
    }

    @PutMapping("/{id}/registro")
    DocenteResponse editarCompleto(@PathVariable Integer id, @Valid @RequestBody DocenteEdicionRequest request) {
        return docenteService.editarCompleto(id, request);
    }

    @PostMapping
    ResponseEntity<DocenteResponse> crear(@Valid @RequestBody DocenteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(docenteService.crear(request));
    }

    @GetMapping
    List<DocenteResponse> listar() {
        return docenteService.listar();
    }

    @GetMapping("/{id}")
    DocenteResponse obtener(@PathVariable Integer id) {
        return docenteService.obtener(id);
    }

    @PutMapping("/{id}")
    DocenteResponse actualizar(@PathVariable Integer id, @Valid @RequestBody DocenteUpdateRequest request) {
        return docenteService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        docenteService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
