package com.github.agileko.service;

import com.github.agileko.controller.dto.*;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.service.interfaces.ProjetoService;
import com.github.agileko.service.interfaces.TarefaService;
import com.github.agileko.service.interfaces.UsuarioService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashSet;

@SpringBootTest
@ActiveProfiles("test")
public class TarefaServiceTest {

    @Autowired
    private TarefaService tarefaService;

    @Autowired
    private ProjetoService projetoService;

    @Autowired
    private UsuarioService usuarioService;

    private static final Pageable DEFAULT_PAGEABLE = PageRequest.of(0, 20);

    @Test
    void crud() {
        Assertions.assertEquals(0, usuarioService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setProfile(ProfileEnum.MEMBER);
        usuarioDto.setNome("Gabriel Almeida");
        usuarioDto.setSenha("testandosenha**");
        usuarioDto.setEmail("gabrielsidneimiranda@gmail.com");

        UsuarioDto usuarioSecundario = new UsuarioDto();
        usuarioSecundario.setProfile(ProfileEnum.MEMBER);
        usuarioSecundario.setNome("Gabriel Miranda Secundario");
        usuarioSecundario.setSenha("testandousuario2**");
        usuarioSecundario.setEmail("gabrielmiranda@gmail.com");

        UsuarioResponseDto usuarioCriado = usuarioService.save(usuarioDto);
        UsuarioResponseDto usuarioSecundarioCriado = usuarioService.save(usuarioSecundario);

        Assertions.assertEquals(2, usuarioService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        Assertions.assertEquals(0, projetoService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        HashSet<UsuarioEntity> membros = new HashSet<>();
        membros.add(usuarioCriado.toEntity());

        ProjetoEntity projeto = new ProjetoEntity();
        projeto.setNome("Projeto Teste");
        projeto.setDescricao("Descrição de Teste");
        projeto.setMembros(membros);

        ProjetoResponseDto projetoSaved = projetoService.save(projeto.toDto());

        Assertions.assertEquals(1, projetoService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        TarefaDto tarefaDto = new TarefaDto();
        tarefaDto.setTitulo("Tarefa de Teste");
        tarefaDto.setDescricao("Descrição da tarefa de teste");
        tarefaDto.setStatus(StatusEnum.TODO);
        tarefaDto.setPrioridade(PrioridadeEnum.HIGH);
        tarefaDto.setProjetoId(projetoSaved.getId());
        tarefaDto.setResponsavelId(usuarioCriado.getId());

        Assertions.assertEquals(0, tarefaService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        TarefaResponseDto saved = tarefaService.save(tarefaDto);

        TarefaResponseDto tarefaSalva = tarefaService.findById(saved.getId());

        Assertions.assertNotNull(tarefaSalva.getId());
        Assertions.assertEquals("Tarefa de Teste", tarefaSalva.getTitulo());
        Assertions.assertEquals("Descrição da tarefa de teste", tarefaSalva.getDescricao());
        Assertions.assertEquals(StatusEnum.TODO, tarefaSalva.getStatus());
        Assertions.assertEquals(PrioridadeEnum.HIGH, tarefaSalva.getPrioridade());
        Assertions.assertNotNull(tarefaSalva.getProjeto().getId());

        Assertions.assertThrows(RuntimeException.class, () ->
            tarefaService.findById(999L)
        );

        tarefaSalva = tarefaService.findByProjeto(projetoSaved.getId()).getFirst();

        Assertions.assertNotNull(tarefaSalva.getId());

        tarefaSalva = tarefaService.findByResponsavel(usuarioCriado.getId()).getFirst();

        Assertions.assertEquals(usuarioCriado.getNome(), tarefaSalva.getResponsavel().getNome());

        tarefaSalva = tarefaService.findByProjetoAndStatus(projetoSaved.getId(), StatusEnum.TODO).getFirst();

        Assertions.assertEquals(projetoSaved.getId(), tarefaSalva.getProjeto().getId());
        Assertions.assertEquals(StatusEnum.TODO, tarefaSalva.getStatus());

        tarefaService.atualizarStatus(tarefaSalva.getId(), StatusEnum.IN_PROGRESS);

        tarefaSalva = tarefaService.findById(tarefaSalva.getId());

        Assertions.assertEquals(StatusEnum.IN_PROGRESS, tarefaSalva.getStatus());

        projetoService.adicionarMembro(projetoSaved.getId(), usuarioSecundarioCriado.getId());

        tarefaService.atribuirResponsavel(tarefaSalva.getId(), usuarioSecundarioCriado.getId());

        tarefaSalva = tarefaService.findById(tarefaSalva.getId());

        Assertions.assertEquals("Gabriel Miranda Secundario", tarefaSalva.getResponsavel().getNome());

        tarefaService.atribuirResponsavel(tarefaSalva.getId(), usuarioCriado.getId());

        tarefaSalva = tarefaService.findById(tarefaSalva.getId());

        Assertions.assertEquals("Gabriel Almeida", tarefaSalva.getResponsavel().getNome());

        tarefaSalva.setTitulo("Tarefa Alterada");

        tarefaService.update(tarefaSalva.getId(), tarefaSalva.toDto());

        TarefaResponseDto tarefaAtualizada = tarefaService.findById(tarefaSalva.getId());

        Assertions.assertNotNull(tarefaAtualizada);
        Assertions.assertEquals("Tarefa Alterada",  tarefaAtualizada.getTitulo());

        Assertions.assertEquals(1, tarefaService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        tarefaService.delete(tarefaAtualizada.getId());

        Assertions.assertEquals(0, tarefaService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        projetoService.delete(projetoSaved.getId());
        usuarioService.delete(usuarioCriado.getId());
        usuarioService.delete(usuarioSecundarioCriado.getId());
    }

    @Test
    void devePermitirMoverDeDoneParaTodoQuandoConfiguracaoDoProjetoDesabilitarRegra() {
        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setProfile(ProfileEnum.MEMBER);
        usuarioDto.setNome("Usuário Configurável");
        usuarioDto.setSenha("senhaforte123**");
        usuarioDto.setEmail("configuravel@test.com");

        UsuarioResponseDto usuarioCriado = usuarioService.save(usuarioDto);

        ProjetoDto projetoDto = new ProjetoDto();
        projetoDto.setNome("Projeto Configurável");
        projetoDto.setDescricao("Projeto com regras customizadas");
        projetoDto.setMembrosIds(java.util.Set.of(usuarioCriado.getId()));
        projetoDto.setSettings(ProjetoSettingsDto.builder()
                .validarTransicaoConcluidoParaTodo(false)
                .build());

        ProjetoResponseDto projetoSalvo = projetoService.save(projetoDto);

        TarefaDto tarefaDto = new TarefaDto();
        tarefaDto.setTitulo("Tarefa Configurável");
        tarefaDto.setDescricao("Fluxo flexível");
        tarefaDto.setStatus(StatusEnum.TODO);
        tarefaDto.setPrioridade(PrioridadeEnum.HIGH);
        tarefaDto.setProjetoId(projetoSalvo.getId());
        tarefaDto.setResponsavelId(usuarioCriado.getId());

        TarefaResponseDto tarefaSalva = tarefaService.save(tarefaDto);

        tarefaService.atualizarStatus(tarefaSalva.getId(), StatusEnum.IN_PROGRESS);
        tarefaService.atualizarStatus(tarefaSalva.getId(), StatusEnum.DONE);
        tarefaService.atualizarStatus(tarefaSalva.getId(), StatusEnum.TODO);

        TarefaResponseDto tarefaAtualizada = tarefaService.findById(tarefaSalva.getId());
        Assertions.assertEquals(StatusEnum.TODO, tarefaAtualizada.getStatus());

        tarefaService.delete(tarefaSalva.getId());
        projetoService.delete(projetoSalvo.getId());
        usuarioService.delete(usuarioCriado.getId());
    }
}
