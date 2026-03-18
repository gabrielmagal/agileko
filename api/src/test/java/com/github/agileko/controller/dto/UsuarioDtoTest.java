package com.github.agileko.controller.dto;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UsuarioDtoTest {
    @Test
    void criaDto() {
        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setId(1L);
        usuarioDto.setNome("Gabriel Almeida");
        usuarioDto.setSenha("testandosenha**");
        usuarioDto.setEmail("gabrielsidneimiranda@gmail.com");

        Assertions.assertEquals(1L, usuarioDto.getId());
        Assertions.assertEquals("Gabriel Almeida", usuarioDto.getNome());
        Assertions.assertEquals("testandosenha**", usuarioDto.getSenha());
        Assertions.assertEquals("gabrielsidneimiranda@gmail.com", usuarioDto.getEmail());
    }
}
