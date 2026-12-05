package com.colegio.modules.matricula.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class MatriculaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void matriculaRespetaCupoYReactivaLaMismaFila() throws Exception {
        int idSeccion = crearSeccion(1);
        int idAlumno = crearAlumno("90111221", "uno.matricula@colegio.test");
        int otroAlumno = crearAlumno("90111222", "dos.matricula@colegio.test");

        String respuesta = matricular(idAlumno, idSeccion);
        int idMatricula = Integer.parseInt(respuesta.replaceAll("(?s).*\"idMatricula\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(post("/api/matriculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(otroAlumno, idSeccion)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("La sección alcanzó su capacidad máxima"));

        mockMvc.perform(post("/api/matriculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idAlumno, idSeccion)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("El alumno ya está matriculado en esa sección"));

        mockMvc.perform(delete("/api/matriculas/" + idMatricula))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/matriculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idAlumno, idSeccion)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idMatricula").value(idMatricula))
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.nombreSeccion").value("A"));

        mockMvc.perform(get("/api/matriculas/" + idMatricula))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dni").value("90111221"));
    }

    @Test
    void rechazaSeccionInactivaYAlumnoInexistente() throws Exception {
        int idSeccion = crearSeccion(10);
        mockMvc.perform(delete("/api/secciones/" + idSeccion))
                .andExpect(status().isNoContent());

        int idAlumno = crearAlumno("90111223", "tres.matricula@colegio.test");
        mockMvc.perform(post("/api/matriculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idAlumno, idSeccion)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La sección está inactiva"));

        mockMvc.perform(post("/api/matriculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(999999, idSeccion)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Alumno no encontrado"));
    }

    private String matricular(int idAlumno, int idSeccion) throws Exception {
        return mockMvc.perform(post("/api/matriculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idAlumno, idSeccion)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.fechaMatricula").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private String cuerpo(int idAlumno, int idSeccion) {
        return """
                {"idAlumno": %d, "idSeccion": %d}
                """.formatted(idAlumno, idSeccion);
    }

    private int crearSeccion(int capacidad) throws Exception {
        String respuesta = mockMvc.perform(post("/api/secciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreSeccion": "A",
                                  "nivel": "SECUNDARIA",
                                  "periodoAcademico": "2026",
                                  "capacidadMaxima": %d
                                }
                                """.formatted(capacidad)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return Integer.parseInt(respuesta.replaceAll("(?s).*\"idSeccion\"\\s*:\\s*(\\d+).*", "$1"));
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
                .andReturn()
                .getResponse()
                .getContentAsString();
        int idUsuario = Integer.parseInt(usuario.replaceAll("(?s).*\"idUsuario\"\\s*:\\s*(\\d+).*", "$1"));

        String alumno = mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idUsuario": %d, "dniApoderado": "12345678", "telefono": "999888777"}
                                """.formatted(idUsuario)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return Integer.parseInt(alumno.replaceAll("(?s).*\"idAlumno\"\\s*:\\s*(\\d+).*", "$1"));
    }
}
