package com.colegio.modules.calificacion.controller;

import com.colegio.modules.calificacion.dto.NotaRequest;
import com.colegio.modules.calificacion.dto.NotaResponse;
import com.colegio.modules.calificacion.dto.NotaUpdateRequest;
import com.colegio.modules.calificacion.dto.PromedioResponse;
import com.colegio.modules.calificacion.service.CalificacionService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calificaciones")
@RequiredArgsConstructor
public class CalificacionController {

    private final CalificacionService calificacionService;

    @PostMapping
    ResponseEntity<NotaResponse> crear(@Valid @RequestBody NotaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(calificacionService.crear(request));
    }

    @GetMapping
    List<NotaResponse> listar(
            @RequestParam(required = false) Integer idAlumno,
            @RequestParam(required = false) Integer idCurso) {
        return calificacionService.listar(idAlumno, idCurso);
    }

    @GetMapping("/promedio")
    PromedioResponse promedio(@RequestParam Integer idAlumno, @RequestParam Integer idCurso) {
        return calificacionService.promedio(idAlumno, idCurso);
    }

    @GetMapping("/{id}")
    NotaResponse obtener(@PathVariable Integer id) {
        return calificacionService.obtener(id);
    }

    @PutMapping("/{id}")
    NotaResponse actualizar(@PathVariable Integer id, @Valid @RequestBody NotaUpdateRequest request) {
        return calificacionService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        calificacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
