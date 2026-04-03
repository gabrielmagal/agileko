package com.github.agileko.service.validator;

import com.github.agileko.exception.RegraDeNegocioException;
import com.github.agileko.model.ProjetoEntity;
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

    private static final int WIP_LIMIT = 5;

    @Autowired
    private TarefaRepository tarefaRepository;

    /**
     * Valida a criação de uma nova tarefa
     */
    public void validarCriacao(TarefaEntity tarefa) {
        validarResponsavelMembroDoProjeto(tarefa);
        
        if (tarefa.getStatus() == StatusEnum.IN_PROGRESS && tarefa.getResponsavel() != null) {
            validarLimiteWIP(tarefa.getResponsavel().getId(), null);
        }
    }

    /**
     * Valida a atualização de uma tarefa existente
     */
    public void validarAtualizacao(TarefaEntity tarefaExistente, TarefaEntity tarefaAtualizada) {
        validarResponsavelMembroDoProjeto(tarefaAtualizada);
        validarTransicaoDeStatus(tarefaExistente, tarefaAtualizada);
        validarFechamentoTarefaCritica(tarefaExistente, tarefaAtualizada);
        
        // Valida WIP limit se está mudando para IN_PROGRESS ou mudando de responsável
        if (tarefaAtualizada.getStatus() == StatusEnum.IN_PROGRESS && tarefaAtualizada.getResponsavel() != null) {
            boolean mudouParaInProgress = tarefaExistente.getStatus() != StatusEnum.IN_PROGRESS;
            boolean mudouResponsavel = tarefaExistente.getResponsavel() == null || 
                    !tarefaExistente.getResponsavel().getId().equals(tarefaAtualizada.getResponsavel().getId());
            
            if (mudouParaInProgress || mudouResponsavel) {
                validarLimiteWIP(tarefaAtualizada.getResponsavel().getId(), tarefaExistente.getId());
            }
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
        
        validarTransicaoDeStatus(tarefaExistente, tarefaSimulada);
        validarFechamentoTarefaCritica(tarefaExistente, tarefaSimulada);
        
        // Valida WIP limit se está mudando para IN_PROGRESS
        if (novoStatus == StatusEnum.IN_PROGRESS && tarefaExistente.getResponsavel() != null) {
            if (tarefaExistente.getStatus() != StatusEnum.IN_PROGRESS) {
                validarLimiteWIP(tarefaExistente.getResponsavel().getId(), tarefaExistente.getId());
            }
        }
    }

    /**
     * Uma tarefa DONE não pode voltar para TODO (apenas para IN_PROGRESS)
     */
    private void validarTransicaoDeStatus(TarefaEntity tarefaExistente, TarefaEntity tarefaAtualizada) {
        StatusEnum statusAtual = tarefaExistente.getStatus();
        StatusEnum novoStatus = tarefaAtualizada.getStatus();
        
        if (statusAtual == StatusEnum.DONE && novoStatus == StatusEnum.TODO) {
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
        
        if (estaMudandoParaDone && ehCritica) {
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
            
            ProjetoEntity projeto = tarefaExistente.getProjeto();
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
     * Não permitir mais de 5 tarefas IN_PROGRESS por responsável (WIP limit)
     */
    private void validarLimiteWIP(Long responsavelId, Long tarefaIdExcluir) {
        long tarefasInProgress = tarefaRepository.findByResponsavelIdAndStatus(responsavelId, StatusEnum.IN_PROGRESS)
                .stream()
                .filter(t -> !t.getId().equals(tarefaIdExcluir))
                .count();
        
        if (tarefasInProgress >= WIP_LIMIT) {
            throw new RegraDeNegocioException(
                String.format(
                    "Limite de trabalho em progresso (WIP) excedido: o responsável já possui %d tarefas IN_PROGRESS. " +
                    "O limite máximo é de %d tarefas simultâneas. " +
                    "Conclua algumas tarefas antes de iniciar novas.",
                    tarefasInProgress, WIP_LIMIT
                )
            );
        }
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
