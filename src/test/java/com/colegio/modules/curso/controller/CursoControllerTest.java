package com.colegio.modules.curso.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creaActualizaYDesactivaUnCursoDeLaSeccion() throws Exception {
        int idSeccion = crearSeccion();

        String respuesta = mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idSeccion": %d,
                                  "nombre": "Matemática",
                                  "descripcion": "Álgebra y geometría"
                                }
                                """.formatted(idSeccion)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Matemática"))
                .andExpect(jsonPath("$.nombreSeccion").value("A"))
                .andExpect(jsonPath("$.periodoAcademico").value("2026-I"))
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.fechaCreacion").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int idCurso = Integer.parseInt(respuesta.replaceAll("(?s).*\"idCurso\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(put("/api/cursos/" + idCurso)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idSeccion": %d,
                                  "nombre": "Física",
                                  "descripcion": "Mecánica",
                                  "estado": true
                                }
                                """.formatted(idSeccion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Física"));

        mockMvc.perform(delete("/api/cursos/" + idCurso))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/cursos/" + idCurso))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    void rechazaSeccionInexistenteOInactiva() throws Exception {
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idSeccion": 999999, "nombre": "Historia"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Sección no encontrada"));

        int idSeccion = crearSeccion();
        mockMvc.perform(delete("/api/secciones/" + idSeccion))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idSeccion": %d, "nombre": "Historia"}
                                """.formatted(idSeccion)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La sección está inactiva"));
    }

    private int crearSeccion() throws Exception {
        String respuesta = mockMvc.perform(post("/api/secciones")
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
        return Integer.parseInt(respuesta.replaceAll("(?s).*\"idSeccion\"\\s*:\\s*(\\d+).*", "$1"));
    }
}
