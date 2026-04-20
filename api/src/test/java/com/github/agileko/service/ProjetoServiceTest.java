package com.github.agileko.service;

import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.ProjetoSettingsDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.service.interfaces.ProjetoService;
import com.github.agileko.service.interfaces.UsuarioService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
public class ProjetoServiceTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ProjetoService projetoService;

    private static final Pageable DEFAULT_PAGEABLE = PageRequest.of(0, 20);

    @Test
    void crud() {
        Assertions.assertEquals(0, usuarioService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setNome("Gabriel Almeida");
        usuarioDto.setSenha("testandosenha**");
        usuarioDto.setEmail("gabrielsidneimiranda@gmail.com");
        usuarioDto.setProfile(ProfileEnum.MEMBER);

        UsuarioResponseDto usuarioCriado = usuarioService.save(usuarioDto);
        usuarioDto.setId(usuarioCriado.getId());

        Assertions.assertEquals(0, projetoService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        ProjetoDto projetoDto = new ProjetoDto();
        projetoDto.setNome("Projeto Teste");
        projetoDto.setDescricao("Descrição do projeto de teste");
        projetoDto.setMembros(List.of(usuarioDto));
        projetoDto.setSettings(ProjetoSettingsDto.builder()
                .validarLimiteWip(false)
                .limiteWip(3)
                .build());

        ProjetoResponseDto saved = projetoService.save(projetoDto);

        Assertions.assertNotNull(saved);
        Assertions.assertNotNull(saved.getId());
        Assertions.assertEquals("Projeto Teste", saved.getNome());
        Assertions.assertEquals("Descrição do projeto de teste", saved.getDescricao());
        Assertions.assertNotNull(saved.getSettings());
        Assertions.assertFalse(saved.getSettings().getValidarLimiteWip());
        Assertions.assertEquals(3, saved.getSettings().getLimiteWip());

        ProjetoResponseDto finalSaved = saved;
        UsuarioDto finalUsuarioDto = usuarioDto;

        Assertions.assertThrows(RuntimeException.class, () ->
            projetoService.removerMembro(4498L, finalUsuarioDto.getId())
        );

        Assertions.assertThrows(RuntimeException.class, () ->
                projetoService.removerMembro(finalSaved.getId(), 4555L)
        );

        Assertions.assertThrows(RuntimeException.class, () ->
                projetoService.adicionarMembro(4498L, finalUsuarioDto.getId())
        );

        Assertions.assertThrows(RuntimeException.class, () ->
                projetoService.adicionarMembro(finalSaved.getId(), 4555L)
        );

        projetoService.adicionarMembro(saved.getId(), usuarioDto.getId());

        saved = projetoService.findByMembro(usuarioDto.getId()).getFirst();

        saved.setNome("Projeto Teste Alterado");

        projetoService.update(saved.getId(), saved.toDto());

        ProjetoResponseDto projetoAtualizado = projetoService.findById(saved.getId());

        Assertions.assertNotNull(projetoAtualizado);
        Assertions.assertEquals("Projeto Teste Alterado",  projetoAtualizado.getNome());
        Assertions.assertFalse(projetoAtualizado.getSettings().getValidarLimiteWip());

        ProjetoSettingsDto settingsAtualizadas = projetoService.updateSettings(saved.getId(), ProjetoSettingsDto.builder()
                .validarLimiteWip(true)
                .limiteWip(7)
                .validarTransicaoConcluidoParaTodo(false)
                .build());

        Assertions.assertTrue(settingsAtualizadas.getValidarLimiteWip());
        Assertions.assertEquals(7, settingsAtualizadas.getLimiteWip());
        Assertions.assertFalse(settingsAtualizadas.getValidarTransicaoConcluidoParaTodo());

        ProjetoSettingsDto settingsBuscadas = projetoService.findSettingsByProjetoId(saved.getId());
        Assertions.assertEquals(7, settingsBuscadas.getLimiteWip());
        Assertions.assertFalse(settingsBuscadas.getValidarTransicaoConcluidoParaTodo());

        Assertions.assertEquals(1, projetoService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        projetoService.removerMembro(saved.getId(), usuarioDto.getId());

        projetoService.delete(projetoAtualizado.getId());

        Assertions.assertEquals(0, projetoService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        usuarioService.delete(usuarioDto.getId());
    }
}
