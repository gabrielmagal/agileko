package com.github.agileko.service;

import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.service.interfaces.UsuarioService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;


@SpringBootTest
@ActiveProfiles("test")
public class UsuarioServiceTest {

    @Autowired
    private UsuarioService usuarioService;

    private static final Pageable DEFAULT_PAGEABLE = PageRequest.of(0, 20);

    @Test
    void crud() {
        Assertions.assertEquals(0, usuarioService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setNome("Gabriel Almeida");
        usuarioDto.setSenha("testandosenha**");
        usuarioDto.setEmail("gabrielsidneimiranda@gmail.com");
        usuarioDto.setProfile(ProfileEnum.MEMBER);

        UsuarioResponseDto saved = usuarioService.save(usuarioDto);
        usuarioDto.setId(saved.getId());

        UsuarioResponseDto usuarioSalvo = usuarioService.findById(saved.getId());

        Assertions.assertNotNull(usuarioSalvo);
        Assertions.assertEquals(saved.getId(), usuarioSalvo.getId());
        Assertions.assertEquals("Gabriel Almeida",  usuarioSalvo.getNome());
        Assertions.assertEquals("gabrielsidneimiranda@gmail.com", usuarioSalvo.getEmail());
        Assertions.assertEquals(ProfileEnum.MEMBER, usuarioSalvo.getProfile());

        usuarioDto.setNome("Gabriel Almeida Nome Alterado");

        usuarioService.update(usuarioSalvo.getId(), usuarioDto);

        UsuarioResponseDto usuarioAtualizado = usuarioService.findById(usuarioSalvo.getId());

        Assertions.assertNotNull(usuarioAtualizado);
        Assertions.assertEquals("Gabriel Almeida Nome Alterado",  usuarioAtualizado.getNome());

        Assertions.assertEquals(1, usuarioService.findAll(DEFAULT_PAGEABLE).getTotalElements());

        usuarioService.delete(usuarioAtualizado.getId());

        Assertions.assertEquals(0, usuarioService.findAll(DEFAULT_PAGEABLE).getTotalElements());
    }
}
