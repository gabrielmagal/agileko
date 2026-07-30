package com.github.agileko.service;

import com.github.agileko.controller.dto.BoardColunaDto;
import com.github.agileko.controller.dto.response.BoardColunaResponseDto;
import com.github.agileko.exception.ColunaNaoEncontradaException;
import com.github.agileko.exception.ProjetoNaoEncontradoException;
import com.github.agileko.exception.RegraDeNegocioException;
import com.github.agileko.model.BoardColunaEntity;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.repository.BoardColunaRepository;
import com.github.agileko.repository.ProjetoRepository;
import com.github.agileko.repository.TarefaRepository;
import com.github.agileko.service.interfaces.BoardColunaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class BoardColunaServiceImpl implements BoardColunaService {

    @Autowired
    private BoardColunaRepository colunaRepository;

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private TarefaRepository tarefaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<BoardColunaResponseDto> listar(Long projetoId) {
        return colunasDoBoard(projetoId).stream()
                .map(BoardColunaEntity::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public BoardColunaResponseDto criar(BoardColunaDto dto) {
        ProjetoEntity projeto = null;
        if (dto.getProjetoId() != null) {
            projeto = projetoRepository.findById(dto.getProjetoId())
                    .orElseThrow(() -> new ProjetoNaoEncontradoException(dto.getProjetoId()));
        }

        int proximaOrdem = colunasDoBoard(dto.getProjetoId()).size();

        BoardColunaEntity coluna = BoardColunaEntity.builder()
                .nome(dto.getNome())
                .cor(dto.getCor() != null && !dto.getCor().isBlank() ? dto.getCor() : BoardColunaEntity.COR_PADRAO)
                .categoria(dto.getCategoria())
                .limiteWip(dto.getLimiteWip())
                .ordem(proximaOrdem)
                .projeto(projeto)
                .build();

        return colunaRepository.save(coluna).toResponseDto();
    }

    @Override
    @Transactional
    public BoardColunaResponseDto atualizar(Long id, BoardColunaDto dto) {
        BoardColunaEntity coluna = colunaRepository.findById(id)
                .orElseThrow(() -> new ColunaNaoEncontradaException(id));

        boolean categoriaMudou = coluna.getCategoria() != dto.getCategoria();

        coluna.setNome(dto.getNome());
        if (dto.getCor() != null && !dto.getCor().isBlank()) {
            coluna.setCor(dto.getCor());
        }
        coluna.setCategoria(dto.getCategoria());
        coluna.setLimiteWip(dto.getLimiteWip());

        BoardColunaEntity salva = colunaRepository.save(coluna);

        if (categoriaMudou) {
            tarefaRepository.sincronizarStatusPorColuna(salva, salva.getCategoria());
        }

        return salva.toResponseDto();
    }

    @Override
    @Transactional
    public List<BoardColunaResponseDto> reordenar(List<Long> colunaIds) {
        if (colunaIds == null || colunaIds.isEmpty()) {
            throw new RegraDeNegocioException("A lista de colunas para reordenação não pode ser vazia.");
        }

        List<BoardColunaEntity> colunas = colunaRepository.findAllById(colunaIds);
        if (colunas.size() != colunaIds.size()) {
            throw new RegraDeNegocioException("Uma ou mais colunas informadas não foram encontradas.");
        }

        Long projetoId = colunas.get(0).getProjetoId();
        boolean mesmoBoard = colunas.stream().allMatch(c -> Objects.equals(c.getProjetoId(), projetoId));
        if (!mesmoBoard) {
            throw new RegraDeNegocioException("Todas as colunas devem pertencer ao mesmo board.");
        }

        long totalBoard = projetoId != null
                ? colunaRepository.countByProjetoId(projetoId)
                : colunaRepository.countByProjetoIsNull();
        if (colunaIds.size() != totalBoard) {
            throw new RegraDeNegocioException("A reordenação deve incluir todas as colunas do board.");
        }

        for (BoardColunaEntity coluna : colunas) {
            coluna.setOrdem(colunaIds.indexOf(coluna.getId()));
        }
        colunaRepository.saveAll(colunas);

        return colunas.stream()
                .sorted((a, b) -> Integer.compare(a.getOrdem(), b.getOrdem()))
                .map(BoardColunaEntity::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public void excluir(Long id, Long destinoId) {
        BoardColunaEntity coluna = colunaRepository.findById(id)
                .orElseThrow(() -> new ColunaNaoEncontradaException(id));

        long colunasNoBoard = coluna.getProjetoId() != null
                ? colunaRepository.countByProjetoId(coluna.getProjetoId())
                : colunaRepository.countByProjetoIsNull();
        if (colunasNoBoard <= 1) {
            throw new RegraDeNegocioException("O board deve possuir ao menos uma coluna.");
        }

        long tarefasNaColuna = tarefaRepository.countByColunaId(id);
        if (tarefasNaColuna > 0) {
            if (destinoId == null) {
                throw new RegraDeNegocioException(
                        "A coluna possui " + tarefasNaColuna + " tarefa(s). " +
                        "Informe a coluna de destino para onde as tarefas devem ser movidas.");
            }
            if (destinoId.equals(id)) {
                throw new RegraDeNegocioException("A coluna de destino deve ser diferente da coluna excluída.");
            }
            BoardColunaEntity destino = colunaRepository.findById(destinoId)
                    .orElseThrow(() -> new ColunaNaoEncontradaException(destinoId));
            if (!Objects.equals(destino.getProjetoId(), coluna.getProjetoId())) {
                throw new RegraDeNegocioException("A coluna de destino deve pertencer ao mesmo board.");
            }
            tarefaRepository.moverTarefasDeColuna(coluna, destino, destino.getCategoria());
        }

        colunaRepository.delete(coluna);
    }

    @Override
    @Transactional
    public void criarColunasPadrao(ProjetoEntity projeto) {
        colunaRepository.saveAll(List.of(
                colunaPadrao("A Fazer", "#818cf8", StatusEnum.TODO, 0, projeto),
                colunaPadrao("Em Progresso", "#fbbf24", StatusEnum.IN_PROGRESS, 1, projeto),
                colunaPadrao("Concluído", "#34d399", StatusEnum.DONE, 2, projeto)
        ));
    }

    private BoardColunaEntity colunaPadrao(String nome, String cor, StatusEnum categoria, int ordem, ProjetoEntity projeto) {
        return BoardColunaEntity.builder()
                .nome(nome)
                .cor(cor)
                .categoria(categoria)
                .ordem(ordem)
                .projeto(projeto)
                .build();
    }

    private List<BoardColunaEntity> colunasDoBoard(Long projetoId) {
        return projetoId != null
                ? colunaRepository.findByProjetoIdOrderByOrdemAsc(projetoId)
                : colunaRepository.findByProjetoIsNullOrderByOrdemAsc();
    }
}
