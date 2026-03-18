package com.github.agileko.controller;

import com.github.agileko.AgilekoApplication;
import com.github.agileko.controller.dto.LoginRequest;
import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.service.interfaces.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = AgilekoApplication.class)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class AuthControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UsuarioService usuarioService;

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
    void login_DeveRetornarToken_QuandoCredenciaisValidas() throws Exception {
        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setNome("Teste Login");
        usuarioDto.setSenha("senhasegura123");
        usuarioDto.setEmail("testelogin@test.com");
        usuarioDto.setProfile(ProfileEnum.MEMBER);
        usuarioService.save(usuarioDto);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("testelogin@test.com");
        loginRequest.setSenha("senhasegura123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.nome").value("Teste Login"))
                .andExpect(jsonPath("$.email").value("testelogin@test.com"))
                .andExpect(jsonPath("$.profile").value("MEMBER"));
    }

    @Test
    void login_DeveRetornarUnauthorized_QuandoCredenciaisInvalidas() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("naoexiste@test.com");
        loginRequest.setSenha("senhaerrada");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_DeveRetornarBadRequest_QuandoEmailInvalido() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("emailinvalido");
        loginRequest.setSenha("senhasegura123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }
}


