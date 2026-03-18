package com.github.agileko.model;

import com.github.agileko.model.enums.ProfileEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UsuarioEntityTest {
    @Test
    void criaEntidade() {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setProfile(ProfileEnum.MEMBER);
        usuario.setNome("Gabriel Almeida");
        usuario.setSenha("testandosenha**");
        usuario.setEmail("gabrielsidneimiranda@gmail.com");

        Assertions.assertEquals(1L, usuario.getId());
        Assertions.assertEquals(ProfileEnum.MEMBER, usuario.getProfile());
        Assertions.assertEquals("Gabriel Almeida", usuario.getNome());
        Assertions.assertEquals("testandosenha**", usuario.getSenha());
        Assertions.assertEquals("gabrielsidneimiranda@gmail.com", usuario.getEmail());
    }
}
