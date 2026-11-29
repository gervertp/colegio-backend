package com.colegio.modules.usuario.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creaListaActualizaYDesactivaSinExponerLaContrasena() throws Exception {
        String cuerpo = """
                {
                  "dni": "45678912",
                  "nombre": "Ana",
                  "apellido": "Perez",
                  "email": "Ana.Perez@Colegio.test",
                  "password": "clave1234",
                  "nombreRol": "alumno"
                }
                """;

        String respuesta = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").isNumber())
                .andExpect(jsonPath("$.email").value("ana.perez@colegio.test"))
                .andExpect(jsonPath("$.nombreRol").value("ALUMNO"))
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = Integer.parseInt(respuesta.replaceAll("(?s).*\"idUsuario\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(get("/api/usuarios/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dni").value("45678912"));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.idUsuario == " + id + ")]").exists());

        String actualizacion = """
                {
                  "dni": "45678912",
                  "nombre": "Ana Maria",
                  "apellido": "Perez",
                  "email": "ana.perez@colegio.test",
                  "nombreRol": "DOCENTE",
                  "estado": true
                }
                """;

        mockMvc.perform(put("/api/usuarios/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(actualizacion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Maria"))
                .andExpect(jsonPath("$.nombreRol").value("DOCENTE"));

        mockMvc.perform(delete("/api/usuarios/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/usuarios/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    void rechazaDniInvalidoRolInexistenteYDuplicados() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dni": "12",
                                  "nombre": "Ana",
                                  "apellido": "Perez",
                                  "email": "ana@colegio.test",
                                  "password": "clave1234",
                                  "nombreRol": "ALUMNO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.dni").value("El DNI debe tener 8 dígitos"));

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dni": "87654321",
                                  "nombre": "Luis",
                                  "apellido": "Diaz",
                                  "email": "luis@colegio.test",
                                  "password": "clave1234",
                                  "nombreRol": "RECTOR"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El rol no existe"));

        String valido = """
                {
                  "dni": "11223344",
                  "nombre": "Luis",
                  "apellido": "Diaz",
                  "email": "luis@colegio.test",
                  "password": "clave1234",
                  "nombreRol": "ADMIN"
                }
                """;
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valido))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valido))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("El DNI ya está registrado"));

        mockMvc.perform(get("/api/usuarios/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Usuario no encontrado"));
    }
}
