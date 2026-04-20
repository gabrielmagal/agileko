package com.github.agileko.service.validator;

import com.github.agileko.exception.RegraDeNegocioException;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.ProjetoSettingsEntity;
import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.repository.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaValidatorTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TarefaValidator tarefaValidator;

    private UsuarioEntity usuario;
    private UsuarioEntity admin;
    private ProjetoEntity projeto;

    @BeforeEach
    void setUp() {
        usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setNome("Usuário Teste");
        usuario.setEmail("usuario@test.com");
        usuario.setProfile(ProfileEnum.MEMBER);

        admin = new UsuarioEntity();
        admin.setId(2L);
        admin.setNome("Admin Teste");
        admin.setEmail("admin@test.com");
        admin.setProfile(ProfileEnum.ADMIN);

        projeto = new ProjetoEntity();
        projeto.setId(1L);
        projeto.setNome("Projeto Teste");
        Set<UsuarioEntity> membros = new HashSet<>();
        membros.add(usuario);
        membros.add(admin);
        projeto.setMembros(membros);
        projeto.setSettings(ProjetoSettingsEntity.criarPadrao());
    }

    @Test
    void devePermitirTransicaoDeTodoParaInProgress() {
        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);

        when(tarefaRepository.findByResponsavelIdAndStatus(anyLong(), eq(StatusEnum.IN_PROGRESS)))
                .thenReturn(new ArrayList<>());

        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void devePermitirTransicaoDeInProgressParaDone() {
        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.DONE, PrioridadeEnum.MEDIUM);

        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void devePermitirTransicaoDeDoneParaInProgress() {
        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.DONE, PrioridadeEnum.MEDIUM);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);

        when(tarefaRepository.findByResponsavelIdAndStatus(anyLong(), eq(StatusEnum.IN_PROGRESS)))
                .thenReturn(new ArrayList<>());

        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void deveLancarExcecaoQuandoTransicaoDeDoneParaTodo() {
        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.DONE, PrioridadeEnum.MEDIUM);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada)
        );

        assertTrue(exception.getMessage().contains("DONE não pode voltar para TODO"));
    }

    @Test
    void devePermitirTransicaoDeDoneParaTodoQuandoValidacaoDesabilitadaNoProjeto() {
        projeto.getSettings().setValidarTransicaoConcluidoParaTodo(false);

        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.DONE, PrioridadeEnum.MEDIUM);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);

        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void devePermitirAdminDoProjetoFecharTarefaCritical() {
        configurarUsuarioLogado(admin);

        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.CRITICAL);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.DONE, PrioridadeEnum.CRITICAL);

        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void deveLancarExcecaoQuandoMemberTentaFecharTarefaCritical() {
        configurarUsuarioLogado(usuario);

        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.CRITICAL);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.DONE, PrioridadeEnum.CRITICAL);

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada)
        );

        assertTrue(exception.getMessage().contains("ADMIN"));
        assertTrue(exception.getMessage().contains("CRITICAL"));
    }

    @Test
    void devePermitirFecharTarefaCriticalQuandoValidacaoDesabilitadaNoProjeto() {
        projeto.getSettings().setValidarFechamentoTarefaCriticaPorAdmin(false);

        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.CRITICAL);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.DONE, PrioridadeEnum.CRITICAL);

        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void deveLancarExcecaoQuandoAdminNaoMembroTentaFecharTarefaCritical() {
        UsuarioEntity adminNaoMembro = new UsuarioEntity();
        adminNaoMembro.setId(99L);
        adminNaoMembro.setProfile(ProfileEnum.ADMIN);

        configurarUsuarioLogado(adminNaoMembro);

        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.CRITICAL);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.DONE, PrioridadeEnum.CRITICAL);

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada)
        );

        assertTrue(exception.getMessage().contains("membros do projeto"));
    }

    @Test
    void devePermitirMemberFecharTarefaNaoCritical() {
        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.HIGH);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.DONE, PrioridadeEnum.HIGH);

        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void devePermitirCriarTarefaInProgressQuandoAbaixoDoLimite() {
        TarefaEntity tarefa = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);

        when(tarefaRepository.findByResponsavelIdAndStatus(usuario.getId(), StatusEnum.IN_PROGRESS))
                .thenReturn(criarListaDeTarefas(4));

        assertDoesNotThrow(() -> tarefaValidator.validarCriacao(tarefa));
    }

    @Test
    void deveLancarExcecaoQuandoExcederWIPLimitNaCriacao() {
        TarefaEntity tarefa = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);

        when(tarefaRepository.findByResponsavelIdAndStatus(usuario.getId(), StatusEnum.IN_PROGRESS))
                .thenReturn(criarListaDeTarefas(5));

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarCriacao(tarefa)
        );

        assertTrue(exception.getMessage().contains("WIP"));
        assertTrue(exception.getMessage().contains("5"));
    }

    @Test
    void devePermitirCriacaoQuandoValidacaoWipEstiverDesabilitadaNoProjeto() {
        projeto.getSettings().setValidarLimiteWip(false);

        TarefaEntity tarefa = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);

        assertDoesNotThrow(() -> tarefaValidator.validarCriacao(tarefa));
        verify(tarefaRepository, never()).findByResponsavelIdAndStatus(usuario.getId(), StatusEnum.IN_PROGRESS);
    }

    @Test
    void deveAplicarLimiteWipConfiguradoNoProjeto() {
        projeto.getSettings().setLimiteWip(2);

        TarefaEntity tarefa = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);

        when(tarefaRepository.findByResponsavelIdAndStatus(usuario.getId(), StatusEnum.IN_PROGRESS))
                .thenReturn(criarListaDeTarefas(2));

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarCriacao(tarefa)
        );

        assertTrue(exception.getMessage().contains("2 tarefas simultâneas"));
    }

    @Test
    void deveLancarExcecaoQuandoExcederWIPLimitNaAtualizacao() {
        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        tarefaExistente.setId(100L);
        
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);
        tarefaAtualizada.setId(100L);

        when(tarefaRepository.findByResponsavelIdAndStatus(usuario.getId(), StatusEnum.IN_PROGRESS))
                .thenReturn(criarListaDeTarefas(5));

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada)
        );

        assertTrue(exception.getMessage().contains("WIP"));
    }

    @Test
    void devePermitirMudarStatusParaDoneMesmoComWIPNoLimite() {
        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.IN_PROGRESS, PrioridadeEnum.MEDIUM);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.DONE, PrioridadeEnum.MEDIUM);

        // Não precisa verificar WIP ao mudar para DONE
        assertDoesNotThrow(() -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada));
    }

    @Test
    void devePermitirCriarTarefaComResponsavelMembroDoProjeto() {
        TarefaEntity tarefa = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        
        assertDoesNotThrow(() -> tarefaValidator.validarCriacao(tarefa));
    }

    @Test
    void deveLancarExcecaoQuandoResponsavelNaoEhMembroDoProjeto() {
        UsuarioEntity usuarioNaoMembro = new UsuarioEntity();
        usuarioNaoMembro.setId(99L);
        usuarioNaoMembro.setNome("Usuário Não Membro");
        usuarioNaoMembro.setEmail("naomembro@test.com");
        usuarioNaoMembro.setProfile(ProfileEnum.MEMBER);

        TarefaEntity tarefa = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        tarefa.setResponsavel(usuarioNaoMembro);

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarCriacao(tarefa)
        );

        assertTrue(exception.getMessage().contains("não é membro do projeto"));
        assertTrue(exception.getMessage().contains(usuarioNaoMembro.getNome()));
    }

    @Test
    void deveLancarExcecaoQuandoAtualizarTarefaComResponsavelNaoMembro() {
        UsuarioEntity usuarioNaoMembro = new UsuarioEntity();
        usuarioNaoMembro.setId(99L);
        usuarioNaoMembro.setNome("Usuário Não Membro");
        usuarioNaoMembro.setEmail("naomembro@test.com");
        usuarioNaoMembro.setProfile(ProfileEnum.MEMBER);

        TarefaEntity tarefaExistente = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        TarefaEntity tarefaAtualizada = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        tarefaAtualizada.setResponsavel(usuarioNaoMembro);

        RegraDeNegocioException exception = assertThrows(
                RegraDeNegocioException.class,
                () -> tarefaValidator.validarAtualizacao(tarefaExistente, tarefaAtualizada)
        );

        assertTrue(exception.getMessage().contains("não é membro do projeto"));
    }

    @Test
    void devePermitirResponsavelNaoMembroQuandoValidacaoDesabilitadaNoProjeto() {
        projeto.getSettings().setValidarResponsavelMembroProjeto(false);

        UsuarioEntity usuarioNaoMembro = new UsuarioEntity();
        usuarioNaoMembro.setId(99L);
        usuarioNaoMembro.setNome("Usuário Não Membro");

        TarefaEntity tarefa = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        tarefa.setResponsavel(usuarioNaoMembro);

        assertDoesNotThrow(() -> tarefaValidator.validarCriacao(tarefa));
    }

    @Test
    void devePermitirCriarTarefaSemResponsavel() {
        TarefaEntity tarefa = criarTarefa(StatusEnum.TODO, PrioridadeEnum.MEDIUM);
        tarefa.setResponsavel(null);

        assertDoesNotThrow(() -> tarefaValidator.validarCriacao(tarefa));
    }

    private TarefaEntity criarTarefa(StatusEnum status, PrioridadeEnum prioridade) {
        TarefaEntity tarefa = new TarefaEntity();
        tarefa.setTitulo("Tarefa Teste");
        tarefa.setStatus(status);
        tarefa.setPrioridade(prioridade);
        tarefa.setResponsavel(usuario);
        tarefa.setProjeto(projeto);
        return tarefa;
    }

    private List<TarefaEntity> criarListaDeTarefas(int quantidade) {
        List<TarefaEntity> tarefas = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            TarefaEntity tarefa = new TarefaEntity();
            tarefa.setId((long) i);
            tarefa.setStatus(StatusEnum.IN_PROGRESS);
            tarefas.add(tarefa);
        }
        return tarefas;
    }

    private void configurarUsuarioLogado(UsuarioEntity usuarioLogado) {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuarioLogado);
    }
}

