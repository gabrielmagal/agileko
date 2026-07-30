package com.github.agileko.service;

import com.github.agileko.controller.dto.RelatorioProjetoDto;
import com.github.agileko.controller.dto.TarefaFiltroDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.exception.ProjetoNaoEncontradoException;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.repository.BoardColunaRepository;
import com.github.agileko.repository.ProjetoRepository;
import com.github.agileko.repository.TarefaRepository;
import com.github.agileko.service.interfaces.BoardColunaService;
import com.github.agileko.service.validator.TarefaValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaServiceWithMocksTest {

    private static final Pageable DEFAULT_PAGEABLE = PageRequest.of(0, 20);

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private TarefaValidator tarefaValidator;

    @Mock
    private BoardColunaRepository colunaRepository;

    @Mock
    private BoardColunaService boardColunaService;

    @InjectMocks
    private TarefaServiceImpl tarefaService;

    private ProjetoEntity projeto;
    private UsuarioEntity responsavel;
    private TarefaEntity tarefa1;
    private TarefaEntity tarefa2;
    private TarefaEntity tarefa3;

    @BeforeEach
    void setUp() {
        projeto = ProjetoEntity.builder()
                .id(1L)
                .nome("Projeto Teste")
                .build();

        responsavel = UsuarioEntity.builder()
                .id(1L)
                .nome("Responsável Teste")
                .email("responsavel@teste.com")
                .build();

        tarefa1 = TarefaEntity.builder()
                .id(1L)
                .titulo("Tarefa 1")
                .descricao("Descrição 1")
                .status(StatusEnum.TODO)
                .prioridade(PrioridadeEnum.HIGH)
                .projeto(projeto)
                .responsavel(responsavel)
                .prazo(LocalDate.now().plusDays(5))
                .build();

        tarefa2 = TarefaEntity.builder()
                .id(2L)
                .titulo("Tarefa 2")
                .descricao("Descrição 2")
                .status(StatusEnum.IN_PROGRESS)
                .prioridade(PrioridadeEnum.LOW)
                .projeto(projeto)
                .responsavel(responsavel)
                .prazo(LocalDate.now().plusDays(10))
                .build();

        tarefa3 = TarefaEntity.builder()
                .id(3L)
                .titulo("Tarefa 3")
                .descricao("Descrição 3")
                .status(StatusEnum.DONE)
                .prioridade(PrioridadeEnum.CRITICAL)
                .projeto(projeto)
                .prazo(LocalDate.now().minusDays(2))
                .build();
    }

    @Test
    void buscarComFiltros_quandoSemFiltros_deveRetornarTodasTarefas() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder().build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa1, tarefa2, tarefa3)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(3, resultado.getTotalElements());
        verify(tarefaRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void buscarComFiltros_quandoFiltrarPorStatus_deveRetornarTarefasComStatusCorreto() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .status(StatusEnum.TODO)
                .build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa1)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("Tarefa 1", resultado.getContent().get(0).getTitulo());
    }

    @Test
    void buscarComFiltros_quandoFiltrarPorPrioridade_deveRetornarTarefasComPrioridadeCorreta() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .prioridade(PrioridadeEnum.CRITICAL)
                .build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa3)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("Tarefa 3", resultado.getContent().get(0).getTitulo());
    }

    @Test
    void buscarComFiltros_quandoFiltrarPorResponsavel_deveRetornarTarefasDoResponsavel() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .responsavelId(1L)
                .build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa1, tarefa2)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(2, resultado.getTotalElements());
    }

    @Test
    void buscarComFiltros_quandoFiltrarPorRangeDeData_deveRetornarTarefasNoPeriodo() {
        LocalDate inicio = LocalDate.now().minusDays(1);
        LocalDate fim = LocalDate.now().plusDays(7);

        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .prazoInicio(inicio)
                .prazoFim(fim)
                .build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa1)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
    }

    @Test
    void buscarComFiltros_quandoOrdenarPorPrioridade_devePassarOrdenacaoCorreta() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .ordenarPor("prioridade")
                .direcao("ASC")
                .build();

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        when(tarefaRepository.findAll(any(Specification.class), pageableCaptor.capture()))
                .thenReturn(new PageImpl<>(List.of(tarefa2, tarefa1, tarefa3)));

        tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        Pageable capturedPageable = pageableCaptor.getValue();
        Sort capturedSort = capturedPageable.getSort();
        assertTrue(capturedSort.toString().contains("prioridade"));
        assertTrue(capturedSort.toString().contains("ASC"));
    }

    @Test
    void buscarComFiltros_quandoOrdenarPorPrazo_devePassarOrdenacaoCorreta() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .ordenarPor("prazo")
                .direcao("DESC")
                .build();

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        when(tarefaRepository.findAll(any(Specification.class), pageableCaptor.capture()))
                .thenReturn(new PageImpl<>(List.of(tarefa2, tarefa1, tarefa3)));

        tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        Pageable capturedPageable = pageableCaptor.getValue();
        Sort capturedSort = capturedPageable.getSort();
        assertTrue(capturedSort.toString().contains("prazo"));
        assertTrue(capturedSort.toString().contains("DESC"));
    }

    @Test
    void buscarComFiltros_quandoOrdenarPorDataCriacao_devePassarOrdenacaoCorreta() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .ordenarPor("dataCriacao")
                .direcao("DESC")
                .build();

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        when(tarefaRepository.findAll(any(Specification.class), pageableCaptor.capture()))
                .thenReturn(new PageImpl<>(List.of()));

        tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        Pageable capturedPageable = pageableCaptor.getValue();
        Sort capturedSort = capturedPageable.getSort();
        assertTrue(capturedSort.toString().contains("dataCriacao"));
        assertTrue(capturedSort.toString().contains("DESC"));
    }

    @Test
    void buscarComFiltros_quandoOrdenacaoNula_deveUsarPadraoDataCriacaoDesc() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder().build();

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        when(tarefaRepository.findAll(any(Specification.class), pageableCaptor.capture()))
                .thenReturn(new PageImpl<>(List.of()));

        tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        Pageable capturedPageable = pageableCaptor.getValue();
        Sort capturedSort = capturedPageable.getSort();
        assertTrue(capturedSort.toString().contains("dataCriacao"));
        assertTrue(capturedSort.toString().contains("DESC"));
    }

    @Test
    void buscarComFiltros_quandoMultiplosFiltros_deveAplicarTodos() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .status(StatusEnum.TODO)
                .prioridade(PrioridadeEnum.HIGH)
                .responsavelId(1L)
                .projetoId(1L)
                .ordenarPor("prioridade")
                .direcao("DESC")
                .build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa1)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("Tarefa 1", resultado.getContent().get(0).getTitulo());
    }

    @Test
    void buscarPorTexto_quandoTextoVazio_deveRetornarListaVazia() {
        List<TarefaResponseDto> resultado = tarefaService.buscarPorTexto("");

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verifyNoInteractions(tarefaRepository);
    }

    @Test
    void buscarPorTexto_quandoTextoNulo_deveRetornarListaVazia() {
        List<TarefaResponseDto> resultado = tarefaService.buscarPorTexto(null);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verifyNoInteractions(tarefaRepository);
    }

    @Test
    void buscarPorTexto_quandoTextoValido_deveRetornarTarefasCorrespondentes() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(tarefa1, tarefa2));

        List<TarefaResponseDto> resultado = tarefaService.buscarPorTexto("Tarefa");

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(tarefaRepository).findAll(any(Specification.class), any(Sort.class));
    }

    @Test
    void buscarPorTexto_quandoBuscarPorDescricao_deveRetornarTarefasCorrespondentes() {
        when(tarefaRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(tarefa1));

        List<TarefaResponseDto> resultado = tarefaService.buscarPorTexto("Descrição 1");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Tarefa 1", resultado.get(0).getTitulo());
    }

    @Test
    void buscarComFiltros_quandoFiltrarPorTexto_deveRetornarTarefasCorrespondentes() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .texto("Tarefa 1")
                .build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa1)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("Tarefa 1", resultado.getContent().get(0).getTitulo());
    }

    @Test
    void buscarComFiltros_quandoFiltrarPorTextoEStatus_deveAplicarAmbosFiltros() {
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .texto("Tarefa")
                .status(StatusEnum.TODO)
                .build();

        when(tarefaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tarefa1)));

        Page<TarefaResponseDto> resultado = tarefaService.buscarComFiltros(filtro, DEFAULT_PAGEABLE);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals(StatusEnum.TODO, resultado.getContent().get(0).getStatus());
    }

    // Testes do Relatório de Projeto

    @Test
    void gerarRelatorioProjeto_quandoProjetoExiste_deveRetornarRelatorioCompleto() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(tarefaRepository.countByProjetoIdGroupByStatus(1L)).thenReturn(Arrays.asList(
                new Object[]{StatusEnum.TODO, 5L},
                new Object[]{StatusEnum.IN_PROGRESS, 3L},
                new Object[]{StatusEnum.DONE, 10L}
        ));
        when(tarefaRepository.countByProjetoIdGroupByPrioridade(1L)).thenReturn(Arrays.asList(
                new Object[]{PrioridadeEnum.LOW, 2L},
                new Object[]{PrioridadeEnum.MEDIUM, 6L},
                new Object[]{PrioridadeEnum.HIGH, 8L},
                new Object[]{PrioridadeEnum.CRITICAL, 2L}
        ));
        when(tarefaRepository.countByProjetoId(1L)).thenReturn(18L);

        RelatorioProjetoDto relatorio = tarefaService.gerarRelatorioProjeto(1L);

        assertNotNull(relatorio);
        assertEquals(1L, relatorio.getProjetoId());
        assertEquals("Projeto Teste", relatorio.getProjetoNome());
        assertEquals(18L, relatorio.getTotalTarefas());
        
        // Verificar contagem por status
        assertEquals(5L, relatorio.getByStatus().get("TODO"));
        assertEquals(3L, relatorio.getByStatus().get("IN_PROGRESS"));
        assertEquals(10L, relatorio.getByStatus().get("DONE"));
        
        // Verificar contagem por prioridade
        assertEquals(2L, relatorio.getByPriority().get("LOW"));
        assertEquals(6L, relatorio.getByPriority().get("MEDIUM"));
        assertEquals(8L, relatorio.getByPriority().get("HIGH"));
        assertEquals(2L, relatorio.getByPriority().get("CRITICAL"));
    }

    @Test
    void gerarRelatorioProjeto_quandoProjetoSemTarefas_deveRetornarContadoresZerados() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(tarefaRepository.countByProjetoIdGroupByStatus(1L)).thenReturn(Arrays.asList());
        when(tarefaRepository.countByProjetoIdGroupByPrioridade(1L)).thenReturn(Arrays.asList());
        when(tarefaRepository.countByProjetoId(1L)).thenReturn(0L);

        RelatorioProjetoDto relatorio = tarefaService.gerarRelatorioProjeto(1L);

        assertNotNull(relatorio);
        assertEquals(0L, relatorio.getTotalTarefas());
        
        // Todos os contadores devem ser zero
        assertEquals(0L, relatorio.getByStatus().get("TODO"));
        assertEquals(0L, relatorio.getByStatus().get("IN_PROGRESS"));
        assertEquals(0L, relatorio.getByStatus().get("DONE"));
        assertEquals(0L, relatorio.getByPriority().get("LOW"));
        assertEquals(0L, relatorio.getByPriority().get("MEDIUM"));
        assertEquals(0L, relatorio.getByPriority().get("HIGH"));
        assertEquals(0L, relatorio.getByPriority().get("CRITICAL"));
    }

    @Test
    void gerarRelatorioProjeto_quandoProjetoNaoExiste_deveLancarExcecao() {
        when(projetoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProjetoNaoEncontradoException.class, () -> {
            tarefaService.gerarRelatorioProjeto(999L);
        });

        verify(tarefaRepository, never()).countByProjetoIdGroupByStatus(any());
        verify(tarefaRepository, never()).countByProjetoIdGroupByPrioridade(any());
    }

    @Test
    void gerarRelatorioProjeto_deveRetornarTodosStatusMesmoSemTarefas() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));

        // Apenas tarefas TODO
        List<Object[]> statusList = new java.util.ArrayList<>();
        statusList.add(new Object[]{StatusEnum.TODO, 5L});
        when(tarefaRepository.countByProjetoIdGroupByStatus(1L)).thenReturn(statusList);
        
        List<Object[]> prioridadeList = new java.util.ArrayList<>();
        prioridadeList.add(new Object[]{PrioridadeEnum.HIGH, 5L});
        when(tarefaRepository.countByProjetoIdGroupByPrioridade(1L)).thenReturn(prioridadeList);
        when(tarefaRepository.countByProjetoId(1L)).thenReturn(5L);

        RelatorioProjetoDto relatorio = tarefaService.gerarRelatorioProjeto(1L);

        // Deve conter todas as chaves de status
        assertTrue(relatorio.getByStatus().containsKey("TODO"));
        assertTrue(relatorio.getByStatus().containsKey("IN_PROGRESS"));
        assertTrue(relatorio.getByStatus().containsKey("DONE"));
        
        // Deve conter todas as chaves de prioridade
        assertTrue(relatorio.getByPriority().containsKey("LOW"));
        assertTrue(relatorio.getByPriority().containsKey("MEDIUM"));
        assertTrue(relatorio.getByPriority().containsKey("HIGH"));
        assertTrue(relatorio.getByPriority().containsKey("CRITICAL"));
        
        // Verificar valores
        assertEquals(5L, relatorio.getByStatus().get("TODO"));
        assertEquals(0L, relatorio.getByStatus().get("IN_PROGRESS"));
        assertEquals(0L, relatorio.getByStatus().get("DONE"));
    }
}

