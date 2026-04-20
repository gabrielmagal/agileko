package com.github.agileko.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ProjetoEntityTest {

    @Test
    void criaEntidade() {
        ProjetoEntity projeto = new ProjetoEntity();
        projeto.setId(1L);
        projeto.setNome("Projeto Teste");
        projeto.setDescricao("Descrição do projeto de teste");

        Assertions.assertEquals(1L, projeto.getId());
        Assertions.assertEquals("Projeto Teste", projeto.getNome());
        Assertions.assertEquals("Descrição do projeto de teste", projeto.getDescricao());
        Assertions.assertNotNull(projeto.getMembros());
        Assertions.assertNotNull(projeto.getSettings());
        Assertions.assertTrue(projeto.getSettings().isValidarLimiteWip());
    }
}

