package com.colegio.modules.alumno.controller;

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
class AlumnoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creaActualizaYDesactivaLaFichaDelAlumno() throws Exception {
        int idUsuario = crearUsuario("ALUMNO", "70111222", "alumno.ficha@colegio.test");

        String respuesta = mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUsuario": %d,
                                  "dniApoderado": "12345678",
                                  "telefono": "999888777",
                                  "fechaNacimiento": "2010-05-20"
                                }
                                """.formatted(idUsuario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dni").value("70111222"))
                .andExpect(jsonPath("$.nombre").value("Ana"))
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int idAlumno = Integer.parseInt(respuesta.replaceAll("(?s).*\"idAlumno\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(get("/api/alumnos/" + idAlumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dniApoderado").value("12345678"));

        mockMvc.perform(put("/api/alumnos/" + idAlumno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dniApoderado": "87654321",
                                  "telefono": "900111222",
                                  "fechaNacimiento": "2010-05-20"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dniApoderado").value("87654321"))
                .andExpect(jsonPath("$.telefono").value("900111222"));

        mockMvc.perform(delete("/api/alumnos/" + idAlumno))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/alumnos/" + idAlumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    void rechazaUsuarioQueNoEsAlumnoFechaFuturaYFichaDuplicada() throws Exception {
        int idDocente = crearUsuario("DOCENTE", "70111223", "docente.ficha@colegio.test");

        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUsuario": %d,
                                  "dniApoderado": "12345678",
                                  "telefono": "999888777",
                                  "fechaNacimiento": "2099-01-01"
                                }
                                """.formatted(idDocente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.fechaNacimiento").value("La fecha de nacimiento no puede ser futura"));

        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idUsuario": %d, "dniApoderado": "12345678", "telefono": "999888777"}
                                """.formatted(idDocente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El usuario debe tener el rol ALUMNO"));

        int idAlumno = crearUsuario("ALUMNO", "70111224", "alumno.duplicado@colegio.test");
        String ficha = """
                {"idUsuario": %d, "dniApoderado": "11112222", "telefono": "999888777"}
                """.formatted(idAlumno);
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ficha))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ficha))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Ese usuario ya tiene una ficha de alumno"));

        mockMvc.perform(get("/api/alumnos/999999"))
                .andExpect(status().isNotFound());
    }

    private int crearUsuario(String rol, String dni, String email) throws Exception {
        String respuesta = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dni": "%s",
                                  "nombre": "Ana",
                                  "apellido": "Perez",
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
