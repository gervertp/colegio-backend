package com.colegio.modules.calificacion.controller;

import static org.hamcrest.Matchers.closeTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.support.TransactionTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class CalificacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void limpiarSesion() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void registraHastaTresNotasYCalculaPromedioPonderado() throws Exception {
        Contexto contexto = preparar();

        registrar(contexto, "Examen", "10.00", "50.00");
        registrar(contexto, "Práctica", "16.00", "30.00");
        String tercera = registrar(contexto, "Trabajo", "20.00", "20.00");
        int idNota = Integer.parseInt(tercera.replaceAll("(?s).*\"idNota\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(contexto, "Extra", "18.00", "0.00")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("El alumno ya tiene tres calificaciones en ese curso"));

        mockMvc.perform(get("/api/calificaciones/promedio")
                        .param("idAlumno", String.valueOf(contexto.idAlumno()))
                        .param("idCurso", String.valueOf(contexto.idCurso())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(3))
                .andExpect(jsonPath("$.promedio").value(closeTo(17.20, 0.001)));

        mockMvc.perform(delete("/api/calificaciones/" + idNota))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/calificaciones/" + idNota))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Calificación no encontrada"));

        mockMvc.perform(get("/api/calificaciones/promedio")
                        .param("idAlumno", String.valueOf(contexto.idAlumno()))
                        .param("idCurso", String.valueOf(contexto.idCurso())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(2))
                .andExpect(jsonPath("$.promedio").value(closeTo(13.00, 0.001)));
    }

    @Test
    void rechazaNotaFueraDeRangoDocenteNoAsignadoYAlumnoSinMatricula() throws Exception {
        Contexto contexto = preparar();

        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(contexto, "Examen", "21.00", "10.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.calificacion").value("La calificación debe estar entre 0 y 20"));

        String otroDocente = cuerpo(contexto, "Examen", "15.00", "10.00");
        entrarComo("otro.nota@colegio.test");
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(otroDocente))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("El docente no está asignado a ese curso"));

        entrarComo("nota.docente@colegio.test");
        int alumnoSinMatricula = crearAlumno("93111229", "sin.matricula@colegio.test");
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(new Contexto(contexto.idCurso(), alumnoSinMatricula, contexto.idDocente()), "Examen", "15.00", "10.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El alumno no está matriculado en la sección del curso"));
    }

    @Test
    void docenteSoloConsultaNotasDeSusCursosInclusoSinFiltros() throws Exception {
        Contexto contexto = preparar();
        registrar(contexto, "Examen", "15.00", "100.00");
        mockMvc.perform(get("/api/calificaciones").param("idCurso", String.valueOf(contexto.idCurso())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        entrarComo("otro.nota@colegio.test");
        mockMvc.perform(get("/api/calificaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/calificaciones").param("idAlumno", String.valueOf(contexto.idAlumno())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/calificaciones").param("idCurso", String.valueOf(contexto.idCurso())))
                .andExpect(status().isForbidden());
    }

    @Test
    void aceptaCeroYVeinteYRechazaFueraDeRangoAlCrearYEditar() throws Exception {
        Contexto contexto = preparar();
        String respuesta = registrar(contexto, "Mínimo", "0.00", "50.00");
        registrar(contexto, "Máximo", "20.00", "50.00");
        int idNota = id(respuesta, "idNota");
        for (String valor : List.of("-0.01", "20.01")) {
            mockMvc.perform(post("/api/calificaciones")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(cuerpo(contexto, "Inválida", valor, "10.00")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.calificacion").value("La calificación debe estar entre 0 y 20"));
            mockMvc.perform(put("/api/calificaciones/" + idNota)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"nombreEvaluacion": "Inválida", "calificacion": %s, "ponderacion": 50}
                                    """.formatted(valor)))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(get("/api/calificaciones/" + idNota))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(0));
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void dosRegistrosSimultaneosNoSuperanTresNotas() throws Exception {
        TransactionTemplate transaccion = new TransactionTemplate(transactionManager);
        Contexto contexto = transaccion.execute(estado -> {
            try {
                Contexto preparado = preparar();
                registrar(preparado, "Primera", "10.00", "30.00");
                registrar(preparado, "Segunda", "15.00", "30.00");
                return preparado;
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        });
        var ejecutor = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch listos = new CountDownLatch(2);
            CountDownLatch inicio = new CountDownLatch(1);
            java.util.concurrent.Callable<Integer> registro = () -> {
                entrarComo("nota.docente@colegio.test");
                try {
                    listos.countDown();
                    if (!inicio.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("No inició la prueba");
                    return mockMvc.perform(post("/api/calificaciones")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(cuerpo(contexto, "Simultánea", "20.00", "40.00")))
                            .andReturn().getResponse().getStatus();
                } finally {
                    SecurityContextHolder.clearContext();
                }
            };
            var primera = ejecutor.submit(registro);
            var segunda = ejecutor.submit(registro);
            boolean preparados = listos.await(10, TimeUnit.SECONDS);
            inicio.countDown();
            assertEquals(true, preparados);
            var estados = new java.util.ArrayList<>(List.of(
                    primera.get(20, TimeUnit.SECONDS), segunda.get(20, TimeUnit.SECONDS)));
            estados.sort(Integer::compareTo);
            assertEquals(List.of(201, 409), estados);
            assertEquals(3L, jdbc.queryForObject(
                    "select count(*) from nota_curso where id_alumno = ? and id_curso = ?",
                    Long.class, contexto.idAlumno(), contexto.idCurso()));
        } finally {
            ejecutor.shutdownNow();
            ejecutor.awaitTermination(25, TimeUnit.SECONDS);
            // Esta prueba usa transacciones independientes; elimina únicamente su propia ficha de prueba.
            transaccion.executeWithoutResult(estado -> {
                Integer seccion = jdbc.queryForObject("select id_seccion from curso where id_curso = ?", Integer.class, contexto.idCurso());
                Integer alumnoUsuario = jdbc.queryForObject("select id_usuario from alumno where id_alumno = ?", Integer.class, contexto.idAlumno());
                Integer docenteUsuario = jdbc.queryForObject("select id_usuario from docente where id_docente = ?", Integer.class, contexto.idDocente());
                Integer otroUsuario = jdbc.queryForObject("select id_usuario from usuario where email = ?", Integer.class, "otro.nota@colegio.test");
                jdbc.update("delete from nota_curso where id_curso = ?", contexto.idCurso());
                jdbc.update("delete from asignacion_curso where id_curso = ?", contexto.idCurso());
                jdbc.update("delete from matricula where id_alumno = ?", contexto.idAlumno());
                jdbc.update("delete from alumno where id_alumno = ?", contexto.idAlumno());
                jdbc.update("delete from docente where id_usuario in (?, ?)", docenteUsuario, otroUsuario);
                jdbc.update("delete from usuario where id_usuario in (?, ?, ?)", alumnoUsuario, docenteUsuario, otroUsuario);
                jdbc.update("delete from curso where id_curso = ?", contexto.idCurso());
                jdbc.update("delete from seccion where id_seccion = ?", seccion);
            });
        }
    }

    private String registrar(Contexto contexto, String nombre, String nota, String ponderacion) throws Exception {
        return mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(contexto, nombre, nota, ponderacion)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.calificacion").value(closeTo(Double.parseDouble(nota), 0.001)))
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private String cuerpo(Contexto contexto, String nombre, String nota, String ponderacion) {
        return """
                {
                  "idCurso": %d,
                  "idAlumno": %d,
                  "nombreEvaluacion": "%s",
                  "calificacion": %s,
                  "ponderacion": %s
                }
                """.formatted(contexto.idCurso(), contexto.idAlumno(), nombre, nota, ponderacion);
    }

    private Contexto preparar() throws Exception {
        int idSeccion = crearSeccion();
        int idCurso = crearCurso(idSeccion);
        int idAlumno = crearAlumno("93111221", "nota.alumno@colegio.test");
        matricular(idAlumno, idSeccion);
        int idDocente = crearDocente("93111222", "nota.docente@colegio.test");
        asignar(idDocente, idCurso);
        crearDocente("93111223", "otro.nota@colegio.test");
        entrarComo("nota.docente@colegio.test");
        return new Contexto(idCurso, idAlumno, idDocente);
    }

    private int crearSeccion() throws Exception {
        String respuesta = mockMvc.perform(post("/api/secciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombreSeccion": "A", "nivel": "SECUNDARIA", "periodoAcademico": "2026", "capacidadMaxima": 30}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return id(respuesta, "idSeccion");
    }

    private int crearCurso(int idSeccion) throws Exception {
        String respuesta = mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idSeccion": %d, "nombre": "Matemática"}
                                """.formatted(idSeccion)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return id(respuesta, "idCurso");
    }

    private int crearAlumno(String dni, String email) throws Exception {
        String usuario = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dni": "%s",
                                  "nombre": "Ana",
                                  "apellido": "Perez",
                                  "email": "%s",
                                  "password": "clave1234",
                                  "nombreRol": "ALUMNO"
                                }
                                """.formatted(dni, email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int idUsuario = id(usuario, "idUsuario");
        String alumno = mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idUsuario": %d, "dniApoderado": "12345678", "telefono": "999888777"}
                                """.formatted(idUsuario)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return id(alumno, "idAlumno");
    }

    private int crearDocente(String dni, String email) throws Exception {
        String usuario = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dni": "%s",
                                  "nombre": "Luis",
                                  "apellido": "Diaz",
                                  "email": "%s",
                                  "password": "clave1234",
                                  "nombreRol": "DOCENTE"
                                }
                                """.formatted(dni, email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int idUsuario = id(usuario, "idUsuario");
        String docente = mockMvc.perform(post("/api/docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idUsuario": %d, "especialidad": "Matemática"}
                                """.formatted(idUsuario)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return id(docente, "idDocente");
    }

    private void matricular(int idAlumno, int idSeccion) throws Exception {
        mockMvc.perform(post("/api/matriculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idAlumno": %d, "idSeccion": %d}
                                """.formatted(idAlumno, idSeccion)))
                .andExpect(status().isCreated());
    }

    private void asignar(int idDocente, int idCurso) throws Exception {
        mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idDocente": %d, "idCurso": %d}
                                """.formatted(idDocente, idCurso)))
                .andExpect(status().isCreated());
    }

    private void entrarComo(String email) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                email, null, List.of(new SimpleGrantedAuthority("ROLE_DOCENTE"))));
    }

    private int id(String json, String campo) {
        return Integer.parseInt(json.replaceAll("(?s).*\"" + campo + "\"\\s*:\\s*(\\d+).*", "$1"));
    }

    private record Contexto(int idCurso, int idAlumno, int idDocente) {
    }
}
