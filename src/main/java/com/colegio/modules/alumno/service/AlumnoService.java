package com.colegio.modules.alumno.service;

import com.colegio.modules.alumno.dto.AlumnoRequest;
import com.colegio.modules.alumno.dto.AlumnoRegistroRequest;
import com.colegio.modules.alumno.dto.AlumnoEdicionRequest;
import com.colegio.modules.usuario.dto.UsuarioRequest;
import com.colegio.modules.usuario.dto.UsuarioUpdateRequest;
import com.colegio.modules.usuario.service.UsuarioService;
import com.colegio.modules.alumno.dto.AlumnoResponse;
import com.colegio.modules.alumno.dto.AlumnoUpdateRequest;
import com.colegio.modules.alumno.entity.Alumno;
import com.colegio.modules.alumno.repository.AlumnoRepository;
import com.colegio.modules.asignacion.repository.AsignacionRepository;
import com.colegio.modules.curso.entity.Curso;
import com.colegio.modules.curso.repository.CursoRepository;
import com.colegio.modules.docente.entity.Docente;
import com.colegio.modules.docente.repository.DocenteRepository;
import com.colegio.modules.matricula.entity.Matricula;
import com.colegio.modules.matricula.repository.MatriculaRepository;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import com.colegio.shared.exception.ReglaNegocioException;
import com.colegio.shared.security.UsuarioActual;
import java.util.ArrayList;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlumnoService {

    private static final String ROL_ALUMNO = "ALUMNO";

    private final AlumnoRepository alumnoRepository;
    private final DocenteRepository docenteRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final UsuarioActual usuarioActual;
    private final AsignacionRepository asignacionRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoRepository cursoRepository;

    @Transactional
    public AlumnoResponse registrar(AlumnoRegistroRequest request) {
        var datos = request.usuario();
        var cuenta = usuarioService.crear(new UsuarioRequest(datos.dni(), datos.nombre(), datos.apellido(),
                datos.email(), datos.password(), "ALUMNO"));
        var ficha = request.ficha();
        return crear(new AlumnoRequest(cuenta.idUsuario(), ficha.dniApoderado(), ficha.telefono(), ficha.fechaNacimiento()));
    }

    @Transactional
    public AlumnoResponse editarCompleto(Integer id, AlumnoEdicionRequest request) {
        Usuario cuenta = buscarAlumno(id).getUsuario();
        var datos = request.usuario();
        usuarioService.actualizar(cuenta.getIdUsuario(), new UsuarioUpdateRequest(datos.dni(), datos.nombre(),
                datos.apellido(), datos.email(), datos.password(), "ALUMNO", cuenta.getEstado()));
        return actualizar(id, request.ficha());
    }

    @Transactional
    public AlumnoResponse crear(AlumnoRequest request) {
        Usuario usuario = buscarUsuarioAlumno(request.idUsuario());
        if (alumnoRepository.existsByUsuario_IdUsuario(usuario.getIdUsuario())) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "Ese usuario ya tiene una ficha de alumno");
        }
        if (docenteRepository.existsByUsuario_IdUsuario(usuario.getIdUsuario())) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "Ese usuario ya tiene una ficha de docente");
        }

        Alumno alumno = new Alumno();
        alumno.setUsuario(usuario);
        alumno.setCodigo("T" + UUID.randomUUID().toString().substring(0, 8));
        alumno.setDniApoderado(textoONulo(request.dniApoderado()));
        alumno.setTelefono(textoONulo(request.telefono()));
        alumno.setFechaNacimiento(request.fechaNacimiento());
        Alumno guardado = alumnoRepository.saveAndFlush(alumno);
        guardado.setCodigo(String.format("A-%04d", guardado.getIdAlumno()));
        return aRespuesta(alumnoRepository.save(guardado));
    }

    @Transactional(readOnly = true)
    public List<AlumnoResponse> listar(Integer idCurso) {
        List<Alumno> alumnos = idCurso == null
                ? alumnoRepository.findAllByOrderByIdAlumnoAsc()
                : alumnosDeLaSeccion(buscarCurso(idCurso).getSeccion().getIdSeccion());
        return usuarioActual.actual()
                .filter(usuario -> "DOCENTE".equals(usuario.getRol().getNombreRol()))
                .map(usuario -> visiblesParaDocente(usuario, idCurso, alumnos))
                .orElse(alumnos)
                .stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public AlumnoResponse obtener(Integer idAlumno) {
        Alumno alumno = buscarAlumno(idAlumno);
        usuarioActual.actual()
                .filter(usuario -> "DOCENTE".equals(usuario.getRol().getNombreRol()))
                .ifPresent(usuario -> {
                    if (visiblesParaDocente(usuario, null, List.of(alumno)).isEmpty()) {
                        throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
                    }
                });
        return aRespuesta(alumno);
    }

    @Transactional
    public AlumnoResponse actualizar(Integer idAlumno, AlumnoUpdateRequest request) {
        Alumno alumno = buscarAlumno(idAlumno);
        alumno.setDniApoderado(textoONulo(request.dniApoderado()));
        alumno.setTelefono(textoONulo(request.telefono()));
        alumno.setFechaNacimiento(request.fechaNacimiento());
        return aRespuesta(alumnoRepository.save(alumno));
    }

    @Transactional
    public void desactivar(Integer idAlumno) {
        Alumno alumno = buscarAlumno(idAlumno);
        Usuario usuario = alumno.getUsuario();
        usuario.setEstado(false);
        usuarioRepository.save(usuario);
    }

    private List<Alumno> visiblesParaDocente(Usuario usuario, Integer idCurso, List<Alumno> alumnos) {
        if (idCurso != null) {
            exigirAsignado(usuario, idCurso);
        }
        Set<Integer> permitidos = alumnosDeSecciones(seccionesDelDocente(usuario)).stream()
                .map(Alumno::getIdAlumno)
                .collect(Collectors.toSet());
        return alumnos.stream().filter(alumno -> permitidos.contains(alumno.getIdAlumno())).toList();
    }

    private void exigirAsignado(Usuario usuario, Integer idCurso) {
        Docente docente = docenteRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación"));
        boolean asignado = asignacionRepository.existsByDocente_IdDocenteAndCurso_IdCursoAndEstado(
                docente.getIdDocente(), idCurso, true);
        if (!asignado) {
            throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "El docente no está asignado a ese curso");
        }
    }

    private Set<Integer> seccionesDelDocente(Usuario usuario) {
        Docente docente = docenteRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación"));
        return asignacionRepository.findByDocente_IdDocenteAndEstado(docente.getIdDocente(), true).stream()
                .map(asignacion -> asignacion.getCurso().getSeccion().getIdSeccion())
                .collect(Collectors.toSet());
    }

    private List<Alumno> alumnosDeLaSeccion(Integer idSeccion) {
        return alumnosDeSecciones(Set.of(idSeccion));
    }

    private List<Alumno> alumnosDeSecciones(Set<Integer> secciones) {
        Map<Integer, Alumno> unicos = new LinkedHashMap<>();
        for (Integer idSeccion : secciones) {
            for (Matricula matricula : matriculaRepository.findBySeccion_IdSeccionAndEstado(idSeccion, true)) {
                unicos.putIfAbsent(matricula.getAlumno().getIdAlumno(), matricula.getAlumno());
            }
        }
        return new ArrayList<>(unicos.values());
    }

    private Curso buscarCurso(Integer idCurso) {
        return cursoRepository.findByIdCurso(idCurso)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Curso no encontrado"));
    }

    private Alumno buscarAlumno(Integer idAlumno) {
        return alumnoRepository.findByIdAlumno(idAlumno)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Alumno no encontrado"));
    }

    private Usuario buscarUsuarioAlumno(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findByIdUsuario(idUsuario)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (!ROL_ALUMNO.equals(usuario.getRol().getNombreRol())) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El usuario debe tener el rol ALUMNO");
        }
        return usuario;
    }

    private String textoONulo(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private AlumnoResponse aRespuesta(Alumno alumno) {
        Usuario usuario = alumno.getUsuario();
        return new AlumnoResponse(
                alumno.getIdAlumno(),
                usuario.getIdUsuario(),
                alumno.getCodigo(),
                usuario.getDni(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getEstado(),
                alumno.getDniApoderado(),
                alumno.getTelefono(),
                alumno.getFechaNacimiento()
        );
    }
}
