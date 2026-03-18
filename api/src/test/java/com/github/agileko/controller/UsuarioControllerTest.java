package com.github.agileko.controller;

import com.github.agileko.AgilekoApplication;
import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.model.enums.ProfileEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = AgilekoApplication.class)
@ActiveProfiles("test")
public class UsuarioControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void crud() throws Exception {
        mockMvc.perform(get("/usuario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());

        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setNome("Gabriel Almeida");
        usuarioDto.setSenha("testandosenha**");
        usuarioDto.setEmail("gabrielsidneimiranda@gmail.com");
        usuarioDto.setProfile(ProfileEnum.MEMBER);

        MvcResult result = mockMvc.perform(post("/usuario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida"))
                .andReturn();

        UsuarioDto usuarioSalvo = objectMapper.readValue(result.getResponse().getContentAsString(), UsuarioDto.class);

        mockMvc.perform(get("/usuario/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioSalvo.getId()))
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida"))
                .andExpect(jsonPath("$.email").value("gabrielsidneimiranda@gmail.com"));

        usuarioSalvo.setNome("Gabriel Almeida Atualizado");
        usuarioSalvo.setEmail("gabriel.atualizado@gmail.com");
        usuarioSalvo.setSenha("novasenha123");

        mockMvc.perform(put("/usuario/{id}", usuarioSalvo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioSalvo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida Atualizado"))
                .andExpect(jsonPath("$.email").value("gabriel.atualizado@gmail.com"));

        mockMvc.perform(get("/usuario/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida Atualizado"))
                .andExpect(jsonPath("$.email").value("gabriel.atualizado@gmail.com"));

        mockMvc.perform(get("/usuario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(usuarioSalvo.getId()));

        mockMvc.perform(delete("/usuario/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/usuario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void get_DeveRetornarUsuario_QuandoIdExistir() throws Exception {
        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setNome("Gabriel Almeida");
        usuarioDto.setSenha("testandosenha**");
        usuarioDto.setEmail("gabrielsidneimiranda2@gmail.com");
        usuarioDto.setProfile(ProfileEnum.MEMBER);

        MvcResult result = mockMvc.perform(post("/usuario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioDto)))
                .andExpect(status().isOk())
                .andReturn();

        UsuarioDto usuarioSalvo = objectMapper.readValue(result.getResponse().getContentAsString(), UsuarioDto.class);

        mockMvc.perform(get("/usuario/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioSalvo.getId()))
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida"))
                .andExpect(jsonPath("$.email").value("gabrielsidneimiranda2@gmail.com"));

        mockMvc.perform(delete("/usuario/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void get_DeveRetornarBadRequest_QuandoIdNaoExistir() throws Exception {
        mockMvc.perform(get("/usuario/{id}", 999L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Usuário não encontrado com id: 999"));
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    void get_DeveRetornarBadRequest_QuandoUsuarioNaoExistirParaRemover() throws Exception {
        mockMvc.perform(delete("/usuario/{id}", 999L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Usuário não encontrado com id: 999"));
    }
}
