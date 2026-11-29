package com.colegio.modules.asignacion.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
class AsignacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void asignaDosDocentesAlMismoCursoYReactivaSinDuplicar() throws Exception {
        int idCurso = crearCurso();
        int idDocente = crearDocente("91111221", "uno.asigna@colegio.test");
        int otroDocente = crearDocente("91111222", "dos.asigna@colegio.test");

        String respuesta = asignar(idDocente, idCurso);
        int idAsignacion = Integer.parseInt(respuesta.replaceAll("(?s).*\"idAsignacion\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(otroDocente, idCurso)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreCurso").value("Matemática"));

        mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idDocente, idCurso)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Ese docente ya está asignado a ese curso"));

        mockMvc.perform(delete("/api/asignaciones/" + idAsignacion))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idDocente, idCurso)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAsignacion").value(idAsignacion))
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.nombreSeccion").value("A"));
    }

    @Test
    void rechazaCursoInactivo() throws Exception {
        int idCurso = crearCurso();
        int idDocente = crearDocente("91111223", "tres.asigna@colegio.test");
        mockMvc.perform(delete("/api/cursos/" + idCurso))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idDocente, idCurso)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El curso está inactivo"));
    }

    private String asignar(int idDocente, int idCurso) throws Exception {
        return mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(idDocente, idCurso)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.fechaAsignacion").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private String cuerpo(int idDocente, int idCurso) {
        return """
                {"idDocente": %d, "idCurso": %d}
                """.formatted(idDocente, idCurso);
    }

    private int crearCurso() throws Exception {
        String seccion = mockMvc.perform(post("/api/secciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreSeccion": "A",
                                  "nivel": "SECUNDARIA",
                                  "periodoAcademico": "2026-I",
                                  "capacidadMaxima": 30
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        int idSeccion = Integer.parseInt(seccion.replaceAll("(?s).*\"idSeccion\"\\s*:\\s*(\\d+).*", "$1"));

        String curso = mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idSeccion": %d, "nombre": "Matemática"}
                                """.formatted(idSeccion)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return Integer.parseInt(curso.replaceAll("(?s).*\"idCurso\"\\s*:\\s*(\\d+).*", "$1"));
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
                .andReturn()
                .getResponse()
                .getContentAsString();
        int idUsuario = Integer.parseInt(usuario.replaceAll("(?s).*\"idUsuario\"\\s*:\\s*(\\d+).*", "$1"));

        String docente = mockMvc.perform(post("/api/docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idUsuario": %d, "especialidad": "Matemática"}
                                """.formatted(idUsuario)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return Integer.parseInt(docente.replaceAll("(?s).*\"idDocente\"\\s*:\\s*(\\d+).*", "$1"));
    }
}
