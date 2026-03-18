package com.github.agileko.model;

import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TarefaEntityTest {

    @Test
    void criaEntidade() {
        ProjetoEntity projeto = new ProjetoEntity();
        projeto.setId(1L);
        projeto.setNome("Projeto Teste");

        TarefaEntity tarefa = new TarefaEntity();
        tarefa.setId(1L);
        tarefa.setTitulo("Tarefa de Teste");
        tarefa.setDescricao("Descrição da tarefa de teste");
        tarefa.setStatus(StatusEnum.TODO);
        tarefa.setPrioridade(PrioridadeEnum.HIGH);
        tarefa.setProjeto(projeto);

        Assertions.assertEquals(1L, tarefa.getId());
        Assertions.assertEquals("Tarefa de Teste", tarefa.getTitulo());
        Assertions.assertEquals("Descrição da tarefa de teste", tarefa.getDescricao());
        Assertions.assertEquals(StatusEnum.TODO, tarefa.getStatus());
        Assertions.assertEquals(PrioridadeEnum.HIGH, tarefa.getPrioridade());
        Assertions.assertEquals(projeto, tarefa.getProjeto());

        Assertions.assertNotNull(tarefa.toDto());
    }

    @Test
    void testaTodosStatus() {
        TarefaEntity tarefa = new TarefaEntity();
        
        tarefa.setStatus(StatusEnum.TODO);
        Assertions.assertEquals(StatusEnum.TODO, tarefa.getStatus());
        
        tarefa.setStatus(StatusEnum.IN_PROGRESS);
        Assertions.assertEquals(StatusEnum.IN_PROGRESS, tarefa.getStatus());
        
        tarefa.setStatus(StatusEnum.DONE);
        Assertions.assertEquals(StatusEnum.DONE, tarefa.getStatus());
    }

    @Test
    void testaTodasPrioridades() {
        TarefaEntity tarefa = new TarefaEntity();
        
        tarefa.setPrioridade(PrioridadeEnum.LOW);
        Assertions.assertEquals(PrioridadeEnum.LOW, tarefa.getPrioridade());
        
        tarefa.setPrioridade(PrioridadeEnum.MEDIUM);
        Assertions.assertEquals(PrioridadeEnum.MEDIUM, tarefa.getPrioridade());
        
        tarefa.setPrioridade(PrioridadeEnum.HIGH);
        Assertions.assertEquals(PrioridadeEnum.HIGH, tarefa.getPrioridade());
        
        tarefa.setPrioridade(PrioridadeEnum.CRITICAL);
        Assertions.assertEquals(PrioridadeEnum.CRITICAL, tarefa.getPrioridade());
    }
}

