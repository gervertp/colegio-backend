package com.colegio.modules.seccion.controller;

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
class SeccionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creaActualizaYDesactivaUnaSeccion() throws Exception {
        String respuesta = mockMvc.perform(post("/api/secciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreSeccion": "A",
                                  "nivel": "PRIMARIA",
                                  "periodoAcademico": "2026-I",
                                  "capacidadMaxima": 30
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreSeccion").value("A"))
                .andExpect(jsonPath("$.nivel").value("PRIMARIA"))
                .andExpect(jsonPath("$.periodoAcademico").value("2026-I"))
                .andExpect(jsonPath("$.capacidadMaxima").value(30))
                .andExpect(jsonPath("$.estado").value(true))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = Integer.parseInt(respuesta.replaceAll("(?s).*\"idSeccion\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(get("/api/secciones/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacidadMaxima").value(30));

        mockMvc.perform(put("/api/secciones/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreSeccion": "B",
                                  "nivel": "SECUNDARIA",
                                  "periodoAcademico": "2026-I",
                                  "capacidadMaxima": 25,
                                  "estado": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreSeccion").value("B"))
                .andExpect(jsonPath("$.nivel").value("SECUNDARIA"))
                .andExpect(jsonPath("$.capacidadMaxima").value(25));

        mockMvc.perform(delete("/api/secciones/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/secciones/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    void rechazaCapacidadInvalidaYSeccionInexistente() throws Exception {
        mockMvc.perform(post("/api/secciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreSeccion": "A",
                                  "nivel": "PRIMARIA",
                                  "periodoAcademico": "2026-I",
                                  "capacidadMaxima": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.capacidadMaxima").value("La capacidad máxima debe ser al menos 1"));

        mockMvc.perform(get("/api/secciones/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Sección no encontrada"));
    }
}
