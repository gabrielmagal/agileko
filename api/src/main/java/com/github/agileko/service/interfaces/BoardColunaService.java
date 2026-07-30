package com.github.agileko.service.interfaces;

import com.github.agileko.controller.dto.BoardColunaDto;
import com.github.agileko.controller.dto.response.BoardColunaResponseDto;
import com.github.agileko.model.ProjetoEntity;

import java.util.List;

public interface BoardColunaService {

    List<BoardColunaResponseDto> listar(Long projetoId);

    BoardColunaResponseDto criar(BoardColunaDto dto);

    BoardColunaResponseDto atualizar(Long id, BoardColunaDto dto);

    List<BoardColunaResponseDto> reordenar(List<Long> colunaIds);

    void excluir(Long id, Long destinoId);

    void criarColunasPadrao(ProjetoEntity projeto);
}
