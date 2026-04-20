package com.github.agileko.controller;

import com.github.agileko.AgilekoApplication;
import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.ProjetoSettingsDto;
import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AgilekoApplication.class)
@ActiveProfiles("test")
public class ProjetoControllerTest {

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

        MvcResult resultUsuario = mockMvc.perform(post("/usuario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida"))
                .andReturn();

        usuarioDto = objectMapper.readValue(resultUsuario.getResponse().getContentAsString(), UsuarioDto.class);

        resultUsuario = mockMvc.perform(get("/usuario/{id}", usuarioDto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioDto.getId()))
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida"))
                .andExpect(jsonPath("$.email").value("gabrielsidneimiranda@gmail.com"))
                .andReturn();

        UsuarioResponseDto usuarioSalvo = objectMapper.readValue(resultUsuario.getResponse().getContentAsString(), UsuarioResponseDto.class);

        mockMvc.perform(get("/projeto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());

        ProjetoDto projetoDto = new ProjetoDto();
        projetoDto.setNome("Projeto Teste");
        projetoDto.setDescricao("Descrição de teste");
        projetoDto.setSettings(ProjetoSettingsDto.builder()
                .validarLimiteWip(false)
                .limiteWip(3)
                .build());

        MvcResult resultProjeto = mockMvc.perform(post("/projeto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projetoDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Projeto Teste"))
                .andExpect(jsonPath("$.descricao").value("Descrição de teste"))
                .andExpect(jsonPath("$.settings.validarLimiteWip").value(false))
                .andExpect(jsonPath("$.settings.limiteWip").value(3))
                .andReturn();

        ProjetoResponseDto projetoSalvo = objectMapper.readValue(resultProjeto.getResponse().getContentAsString(), ProjetoResponseDto.class);

        resultProjeto = mockMvc.perform(get("/projeto/{id}", projetoSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projetoSalvo.getId()))
                .andExpect(jsonPath("$.nome").value("Projeto Teste"))
                .andExpect(jsonPath("$.descricao").value("Descrição de teste"))
                .andExpect(jsonPath("$.settings.validarLimiteWip").value(false))
                .andReturn();

        projetoSalvo = objectMapper.readValue(resultProjeto.getResponse().getContentAsString(), ProjetoResponseDto.class);

        projetoSalvo.setNome("Projeto Teste Atualizado");
        projetoSalvo.setDescricao("Descrição de teste atualizada");

        mockMvc.perform(put("/projeto/{id}", projetoSalvo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projetoSalvo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Projeto Teste Atualizado"))
                .andExpect(jsonPath("$.descricao").value("Descrição de teste atualizada"))
                .andExpect(jsonPath("$.settings.validarLimiteWip").value(false));

        mockMvc.perform(get("/projeto/{id}", projetoSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Projeto Teste Atualizado"))
                .andExpect(jsonPath("$.descricao").value("Descrição de teste atualizada"))
                .andExpect(jsonPath("$.settings.limiteWip").value(3));

        mockMvc.perform(get("/projeto/{id}/settings", projetoSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.validarLimiteWip").value(false))
                .andExpect(jsonPath("$.limiteWip").value(3));

        mockMvc.perform(patch("/projeto/{id}/settings", projetoSalvo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ProjetoSettingsDto.builder()
                                .validarLimiteWip(true)
                                .limiteWip(6)
                                .validarTransicaoConcluidoParaTodo(false)
                                .build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.validarLimiteWip").value(true))
                .andExpect(jsonPath("$.limiteWip").value(6))
                .andExpect(jsonPath("$.validarTransicaoConcluidoParaTodo").value(false));

        mockMvc.perform(post("/projeto/{projetoId}/membros/{usuarioId}", projetoSalvo.getId(), usuarioSalvo.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        mockMvc.perform(get("/projeto/membro/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/projeto/{projetoId}/membros/{usuarioId}", projetoSalvo.getId(), usuarioSalvo.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        mockMvc.perform(get("/projeto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(projetoSalvo.getId()));

        mockMvc.perform(delete("/projeto/{id}", projetoSalvo.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/projeto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());

        mockMvc.perform(delete("/usuario/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk());
    }
}
