package com.github.agileko.service.interfaces;

import com.github.agileko.controller.dto.RelatorioProjetoDto;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.controller.dto.TarefaFiltroDto;
import com.github.agileko.controller.dto.response.TarefaHistoricoResponseDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.model.enums.StatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TarefaService {
    TarefaResponseDto save(TarefaDto tarefaDto);
    TarefaResponseDto update(Long id, TarefaDto tarefaDto);
    TarefaResponseDto atualizarStatus(Long id, StatusEnum status);
    TarefaResponseDto moverParaColuna(Long id, Long colunaId);
    TarefaResponseDto atribuirResponsavel(Long id, Long responsavelId);
    TarefaResponseDto findById(Long id);
    Page<TarefaResponseDto> findAll(Pageable pageable);
    List<TarefaResponseDto> findByProjeto(Long projetoId);
    List<TarefaResponseDto> findByResponsavel(Long responsavelId);
    List<TarefaResponseDto> findByProjetoAndStatus(Long projetoId, StatusEnum status);
    Page<TarefaResponseDto> buscarComFiltros(TarefaFiltroDto filtro, Pageable pageable);
    List<TarefaResponseDto> buscarPorTexto(String texto);
    RelatorioProjetoDto gerarRelatorioProjeto(Long projetoId);
    void delete(Long id);
    List<TarefaHistoricoResponseDto> findHistorico(Long tarefaId);
}

