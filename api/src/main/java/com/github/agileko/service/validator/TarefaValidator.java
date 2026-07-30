package com.github.agileko.service.validator;

import com.github.agileko.exception.RegraDeNegocioException;
import com.github.agileko.model.BoardColunaEntity;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.ProjetoSettingsEntity;
import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.repository.TarefaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TarefaValidator {

    @Autowired
    private TarefaRepository tarefaRepository;

    /**
     * Valida a criação de uma nova tarefa
     */
    public void validarCriacao(TarefaEntity tarefa) {
        ProjetoEntity projeto = tarefa.getProjeto();

        if (isValidarResponsavelMembroDoProjeto(projeto)) {
            validarResponsavelMembroDoProjeto(tarefa);
        }
        
        if (isValidarLimiteWip(projeto)
                && tarefa.getStatus() == StatusEnum.IN_PROGRESS
                && tarefa.getResponsavel() != null) {
            validarLimiteWIP(tarefa.getResponsavel().getId(), null, projeto);
        }

        validarLimiteWipColuna(tarefa.getColuna(), null);
    }

    /**
     * Valida a atualização de uma tarefa existente
     */
    public void validarAtualizacao(TarefaEntity tarefaExistente, TarefaEntity tarefaAtualizada) {
        ProjetoEntity projeto = getProjetoConfigurado(tarefaExistente, tarefaAtualizada);

        if (isValidarResponsavelMembroDoProjeto(projeto)) {
            validarResponsavelMembroDoProjeto(tarefaAtualizada);
        }
        validarTransicaoDeStatus(tarefaExistente, tarefaAtualizada);
        validarFechamentoTarefaCritica(tarefaExistente, tarefaAtualizada);
        
        // Valida WIP limit se está mudando para IN_PROGRESS ou mudando de responsável
        if (isValidarLimiteWip(projeto)
                && tarefaAtualizada.getStatus() == StatusEnum.IN_PROGRESS
                && tarefaAtualizada.getResponsavel() != null) {
            boolean mudouParaInProgress = tarefaExistente.getStatus() != StatusEnum.IN_PROGRESS;
            boolean mudouResponsavel = tarefaExistente.getResponsavel() == null || 
                    !tarefaExistente.getResponsavel().getId().equals(tarefaAtualizada.getResponsavel().getId());
            
            if (mudouParaInProgress || mudouResponsavel) {
                validarLimiteWIP(tarefaAtualizada.getResponsavel().getId(), tarefaExistente.getId(), projeto);
            }
        }

        validarLimiteWipColuna(tarefaAtualizada.getColuna(), tarefaExistente.getColuna());
    }

    /**
     * Valida a movimentação de uma tarefa para outra coluna do board
     */
    public void validarMudancaColuna(TarefaEntity tarefaExistente, BoardColunaEntity novaColuna, StatusEnum novoStatus) {
        validarMudancaStatus(tarefaExistente, novoStatus);
        validarLimiteWipColuna(novaColuna, tarefaExistente.getColuna());
    }

    /**
     * Não permitir mais tarefas na coluna do que o limite WIP configurado para ela
     */
    private void validarLimiteWipColuna(BoardColunaEntity coluna, BoardColunaEntity colunaAtualDaTarefa) {
        if (coluna == null || coluna.getLimiteWip() == null || coluna.getId() == null) {
            return;
        }
        boolean jaEstaNaColuna = colunaAtualDaTarefa != null
                && coluna.getId().equals(colunaAtualDaTarefa.getId());
        if (jaEstaNaColuna) {
            return;
        }
        long tarefasNaColuna = tarefaRepository.countByColunaId(coluna.getId());
        if (tarefasNaColuna >= coluna.getLimiteWip()) {
            throw new RegraDeNegocioException(
                String.format(
                    "Limite WIP da coluna '%s' atingido: a coluna já possui %d tarefa(s) e o limite é %d. " +
                    "Mova ou conclua tarefas antes de adicionar novas a esta coluna.",
                    coluna.getNome(), tarefasNaColuna, coluna.getLimiteWip()
                )
            );
        }
    }

    /**
     * Valida apenas a mudança de status
     */
    public void validarMudancaStatus(TarefaEntity tarefaExistente, StatusEnum novoStatus) {
        TarefaEntity tarefaSimulada = new TarefaEntity();
        tarefaSimulada.setStatus(novoStatus);
        tarefaSimulada.setPrioridade(tarefaExistente.getPrioridade());
        tarefaSimulada.setResponsavel(tarefaExistente.getResponsavel());
        tarefaSimulada.setProjeto(tarefaExistente.getProjeto());

        ProjetoEntity projeto = tarefaExistente.getProjeto();
        
        validarTransicaoDeStatus(tarefaExistente, tarefaSimulada);
        validarFechamentoTarefaCritica(tarefaExistente, tarefaSimulada);
        
        // Valida WIP limit se está mudando para IN_PROGRESS
        if (isValidarLimiteWip(projeto)
                && novoStatus == StatusEnum.IN_PROGRESS
                && tarefaExistente.getResponsavel() != null) {
            if (tarefaExistente.getStatus() != StatusEnum.IN_PROGRESS) {
                validarLimiteWIP(tarefaExistente.getResponsavel().getId(), tarefaExistente.getId(), projeto);
            }
        }
    }

    /**
     * Uma tarefa DONE não pode voltar para TODO (apenas para IN_PROGRESS)
     */
    private void validarTransicaoDeStatus(TarefaEntity tarefaExistente, TarefaEntity tarefaAtualizada) {
        StatusEnum statusAtual = tarefaExistente.getStatus();
        StatusEnum novoStatus = tarefaAtualizada.getStatus();
        ProjetoEntity projeto = getProjetoConfigurado(tarefaExistente, tarefaAtualizada);
        
        if (isValidarTransicaoConcluidoParaTodo(projeto)
                && statusAtual == StatusEnum.DONE
                && novoStatus == StatusEnum.TODO) {
            throw new RegraDeNegocioException(
                "Transição de status inválida: uma tarefa DONE não pode voltar para TODO. " +
                "Apenas transição para IN_PROGRESS é permitida."
            );
        }
    }

    /**
     * O responsável da tarefa deve ser membro do projeto
     */
    private void validarResponsavelMembroDoProjeto(TarefaEntity tarefa) {
        if (tarefa.getResponsavel() == null || tarefa.getProjeto() == null) {
            return;
        }
        
        ProjetoEntity projeto = tarefa.getProjeto();
        UsuarioEntity responsavel = tarefa.getResponsavel();
        
        boolean ehMembroDoProjeto = projeto.getMembros().stream()
                .anyMatch(membro -> membro.getId().equals(responsavel.getId()));
        
        if (!ehMembroDoProjeto) {
            throw new RegraDeNegocioException(
                String.format(
                    "O responsável '%s' não é membro do projeto '%s'. " +
                    "Apenas membros do projeto podem ser atribuídos como responsáveis de tarefas.",
                    responsavel.getNome(), projeto.getNome()
                )
            );
        }
    }

    /**
     * Tarefas com prioridade CRITICAL só podem ser fechadas (DONE) pelo ADMIN do projeto
     */
    private void validarFechamentoTarefaCritica(TarefaEntity tarefaExistente, TarefaEntity tarefaAtualizada) {
        boolean estaMudandoParaDone = tarefaExistente.getStatus() != StatusEnum.DONE && 
                                       tarefaAtualizada.getStatus() == StatusEnum.DONE;
        boolean ehCritica = tarefaExistente.getPrioridade() == PrioridadeEnum.CRITICAL;
        ProjetoEntity projeto = getProjetoConfigurado(tarefaExistente, tarefaAtualizada);
        
        if (isValidarFechamentoTarefaCriticaPorAdmin(projeto) && estaMudandoParaDone && ehCritica) {
            UsuarioEntity usuarioLogado = getUsuarioLogado();
            
            if (usuarioLogado == null) {
                throw new RegraDeNegocioException(
                    "Não foi possível identificar o usuário logado para fechar uma tarefa CRITICAL."
                );
            }
            
            if (usuarioLogado.getProfile() != ProfileEnum.ADMIN) {
                throw new RegraDeNegocioException(
                    "Apenas usuários com perfil ADMIN podem fechar tarefas com prioridade CRITICAL."
                );
            }
            
            if (projeto != null) {
                boolean ehMembroDoProjeto = projeto.getMembros().stream()
                        .anyMatch(membro -> membro.getId().equals(usuarioLogado.getId()));

                if (!ehMembroDoProjeto) {
                    throw new RegraDeNegocioException(
                        "Apenas ADMINs que são membros do projeto podem fechar tarefas com prioridade CRITICAL."
                    );
                }
            }
        }
    }

    /**
     * Não permitir mais tarefas IN_PROGRESS do que o limite configurado por projeto
     */
    private void validarLimiteWIP(Long responsavelId, Long tarefaIdExcluir, ProjetoEntity projeto) {
        int limiteWip = getSettings(projeto).getLimiteWip();

        long tarefasInProgress = tarefaRepository.findByResponsavelIdAndStatus(responsavelId, StatusEnum.IN_PROGRESS)
                .stream()
                .filter(t -> !java.util.Objects.equals(t.getId(), tarefaIdExcluir))
                .count();
        
        if (tarefasInProgress >= limiteWip) {
            throw new RegraDeNegocioException(
                String.format(
                    "Limite de trabalho em progresso (WIP) excedido: o responsável já possui %d tarefas IN_PROGRESS. " +
                    "O limite máximo é de %d tarefas simultâneas. " +
                    "Conclua algumas tarefas antes de iniciar novas.",
                    tarefasInProgress, limiteWip
                )
            );
        }
    }

    private ProjetoEntity getProjetoConfigurado(TarefaEntity tarefaExistente, TarefaEntity tarefaAtualizada) {
        return tarefaAtualizada.getProjeto() != null ? tarefaAtualizada.getProjeto() : tarefaExistente.getProjeto();
    }

    private ProjetoSettingsEntity getSettings(ProjetoEntity projeto) {
        return projeto != null && projeto.getSettings() != null
                ? projeto.getSettings()
                : ProjetoSettingsEntity.criarPadrao();
    }

    private boolean isValidarResponsavelMembroDoProjeto(ProjetoEntity projeto) {
        return getSettings(projeto).isValidarResponsavelMembroProjeto();
    }

    private boolean isValidarLimiteWip(ProjetoEntity projeto) {
        return getSettings(projeto).isValidarLimiteWip();
    }

    private boolean isValidarTransicaoConcluidoParaTodo(ProjetoEntity projeto) {
        return getSettings(projeto).isValidarTransicaoConcluidoParaTodo();
    }

    private boolean isValidarFechamentoTarefaCriticaPorAdmin(ProjetoEntity projeto) {
        return getSettings(projeto).isValidarFechamentoTarefaCriticaPorAdmin();
    }

    /**
     * Obtém o usuário logado do contexto de segurança
     */
    private UsuarioEntity getUsuarioLogado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UsuarioEntity) {
            return (UsuarioEntity) authentication.getPrincipal();
        }
        return null;
    }
}
