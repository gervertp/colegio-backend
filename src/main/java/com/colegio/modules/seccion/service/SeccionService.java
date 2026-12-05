package com.colegio.modules.seccion.service;

import com.colegio.modules.matricula.repository.MatriculaRepository;
import com.colegio.modules.seccion.dto.SeccionRequest;
import com.colegio.modules.seccion.dto.SeccionResponse;
import com.colegio.modules.seccion.dto.SeccionUpdateRequest;
import com.colegio.modules.seccion.entity.Seccion;
import com.colegio.modules.seccion.repository.SeccionRepository;
import com.colegio.shared.exception.ReglaNegocioException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SeccionService {

    private final SeccionRepository seccionRepository;
    private final MatriculaRepository matriculaRepository;

    @Transactional
    public SeccionResponse crear(SeccionRequest request) {
        exigirNombreLibre(request.nombreSeccion(), request.nivel(), request.periodoAcademico(), null);
        Seccion seccion = new Seccion();
        seccion.setNombreSeccion(request.nombreSeccion().trim());
        seccion.setNivel(request.nivel());
        seccion.setPeriodoAcademico(request.periodoAcademico().trim());
        seccion.setCapacidadMaxima(request.capacidadMaxima());
        seccion.setEstado(true);
        return aRespuesta(seccionRepository.save(seccion));
    }

    @Transactional(readOnly = true)
    public List<SeccionResponse> listar() {
        return seccionRepository.findAllByOrderByIdSeccionAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public SeccionResponse obtener(Integer idSeccion) {
        return aRespuesta(buscar(idSeccion));
    }

    @Transactional
    public SeccionResponse actualizar(Integer idSeccion, SeccionUpdateRequest request) {
        Seccion seccion = buscar(idSeccion);
        if (Boolean.TRUE.equals(request.estado())) {
            exigirNombreLibre(request.nombreSeccion(), request.nivel(), request.periodoAcademico(), idSeccion);
        }
        long ocupados = matriculaRepository.countBySeccion_IdSeccionAndEstado(idSeccion, true);
        if (request.capacidadMaxima() < ocupados) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "La capacidad no puede ser menor a los " + ocupados + " alumnos matriculados");
        }
        seccion.setNombreSeccion(request.nombreSeccion().trim());
        seccion.setNivel(request.nivel());
        seccion.setPeriodoAcademico(request.periodoAcademico().trim());
        seccion.setCapacidadMaxima(request.capacidadMaxima());
        seccion.setEstado(request.estado());
        return aRespuesta(seccionRepository.save(seccion));
    }

    @Transactional
    public void desactivar(Integer idSeccion) {
        Seccion seccion = buscar(idSeccion);
        seccion.setEstado(false);
        seccionRepository.save(seccion);
    }

    private void exigirNombreLibre(String nombre, String nivel, String periodo, Integer idActual) {
        String n = nombre.trim();
        String p = periodo.trim();
        boolean existe = idActual == null
                ? seccionRepository.existsByNombreSeccionIgnoreCaseAndNivelAndPeriodoAcademicoIgnoreCaseAndEstadoTrue(n, nivel, p)
                : seccionRepository.existsByNombreSeccionIgnoreCaseAndNivelAndPeriodoAcademicoIgnoreCaseAndEstadoTrueAndIdSeccionNot(n, nivel, p, idActual);
        if (existe) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "Ya existe la sección " + n + " en " + p + " (" + nivel.toLowerCase() + ")");
        }
    }

    private Seccion buscar(Integer idSeccion) {
        return seccionRepository.findByIdSeccion(idSeccion)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Sección no encontrada"));
    }

    private SeccionResponse aRespuesta(Seccion seccion) {
        return new SeccionResponse(
                seccion.getIdSeccion(),
                seccion.getNombreSeccion(),
                seccion.getNivel(),
                seccion.getPeriodoAcademico(),
                seccion.getCapacidadMaxima(),
                seccion.getEstado()
        );
    }
}
