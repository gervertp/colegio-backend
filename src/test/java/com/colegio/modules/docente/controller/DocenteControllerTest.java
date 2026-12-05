package com.colegio.modules.docente.controller;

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
class DocenteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creaActualizaYDesactivaLaFichaDelDocente() throws Exception {
        int idUsuario = crearUsuario("DOCENTE", "80111222", "docente.ficha@colegio.test");

        String respuesta = mockMvc.perform(post("/api/docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUsuario": %d,
                                  "especialidad": "Matemática",
                                  "gradoAcademico": "Licenciado",
                                  "telefono": "999111222"
                                }
                                """.formatted(idUsuario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dni").value("80111222"))
                .andExpect(jsonPath("$.especialidad").value("Matemática"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int idDocente = Integer.parseInt(respuesta.replaceAll("(?s).*\"idDocente\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(put("/api/docentes/" + idDocente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "especialidad": "Física",
                                  "gradoAcademico": "Magíster",
                                  "telefono": "900000111"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.especialidad").value("Física"))
                .andExpect(jsonPath("$.gradoAcademico").value("Magíster"));

        mockMvc.perform(delete("/api/docentes/" + idDocente))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/docentes/" + idDocente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    void rechazaAlumnoFichaDuplicadaYUsuarioInexistente() throws Exception {
        int idAlumno = crearUsuario("ALUMNO", "80111223", "alumno.nodocente@colegio.test");
        mockMvc.perform(post("/api/docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idUsuario": %d, "especialidad": "Historia"}
                                """.formatted(idAlumno)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El usuario debe tener el rol DOCENTE"));

        int idDocente = crearUsuario("DOCENTE", "80111224", "docente.duplicado@colegio.test");
        String ficha = """
                {"idUsuario": %d, "especialidad": "Historia"}
                """.formatted(idDocente);
        mockMvc.perform(post("/api/docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ficha))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ficha))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Ese usuario ya tiene una ficha de docente"));

        mockMvc.perform(post("/api/docentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idUsuario": 999999, "especialidad": "Historia"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Usuario no encontrado"));
    }

    private int crearUsuario(String rol, String dni, String email) throws Exception {
        String respuesta = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dni": "%s",
                                  "nombre": "Luis",
                                  "apellido": "Diaz",
                                  "email": "%s",
                                  "password": "clave1234",
                                  "nombreRol": "%s"
                                }
                                """.formatted(dni, email, rol)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return Integer.parseInt(respuesta.replaceAll("(?s).*\"idUsuario\"\\s*:\\s*(\\d+).*", "$1"));
    }
}
