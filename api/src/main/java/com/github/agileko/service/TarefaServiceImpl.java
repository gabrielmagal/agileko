package com.github.agileko.service;

import com.github.agileko.controller.dto.RelatorioProjetoDto;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.controller.dto.TarefaFiltroDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.exception.ProjetoNaoEncontradoException;
import com.github.agileko.exception.TarefaNaoEncontradaException;
import com.github.agileko.exception.UsuarioNaoEncontradoException;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.repository.ProjetoRepository;
import com.github.agileko.repository.TarefaRepository;
import com.github.agileko.repository.UsuarioRepository;
import com.github.agileko.repository.specification.TarefaSpecification;
import com.github.agileko.service.interfaces.TarefaService;
import com.github.agileko.service.validator.TarefaValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TarefaServiceImpl implements TarefaService {

    @Autowired
    private TarefaRepository tarefaRepository;

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TarefaValidator tarefaValidator;

    @Override
    @Transactional
    public TarefaResponseDto save(TarefaDto tarefaDto) {
        ProjetoEntity projeto = projetoRepository.findByIdWithMembros(tarefaDto.getProjetoId())
                .orElseThrow(() -> new ProjetoNaoEncontradoException(tarefaDto.getProjetoId()));

        TarefaEntity tarefa = tarefaDto.toEntity();
        tarefa.setProjeto(projeto);

        if (tarefaDto.getResponsavelId() != null) {
            UsuarioEntity responsavel = usuarioRepository.findById(tarefaDto.getResponsavelId())
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(tarefaDto.getResponsavelId()));
            tarefa.setResponsavel(responsavel);
        }

        tarefaValidator.validarCriacao(tarefa);

        return tarefaRepository.save(tarefa).toResponseDto();
    }

    @Override
    @Transactional
    public TarefaResponseDto update(Long id, TarefaDto tarefaDto) {
        TarefaEntity tarefaExistente = tarefaRepository.findByIdWithProjetoAndMembros(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));

        TarefaEntity tarefaAtualizada = tarefaDto.toEntity();
        tarefaAtualizada.setProjeto(tarefaExistente.getProjeto());

        if (tarefaDto.getProjetoId() != null && !tarefaDto.getProjetoId().equals(tarefaExistente.getProjeto().getId())) {
            ProjetoEntity projeto = projetoRepository.findByIdWithMembros(tarefaDto.getProjetoId())
                    .orElseThrow(() -> new ProjetoNaoEncontradoException(tarefaDto.getProjetoId()));
            tarefaAtualizada.setProjeto(projeto);
        }

        if (tarefaDto.getResponsavelId() != null) {
            UsuarioEntity responsavel = usuarioRepository.findById(tarefaDto.getResponsavelId())
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(tarefaDto.getResponsavelId()));
            tarefaAtualizada.setResponsavel(responsavel);
        } else {
            tarefaAtualizada.setResponsavel(null);
        }

        tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada);

        tarefaExistente.setTitulo(tarefaAtualizada.getTitulo());
        tarefaExistente.setDescricao(tarefaAtualizada.getDescricao());
        tarefaExistente.setStatus(tarefaAtualizada.getStatus());
        tarefaExistente.setPrioridade(tarefaAtualizada.getPrioridade());
        tarefaExistente.setPrazo(tarefaAtualizada.getPrazo());
        tarefaExistente.setProjeto(tarefaAtualizada.getProjeto());
        tarefaExistente.setResponsavel(tarefaAtualizada.getResponsavel());

        return tarefaRepository.save(tarefaExistente).toResponseDto();
    }

    @Override
    @Transactional(readOnly = true)
    public TarefaResponseDto findById(Long id) {
        return tarefaRepository.findById(id)
                .map(TarefaEntity::toResponseDto)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TarefaResponseDto> findAll(Pageable pageable) {
        return tarefaRepository.findAll(pageable)
                .map(TarefaEntity::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TarefaResponseDto> findByProjeto(Long projetoId) {
        return tarefaRepository.findByProjetoId(projetoId).stream()
                .map(TarefaEntity::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TarefaResponseDto> findByResponsavel(Long responsavelId) {
        return tarefaRepository.findByResponsavelId(responsavelId).stream()
                .map(TarefaEntity::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TarefaResponseDto> findByProjetoAndStatus(Long projetoId, StatusEnum status) {
        return tarefaRepository.findByProjetoIdAndStatus(projetoId, status).stream()
                .map(TarefaEntity::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TarefaResponseDto> buscarComFiltros(TarefaFiltroDto filtro, Pageable pageable) {
        Specification<TarefaEntity> spec = TarefaSpecification.comFiltros(filtro);
        Sort sort = criarOrdenacao(filtro);
        Pageable pageableComSort = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        
        return tarefaRepository.findAll(spec, pageableComSort)
                .map(TarefaEntity::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TarefaResponseDto> buscarPorTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        
        Specification<TarefaEntity> spec = TarefaSpecification.buscaTextual(texto);
        Sort sort = Sort.by(Sort.Direction.DESC, "dataCriacao");
        
        return tarefaRepository.findAll(spec, sort).stream()
                .map(TarefaEntity::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RelatorioProjetoDto gerarRelatorioProjeto(Long projetoId) {
        ProjetoEntity projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(projetoId));
        
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (StatusEnum status : StatusEnum.values()) {
            byStatus.put(status.name(), 0L);
        }
        tarefaRepository.countByProjetoIdGroupByStatus(projetoId).forEach(row -> {
            StatusEnum status = (StatusEnum) row[0];
            Long count = (Long) row[1];
            byStatus.put(status.name(), count);
        });
        
        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (PrioridadeEnum prioridade : PrioridadeEnum.values()) {
            byPriority.put(prioridade.name(), 0L);
        }
        tarefaRepository.countByProjetoIdGroupByPrioridade(projetoId).forEach(row -> {
            PrioridadeEnum prioridade = (PrioridadeEnum) row[0];
            Long count = (Long) row[1];
            byPriority.put(prioridade.name(), count);
        });
        
        long totalTarefas = tarefaRepository.countByProjetoId(projetoId);
        
        return RelatorioProjetoDto.builder()
                .projetoId(projeto.getId())
                .projetoNome(projeto.getNome())
                .totalTarefas(totalTarefas)
                .byStatus(byStatus)
                .byPriority(byPriority)
                .build();
    }

    private Sort criarOrdenacao(TarefaFiltroDto filtro) {
        String campo = filtro.getOrdenarPor();
        String direcao = filtro.getDirecao();
        
        if (campo == null || campo.isBlank()) {
            campo = "dataCriacao";
        }
        if (direcao == null || direcao.isBlank()) {
            direcao = "DESC";
        }
        
        String campoOrdenacao = switch (campo.toLowerCase()) {
            case "prioridade" -> "prioridade";
            case "prazo", "deadline" -> "prazo";
            default -> "dataCriacao";
        };
        
        Sort.Direction sortDirection = "ASC".equalsIgnoreCase(direcao) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
        
        return Sort.by(sortDirection, campoOrdenacao);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TarefaEntity tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
        tarefaRepository.delete(tarefa);
    }

    @Override
    @Transactional
    public TarefaResponseDto atualizarStatus(Long id, StatusEnum status) {
        TarefaEntity tarefa = tarefaRepository.findByIdWithProjetoAndMembros(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
        
        tarefaValidator.validarMudancaStatus(tarefa, status);
        
        tarefa.setStatus(status);
        return tarefaRepository.save(tarefa).toResponseDto();
    }

    @Override
    @Transactional
    public TarefaResponseDto atribuirResponsavel(Long id, Long responsavelId) {
        TarefaEntity tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));

        if (responsavelId != null) {
            UsuarioEntity responsavel = usuarioRepository.findById(responsavelId)
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(responsavelId));
            tarefa.setResponsavel(responsavel);
        }

        return tarefaRepository.save(tarefa).toResponseDto();
    }
}

