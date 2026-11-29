package com.colegio.modules.alumno.controller;

import com.colegio.modules.alumno.dto.AlumnoRequest;
import com.colegio.modules.alumno.dto.AlumnoRegistroRequest;
import com.colegio.modules.alumno.dto.AlumnoEdicionRequest;
import com.colegio.modules.alumno.dto.AlumnoResponse;
import com.colegio.modules.alumno.dto.AlumnoUpdateRequest;
import com.colegio.modules.alumno.service.AlumnoService;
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
@RequestMapping("/api/alumnos")
@RequiredArgsConstructor
public class AlumnoController {

    private final AlumnoService alumnoService;

    @PostMapping("/registro")
    ResponseEntity<AlumnoResponse> registrar(@Valid @RequestBody AlumnoRegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alumnoService.registrar(request));
    }

    @PutMapping("/{id}/registro")
    AlumnoResponse editarCompleto(@PathVariable Integer id, @Valid @RequestBody AlumnoEdicionRequest request) {
        return alumnoService.editarCompleto(id, request);
    }

    @PostMapping
    ResponseEntity<AlumnoResponse> crear(@Valid @RequestBody AlumnoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alumnoService.crear(request));
    }

    @GetMapping
    List<AlumnoResponse> listar(@RequestParam(required = false) Integer idCurso) {
        return alumnoService.listar(idCurso);
    }

    @GetMapping("/{id}")
    AlumnoResponse obtener(@PathVariable Integer id) {
        return alumnoService.obtener(id);
    }

    @PutMapping("/{id}")
    AlumnoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody AlumnoUpdateRequest request) {
        return alumnoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        alumnoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
