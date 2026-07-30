package com.github.agileko.service;

import com.github.agileko.controller.dto.RelatorioProjetoDto;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.controller.dto.TarefaFiltroDto;
import com.github.agileko.controller.dto.response.TarefaHistoricoResponseDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.exception.ColunaNaoEncontradaException;
import com.github.agileko.exception.ProjetoNaoEncontradoException;
import com.github.agileko.exception.RegraDeNegocioException;
import com.github.agileko.exception.TarefaNaoEncontradaException;
import com.github.agileko.exception.UsuarioNaoEncontradoException;
import com.github.agileko.model.BoardColunaEntity;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.TarefaHistoricoEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.CampoAlteradoEnum;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.repository.BoardColunaRepository;
import com.github.agileko.repository.ProjetoRepository;
import com.github.agileko.repository.TarefaHistoricoRepository;
import com.github.agileko.repository.TarefaRepository;
import com.github.agileko.repository.UsuarioRepository;
import com.github.agileko.repository.specification.TarefaSpecification;
import com.github.agileko.service.interfaces.BoardColunaService;
import com.github.agileko.service.interfaces.TarefaService;
import com.github.agileko.service.validator.TarefaValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class TarefaServiceImpl implements TarefaService {

    private static final DateTimeFormatter PRAZO_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private TarefaRepository tarefaRepository;

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TarefaHistoricoRepository historicoRepository;

    @Autowired
    private TarefaValidator tarefaValidator;

    @Autowired
    private BoardColunaRepository colunaRepository;

    @Autowired
    private BoardColunaService boardColunaService;

    @Override
    @Transactional
    public TarefaResponseDto save(TarefaDto tarefaDto) {
        TarefaEntity tarefa = tarefaDto.toEntity();

        if (tarefaDto.getProjetoId() != null) {
            ProjetoEntity projeto = projetoRepository.findByIdWithMembros(tarefaDto.getProjetoId())
                    .orElseThrow(() -> new ProjetoNaoEncontradoException(tarefaDto.getProjetoId()));
            tarefa.setProjeto(projeto);
        }

        if (tarefaDto.getResponsavelId() != null) {
            UsuarioEntity responsavel = usuarioRepository.findById(tarefaDto.getResponsavelId())
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(tarefaDto.getResponsavelId()));
            tarefa.setResponsavel(responsavel);
        }

        tarefa.moverParaColuna(resolverColuna(
                tarefaDto.getColunaId(), tarefa.getProjeto(), tarefaDto.getStatus(), null));

        tarefaValidator.validarCriacao(tarefa);

        TarefaEntity salva = tarefaRepository.save(tarefa);

        registrarHistorico(salva, usuarioAtual(), CampoAlteradoEnum.CRIACAO, null,
                "Tarefa criada: status=" + salva.getStatus() +
                ", prioridade=" + salva.getPrioridade() +
                (salva.getResponsavel() != null ? ", responsável=" + salva.getResponsavel().getNome() : "") +
                (salva.getPrazo() != null ? ", prazo=" + salva.getPrazo().format(PRAZO_FORMATTER) : ""));

        return salva.toResponseDto();
    }

    @Override
    @Transactional
    public TarefaResponseDto update(Long id, TarefaDto tarefaDto) {
        TarefaEntity tarefaExistente = tarefaRepository.findByIdWithProjetoAndMembros(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));

        TarefaEntity tarefaAtualizada = tarefaDto.toEntity();

        if (tarefaDto.getProjetoId() != null) {
            Long projetoAtualId = tarefaExistente.getProjeto() != null ? tarefaExistente.getProjeto().getId() : null;
            if (!tarefaDto.getProjetoId().equals(projetoAtualId)) {
                ProjetoEntity projeto = projetoRepository.findByIdWithMembros(tarefaDto.getProjetoId())
                        .orElseThrow(() -> new ProjetoNaoEncontradoException(tarefaDto.getProjetoId()));
                tarefaAtualizada.setProjeto(projeto);
            } else {
                tarefaAtualizada.setProjeto(tarefaExistente.getProjeto());
            }
        } else {
            tarefaAtualizada.setProjeto(null);
        }

        if (tarefaDto.getResponsavelId() != null) {
            UsuarioEntity responsavel = usuarioRepository.findById(tarefaDto.getResponsavelId())
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(tarefaDto.getResponsavelId()));
            tarefaAtualizada.setResponsavel(responsavel);
        } else {
            tarefaAtualizada.setResponsavel(null);
        }

        tarefaAtualizada.moverParaColuna(resolverColuna(
                tarefaDto.getColunaId(), tarefaAtualizada.getProjeto(), tarefaDto.getStatus(), tarefaExistente.getColuna()));

        tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada);

        UsuarioEntity autor = usuarioAtual();

        if (!Objects.equals(tarefaExistente.getTitulo(), tarefaAtualizada.getTitulo())) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.TITULO,
                    tarefaExistente.getTitulo(), tarefaAtualizada.getTitulo());
        }
        if (!Objects.equals(tarefaExistente.getDescricao(), tarefaAtualizada.getDescricao())) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.DESCRICAO,
                    tarefaExistente.getDescricao(), tarefaAtualizada.getDescricao());
        }
        if (!Objects.equals(tarefaExistente.getStatus(), tarefaAtualizada.getStatus())) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.STATUS,
                    tarefaExistente.getStatus() != null ? tarefaExistente.getStatus().name() : null,
                    tarefaAtualizada.getStatus() != null ? tarefaAtualizada.getStatus().name() : null);
        }
        if (!Objects.equals(tarefaExistente.getPrioridade(), tarefaAtualizada.getPrioridade())) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.PRIORIDADE,
                    tarefaExistente.getPrioridade() != null ? tarefaExistente.getPrioridade().name() : null,
                    tarefaAtualizada.getPrioridade() != null ? tarefaAtualizada.getPrioridade().name() : null);
        }
        if (!Objects.equals(tarefaExistente.getPrazo(), tarefaAtualizada.getPrazo())) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.PRAZO,
                    tarefaExistente.getPrazo() != null ? tarefaExistente.getPrazo().format(PRAZO_FORMATTER) : null,
                    tarefaAtualizada.getPrazo() != null ? tarefaAtualizada.getPrazo().format(PRAZO_FORMATTER) : null);
        }

        Long respAnteriorId = tarefaExistente.getResponsavel() != null ? tarefaExistente.getResponsavel().getId() : null;
        Long respNovoId     = tarefaAtualizada.getResponsavel() != null ? tarefaAtualizada.getResponsavel().getId() : null;
        if (!Objects.equals(respAnteriorId, respNovoId)) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.RESPONSAVEL,
                    tarefaExistente.getResponsavel() != null
                            ? tarefaExistente.getResponsavel().getNome() + " (ID: " + respAnteriorId + ")" : null,
                    tarefaAtualizada.getResponsavel() != null
                            ? tarefaAtualizada.getResponsavel().getNome() + " (ID: " + respNovoId + ")" : null);
        }

        Long colAnteriorId = tarefaExistente.getColuna() != null ? tarefaExistente.getColuna().getId() : null;
        Long colNovaId     = tarefaAtualizada.getColuna() != null ? tarefaAtualizada.getColuna().getId() : null;
        if (!Objects.equals(colAnteriorId, colNovaId)) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.COLUNA,
                    tarefaExistente.getColuna() != null ? tarefaExistente.getColuna().getNome() : null,
                    tarefaAtualizada.getColuna() != null ? tarefaAtualizada.getColuna().getNome() : null);
        }

        Long projAnteriorId = tarefaExistente.getProjeto() != null ? tarefaExistente.getProjeto().getId() : null;
        Long projNovoId     = tarefaAtualizada.getProjeto() != null ? tarefaAtualizada.getProjeto().getId() : null;
        if (!Objects.equals(projAnteriorId, projNovoId)) {
            registrarHistorico(tarefaExistente, autor, CampoAlteradoEnum.PROJETO,
                    tarefaExistente.getProjeto() != null
                            ? tarefaExistente.getProjeto().getNome() + " (ID: " + projAnteriorId + ")" : null,
                    tarefaAtualizada.getProjeto() != null
                            ? tarefaAtualizada.getProjeto().getNome() + " (ID: " + projNovoId + ")" : null);
        }

        tarefaExistente.setTitulo(tarefaAtualizada.getTitulo());
        tarefaExistente.setDescricao(tarefaAtualizada.getDescricao());
        tarefaExistente.moverParaColuna(tarefaAtualizada.getColuna());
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
        
        Map<String, Long> byColuna = new LinkedHashMap<>();
        colunaRepository.findByProjetoIdOrderByOrdemAsc(projetoId)
                .forEach(coluna -> byColuna.put(coluna.getNome(), 0L));
        tarefaRepository.countByProjetoIdGroupByColuna(projetoId).forEach(row -> {
            String nomeColuna = (String) row[0];
            Long count = (Long) row[1];
            byColuna.put(nomeColuna, count);
        });

        long totalTarefas = tarefaRepository.countByProjetoId(projetoId);

        return RelatorioProjetoDto.builder()
                .projetoId(projeto.getId())
                .projetoNome(projeto.getNome())
                .totalTarefas(totalTarefas)
                .byStatus(byStatus)
                .byPriority(byPriority)
                .byColuna(byColuna)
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

        BoardColunaEntity coluna = resolverColuna(null, tarefa.getProjeto(), status, tarefa.getColuna());
        return moverTarefaParaColuna(tarefa, coluna, status);
    }

    @Override
    @Transactional
    public TarefaResponseDto moverParaColuna(Long id, Long colunaId) {
        TarefaEntity tarefa = tarefaRepository.findByIdWithProjetoAndMembros(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));

        BoardColunaEntity coluna = colunaRepository.findById(colunaId)
                .orElseThrow(() -> new ColunaNaoEncontradaException(colunaId));

        Long projetoId = tarefa.getProjeto() != null ? tarefa.getProjeto().getId() : null;
        if (!Objects.equals(coluna.getProjetoId(), projetoId)) {
            throw new RegraDeNegocioException("A coluna informada não pertence ao board da tarefa.");
        }

        return moverTarefaParaColuna(tarefa, coluna, coluna.getCategoria());
    }

    private TarefaResponseDto moverTarefaParaColuna(TarefaEntity tarefa, BoardColunaEntity novaColuna, StatusEnum novoStatus) {
        BoardColunaEntity colunaAnterior = tarefa.getColuna();
        StatusEnum statusAnterior = tarefa.getStatus();

        boolean mesmaColuna = colunaAnterior != null && novaColuna != null
                && colunaAnterior.getId().equals(novaColuna.getId());
        if (mesmaColuna && statusAnterior == novoStatus) {
            return tarefa.toResponseDto();
        }

        tarefaValidator.validarMudancaColuna(tarefa, novaColuna, novoStatus);

        if (novaColuna != null) {
            tarefa.moverParaColuna(novaColuna);
        } else {
            tarefa.setStatus(novoStatus);
        }
        TarefaEntity salva = tarefaRepository.save(tarefa);
        UsuarioEntity autor = usuarioAtual();

        if (!mesmaColuna && novaColuna != null) {
            registrarHistorico(salva, autor, CampoAlteradoEnum.COLUNA,
                    colunaAnterior != null ? colunaAnterior.getNome() : null,
                    novaColuna.getNome());
        }
        if (statusAnterior != salva.getStatus()) {
            registrarHistorico(salva, autor, CampoAlteradoEnum.STATUS,
                    statusAnterior != null ? statusAnterior.name() : null,
                    salva.getStatus() != null ? salva.getStatus().name() : null);
        }

        return salva.toResponseDto();
    }

    /**
     * Resolve a coluna do board para uma tarefa.
     * Prioridade: coluna informada explicitamente > coluna atual compatível >
     * primeira coluna do board com a categoria desejada > primeira coluna do board.
     * Cria as colunas padrão do board caso ele ainda não possua colunas.
     */
    private BoardColunaEntity resolverColuna(Long colunaId, ProjetoEntity projeto,
                                             StatusEnum statusDesejado, BoardColunaEntity colunaAtual) {
        Long projetoId = projeto != null ? projeto.getId() : null;

        if (colunaId != null) {
            BoardColunaEntity coluna = colunaRepository.findById(colunaId)
                    .orElseThrow(() -> new ColunaNaoEncontradaException(colunaId));
            if (!Objects.equals(coluna.getProjetoId(), projetoId)) {
                throw new RegraDeNegocioException("A coluna informada não pertence ao board do projeto da tarefa.");
            }
            return coluna;
        }

        if (colunaAtual != null && Objects.equals(colunaAtual.getProjetoId(), projetoId)
                && (statusDesejado == null || colunaAtual.getCategoria() == statusDesejado)) {
            return colunaAtual;
        }

        List<BoardColunaEntity> colunas = projetoId != null
                ? colunaRepository.findByProjetoIdOrderByOrdemAsc(projetoId)
                : colunaRepository.findByProjetoIsNullOrderByOrdemAsc();

        if (colunas.isEmpty()) {
            boardColunaService.criarColunasPadrao(projeto);
            colunas = projetoId != null
                    ? colunaRepository.findByProjetoIdOrderByOrdemAsc(projetoId)
                    : colunaRepository.findByProjetoIsNullOrderByOrdemAsc();
        }
        if (colunas.isEmpty()) {
            return null;
        }

        if (statusDesejado != null) {
            return colunas.stream()
                    .filter(c -> c.getCategoria() == statusDesejado)
                    .findFirst()
                    .orElse(colunas.get(0));
        }
        return colunas.get(0);
    }

    @Override
    @Transactional
    public TarefaResponseDto atribuirResponsavel(Long id, Long responsavelId) {
        TarefaEntity tarefa = tarefaRepository.findByIdWithProjetoAndMembros(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));

        String responsavelAnterior = tarefa.getResponsavel() != null
                ? tarefa.getResponsavel().getNome() + " (ID: " + tarefa.getResponsavel().getId() + ")"
                : null;

        TarefaEntity tarefaAtualizada = TarefaEntity.builder()
                .id(tarefa.getId())
                .titulo(tarefa.getTitulo())
                .descricao(tarefa.getDescricao())
                .status(tarefa.getStatus())
                .prioridade(tarefa.getPrioridade())
                .prazo(tarefa.getPrazo())
                .projeto(tarefa.getProjeto())
                .responsavel(tarefa.getResponsavel())
                .build();

        if (responsavelId != null) {
            UsuarioEntity responsavel = usuarioRepository.findById(responsavelId)
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(responsavelId));
            tarefaAtualizada.setResponsavel(responsavel);
        } else {
            tarefaAtualizada.setResponsavel(null);
        }

        tarefaValidator.validarAtualizacao(tarefa, tarefaAtualizada);

        tarefa.setResponsavel(tarefaAtualizada.getResponsavel());

        TarefaEntity salva = tarefaRepository.save(tarefa);

        String responsavelNovo = salva.getResponsavel() != null
                ? salva.getResponsavel().getNome() + " (ID: " + salva.getResponsavel().getId() + ")"
                : null;

        registrarHistorico(salva, usuarioAtual(), CampoAlteradoEnum.RESPONSAVEL,
                responsavelAnterior, responsavelNovo);

        return salva.toResponseDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TarefaHistoricoResponseDto> findHistorico(Long tarefaId) {
        if (!tarefaRepository.existsById(tarefaId)) {
            throw new TarefaNaoEncontradaException(tarefaId);
        }
        return historicoRepository.findByTarefaIdOrderByDataAlteracaoDesc(tarefaId)
                .stream()
                .map(TarefaHistoricoEntity::toResponseDto)
                .toList();
    }

    private void registrarHistorico(TarefaEntity tarefa, UsuarioEntity autor,
                                    CampoAlteradoEnum campo, String anterior, String novo) {
        TarefaHistoricoEntity historico = TarefaHistoricoEntity.builder()
                .tarefa(tarefa)
                .alteradoPor(autor)
                .campo(campo)
                .valorAnterior(anterior)
                .valorNovo(novo)
                .build();
        historicoRepository.save(historico);
    }

    private UsuarioEntity usuarioAtual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioEntity usuario) {
            return usuario;
        }
        return null;
    }
}
