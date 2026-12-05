package com.colegio.modules.usuario.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.colegio.modules.alumno.repository.AlumnoRepository;
import com.colegio.modules.docente.repository.DocenteRepository;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import com.colegio.shared.exception.ReglaNegocioException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class RegistroAcademicoTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder passwords;
    @MockitoSpyBean AlumnoRepository alumnos;
    @MockitoSpyBean DocenteRepository docentes;

    private String cuerpo(String email, String nombre, String password, String ficha) {
        return """
                {"usuario":{"dni":"67901234","nombre":"%s","apellido":"Pérez",
                "email":"%s","password":%s},"ficha":%s}
                """.formatted(nombre, email, password, ficha);
    }

    @ParameterizedTest
    @ValueSource(strings = {"alumno", "docente"})
    void registraYEditaCuentaYFichaJuntasSinCambiarPasswordNiEstado(String tipo) throws Exception {
        String ruta = "/api/" + tipo + "s";
        String email = "unificado." + tipo + "@colegio.test";
        String respuesta = mvc.perform(post(ruta + "/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(email, "Lucía", "\"clave1234\"", "{\"dniApoderado\":\"12345678\",\"especialidad\":\"Matemática\",\"telefono\":\"999888777\"}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Lucía"))
                .andExpect(jsonPath("$.telefono").value("999888777"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        var usuario = usuarios.findByEmail(email).orElseThrow();
        assertEquals(tipo.toUpperCase(), usuario.getRol().getNombreRol());
        assertTrue(passwords.matches("clave1234", usuario.getPasswordHash()));
        String hash = usuario.getPasswordHash();
        usuario.setEstado(false);
        usuarios.saveAndFlush(usuario);
        String campo = tipo.equals("alumno") ? "idAlumno" : "idDocente";
        String id = respuesta.replaceAll("(?s).*\"" + campo + "\"\\s*:\\s*(\\d+).*", "$1");
        mvc.perform(put(ruta + "/" + id + "/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(email, "Lucía María", "null", "{\"dniApoderado\":\"12345678\",\"especialidad\":\"Matemática\",\"telefono\":\"911222333\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Lucía María"))
                .andExpect(jsonPath("$.telefono").value("911222333"))
                .andExpect(jsonPath("$.estado").value(false));
        assertEquals(hash, usuarios.findByEmail(email).orElseThrow().getPasswordHash());
        mvc.perform(put("/api/usuarios/" + usuario.getIdUsuario()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dni":"67901234","nombre":"Lucía","apellido":"Pérez","email":"%s",
                                "password":null,"nombreRol":"ADMIN","estado":true}
                                """.formatted(email)))
                .andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings = {"alumno", "docente"})
    void rechazaRegistroDuplicadoSinCrearOtraCuentaNiFicha(String tipo) throws Exception {
        String ruta = "/api/" + tipo + "s/registro";
        String email = "duplicado.unificado." + tipo + "@colegio.test";
        String datos = cuerpo(email, "Lucía", "\"clave1234\"", "{\"dniApoderado\":\"12345678\",\"especialidad\":\"Matemática\",\"telefono\":\"999888777\"}");
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos))
                .andExpect(status().isCreated());
        long totalUsuarios = usuarios.count();
        long totalFichas = tipo.equals("alumno") ? alumnos.count() : docentes.count();
        mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(datos))
                .andExpect(status().isConflict());
        assertEquals(totalUsuarios, usuarios.count());
        assertEquals(totalFichas, tipo.equals("alumno") ? alumnos.count() : docentes.count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"alumno", "docente"})
    void validaCuentaYFichaAntesDeGuardar(String tipo) throws Exception {
        String email = "invalido." + tipo + "@colegio.test";
        String ficha = tipo.equals("alumno") ? "{\"dniApoderado\":\"12345678\",\"especialidad\":\"Matemática\",\"telefono\":\"999888777\",\"fechaNacimiento\":\"2099-01-01\"}" : "{\"dniApoderado\":\"12345678\",\"especialidad\":\"Matemática\",\"telefono\":\"123456789012345678901\"}";
        mvc.perform(post("/api/" + tipo + "s/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(email, "Lucía", "\"clave1234\"", ficha)))
                .andExpect(status().isBadRequest());
        assertFalse(usuarios.existsByEmail(email));
        mvc.perform(post("/api/" + tipo + "s/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(email, "Lucía", "\"corta\"", "{}")))
                .andExpect(status().isBadRequest());
        assertFalse(usuarios.existsByEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"alumno", "docente"})
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void revierteLaCuentaSiFallaLaCreacionDeLaFicha(String tipo) throws Exception {
        var error = new ReglaNegocioException(HttpStatus.CONFLICT, "Fallo de ficha para comprobar rollback");
        if (tipo.equals("alumno")) doThrow(error).when(alumnos).saveAndFlush(any());
        else doThrow(error).when(docentes).saveAndFlush(any());
        String email = "rollback." + tipo + "@colegio.test";
        mvc.perform(post("/api/" + tipo + "s/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(email, "Lucía", "\"clave1234\"", "{\"dniApoderado\":\"12345678\",\"especialidad\":\"Matemática\",\"telefono\":\"999888777\"}")))
                .andExpect(status().isConflict());
        assertFalse(usuarios.existsByEmail(email));
    }
}
