package com.colegio.modules.auth.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.colegio.modules.usuario.entity.Rol;
import com.colegio.modules.usuario.entity.Usuario;
import com.colegio.modules.usuario.repository.RolRepository;
import com.colegio.modules.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void loginEntregaTokenYElRolLimitaElAcceso() throws Exception {
        crearUsuario("ALUMNO", "80808081", "alumno.login@colegio.test", true);
        crearUsuario("ADMIN", "80808082", "admin.login@colegio.test", true);

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Sesión no válida"));

        String alumno = login("alumno.login@colegio.test");
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + alumno))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("No tienes permiso para esta operación"));

        String admin = login("admin.login@colegio.test");
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
    }

    @Test
    void rechazaContrasenaIncorrectaYUsuarioInactivo() throws Exception {
        crearUsuario("ADMIN", "80808083", "inactivo.login@colegio.test", false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "nadie@colegio.test", "password": "clave1234"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Correo o contraseña incorrectos"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "inactivo.login@colegio.test", "password": "clave1234"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("El usuario está inactivo"));
    }

    private String login(String email) throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "clave1234"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.rol").isNotEmpty())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return respuesta.replaceAll("(?s).*\"token\"\\s*:\\s*\"([^\"]+)\".*", "$1");
    }

    private void crearUsuario(String nombreRol, String dni, String email, boolean estado) {
        Rol rol = rolRepository.findByNombreRol(nombreRol).orElseThrow();
        Usuario usuario = new Usuario();
        usuario.setDni(dni);
        usuario.setNombre("Ada");
        usuario.setApellido("Lopez");
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode("clave1234"));
        usuario.setEstado(estado);
        usuario.setRol(rol);
        usuarioRepository.saveAndFlush(usuario);
    }
}
