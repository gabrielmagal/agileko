package com.github.agileko.controller;

import com.github.agileko.AgilekoApplication;
import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.model.enums.StatusEnum;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AgilekoApplication.class)
@ActiveProfiles("test")
public class TarefaControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;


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

        UsuarioDto usuarioCriadoDto = new UsuarioDto();
        usuarioCriadoDto.setNome("Gabriel Almeida");
        usuarioCriadoDto.setSenha("testandosenha**");
        usuarioCriadoDto.setEmail("gabrielsidneimiranda@gmail.com");
        usuarioCriadoDto.setProfile(ProfileEnum.MEMBER);

        UsuarioDto usuarioSecundarioDto = new UsuarioDto();
        usuarioSecundarioDto.setNome("Gabriel Miranda");
        usuarioSecundarioDto.setSenha("miranda**");
        usuarioSecundarioDto.setEmail("gabrielmiranda@gmail.com");
        usuarioSecundarioDto.setProfile(ProfileEnum.MEMBER);

        MvcResult resultUsuario = mockMvc.perform(post("/usuario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioCriadoDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida"))
                .andReturn();

        usuarioCriadoDto = objectMapper.readValue(resultUsuario.getResponse().getContentAsString(), UsuarioDto.class);

        resultUsuario = mockMvc.perform(get("/usuario/{id}", usuarioCriadoDto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioCriadoDto.getId()))
                .andExpect(jsonPath("$.nome").value("Gabriel Almeida"))
                .andExpect(jsonPath("$.email").value("gabrielsidneimiranda@gmail.com"))
                .andReturn();

        UsuarioResponseDto usuarioCriadoSalvo = objectMapper.readValue(resultUsuario.getResponse().getContentAsString(), UsuarioResponseDto.class);

        resultUsuario = mockMvc.perform(post("/usuario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioSecundarioDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Gabriel Miranda"))
                .andReturn();

        usuarioSecundarioDto = objectMapper.readValue(resultUsuario.getResponse().getContentAsString(), UsuarioDto.class);

        resultUsuario = mockMvc.perform(get("/usuario/{id}", usuarioSecundarioDto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioSecundarioDto.getId()))
                .andExpect(jsonPath("$.nome").value("Gabriel Miranda"))
                .andReturn();

        UsuarioResponseDto usuarioSecundarioSalvo = objectMapper.readValue(resultUsuario.getResponse().getContentAsString(), UsuarioResponseDto.class);

        mockMvc.perform(get("/projeto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());

        List<UsuarioDto> membros = new ArrayList<>();
        membros.add(usuarioCriadoDto);

        ProjetoDto projetoDto = new ProjetoDto();
        projetoDto.setNome("Projeto Teste");
        projetoDto.setDescricao("Descrição de teste");
        projetoDto.setMembros(membros);

        MvcResult resultProjeto = mockMvc.perform(post("/projeto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projetoDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Projeto Teste"))
                .andExpect(jsonPath("$.descricao").value("Descrição de teste"))
                .andReturn();

        ProjetoResponseDto projetoSalvo = objectMapper.readValue(resultProjeto.getResponse().getContentAsString(), ProjetoResponseDto.class);

        resultProjeto = mockMvc.perform(get("/projeto/{id}", projetoSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projetoSalvo.getId()))
                .andExpect(jsonPath("$.nome").value("Projeto Teste"))
                .andExpect(jsonPath("$.descricao").value("Descrição de teste"))
                .andReturn();

        projetoSalvo = objectMapper.readValue(resultProjeto.getResponse().getContentAsString(), ProjetoResponseDto.class);

        mockMvc.perform(get("/tarefa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());

        TarefaDto tarefaDto = new TarefaDto();
        tarefaDto.setTitulo("Tarefa de Teste");
        tarefaDto.setDescricao("Descrição da tarefa de teste");
        tarefaDto.setStatus(StatusEnum.TODO);
        tarefaDto.setPrioridade(PrioridadeEnum.HIGH);
        tarefaDto.setPrazo(LocalDate.now().plusDays(7));
        tarefaDto.setProjetoId(projetoSalvo.getId());
        tarefaDto.setResponsavelId(usuarioCriadoSalvo.getId());

        MvcResult resultTarefa = mockMvc.perform(post("/tarefa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tarefaDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.titulo").value("Tarefa de Teste"))
                .andReturn();

        TarefaResponseDto tarefaResponseDto = objectMapper.readValue(resultTarefa.getResponse().getContentAsString(), TarefaResponseDto.class);

        resultTarefa = mockMvc.perform(get("/tarefa/{id}", tarefaResponseDto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.titulo").value("Tarefa de Teste"))
                .andReturn();

        TarefaResponseDto tarefaSalva = objectMapper.readValue(resultTarefa.getResponse().getContentAsString(), TarefaResponseDto.class);

        tarefaDto.setTitulo("Tarefa de Teste Atualizada");

        mockMvc.perform(put("/tarefa/{id}", tarefaSalva.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tarefaDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Tarefa de Teste Atualizada"));

        mockMvc.perform(get("/tarefa/{id}", tarefaSalva.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Tarefa de Teste Atualizada"));

        mockMvc.perform(get("/tarefa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(tarefaSalva.getId()));

        mockMvc.perform(post("/projeto/{projetoId}/membros/{usuarioId}", projetoSalvo.getId(), usuarioSecundarioSalvo.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/tarefa/{id}/responsavel", tarefaSalva.getId())
                        .param("responsavelId", usuarioSecundarioSalvo.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/tarefa/{id}/responsavel", tarefaSalva.getId())
                        .param("responsavelId", usuarioCriadoSalvo.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/projeto/{id}", projetoSalvo.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/responsavel/{id}", usuarioCriadoSalvo.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/projeto/{id}/relatorio", projetoSalvo.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/projeto/{id}/status/{status}", projetoSalvo.getId(), StatusEnum.TODO))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/buscar")
                        .param("texto", tarefaSalva.getTitulo()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("texto", tarefaSalva.getTitulo()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("status", StatusEnum.TODO.name()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("prioridade", PrioridadeEnum.HIGH.name()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("projetoId", projetoSalvo.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("dataCriacaoInicio", tarefaSalva.getDataCriacao().minusMinutes(10).toString())
                        .param("dataCriacaoFim", tarefaSalva.getDataCriacao().plusMinutes(10).toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("prazoInicio", tarefaSalva.getPrazo().minusDays(1).toString())
                        .param("prazoFim", tarefaSalva.getPrazo().plusDays(1).toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("ordenarPor", "titulo"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tarefa/filtrar")
                        .param("direcao", "ASC"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/tarefa/{id}/status", tarefaSalva.getId())
                        .param("status", StatusEnum.IN_PROGRESS.name()))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/tarefa/{id}", tarefaSalva.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/tarefa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());

        mockMvc.perform(delete("/projeto/{id}", projetoSalvo.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/usuario/{id}", usuarioCriadoSalvo.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/usuario/{id}", usuarioSecundarioDto.getId()))
                .andExpect(status().isOk());
    }
}
