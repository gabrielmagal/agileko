package com.github.agileko.service;

import com.github.agileko.controller.dto.MembroDto;
import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.ProjetoSettingsDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import com.github.agileko.exception.RegraDeNegocioException;
import com.github.agileko.exception.ProjetoNaoEncontradoException;
import com.github.agileko.exception.UsuarioNaoEncontradoException;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.ProjetoSettingsEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.repository.ProjetoRepository;
import com.github.agileko.repository.UsuarioRepository;
import com.github.agileko.service.interfaces.BoardColunaService;
import com.github.agileko.service.interfaces.ProjetoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjetoServiceImpl implements ProjetoService {

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BoardColunaService boardColunaService;

    @Override
    @Transactional
    public ProjetoResponseDto save(ProjetoDto projetoDto) {
        ProjetoEntity projeto = new ProjetoEntity();
        projeto.setNome(projetoDto.getNome());
        projeto.setDescricao(projetoDto.getDescricao());
        projeto.setMembros(new HashSet<>());
        aplicarSettings(projeto, projetoDto.getSettings());
        
        if ((projetoDto.getMembrosIds() != null && !projetoDto.getMembrosIds().isEmpty())) {
            Set<UsuarioEntity> membros = projetoDto.getMembrosIds().stream()
                    .map(id -> usuarioRepository.findById(id)
                            .orElseThrow(() -> new UsuarioNaoEncontradoException(id)))
                    .collect(Collectors.toSet());
            projeto.setMembros(membros);
        } else if (projetoDto.getMembros() != null && !projetoDto.getMembros().isEmpty()) {
            Set<UsuarioEntity> membros = projetoDto.getMembros().stream()
                    .map(membroDto -> usuarioRepository.findById(membroDto.getId())
                            .orElseThrow(() -> new UsuarioNaoEncontradoException(membroDto.getId())))
                    .collect(Collectors.toSet());
            projeto.setMembros(membros);
        }

        ProjetoEntity salvo = projetoRepository.save(projeto);
        boardColunaService.criarColunasPadrao(salvo);
        return toResponseDto(salvo);
    }

    @Override
    @Transactional
    public ProjetoResponseDto update(Long id, ProjetoDto projetoDto) {
        ProjetoEntity projeto = projetoRepository.findByIdWithMembros(id)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(id));
        
        projeto.setNome(projetoDto.getNome());
        projeto.setDescricao(projetoDto.getDescricao());
        aplicarSettings(projeto, projetoDto.getSettings());
        
        if (projetoDto.getMembrosIds() != null) {
            Set<UsuarioEntity> membros = projetoDto.getMembrosIds().stream()
                    .map(userId -> usuarioRepository.findById(userId)
                            .orElseThrow(() -> new UsuarioNaoEncontradoException(userId)))
                    .collect(Collectors.toSet());
            projeto.setMembros(membros);
        } else if (projetoDto.getMembros() != null && !projetoDto.getMembros().isEmpty()) {
            Set<UsuarioEntity> membros = projetoDto.getMembros().stream()
                    .map(membroDto -> usuarioRepository.findById(membroDto.getId())
                            .orElseThrow(() -> new UsuarioNaoEncontradoException(membroDto.getId())))
                    .collect(Collectors.toSet());
            projeto.setMembros(membros);
        }
        
        return toResponseDto(projetoRepository.save(projeto));
    }

    @Override
    @Transactional
    public ProjetoResponseDto adicionarMembro(Long projetoId, Long usuarioId) {
        ProjetoEntity projeto = projetoRepository.findByIdWithMembros(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(projetoId));

        UsuarioEntity usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));

        projeto.getMembros().add(usuario);
        return toResponseDto(projetoRepository.save(projeto));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetoResponseDto findById(Long id) {
        return projetoRepository.findByIdWithMembros(id)
                .map(this::toResponseDto)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjetoResponseDto> findAll(Pageable pageable) {
        return projetoRepository.findAll(pageable)
                .map(this::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetoResponseDto> findByMembro(Long usuarioId) {
        return projetoRepository.findByMembrosId(usuarioId).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ProjetoEntity projeto = projetoRepository.findByIdWithMembros(id)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(id));
        projetoRepository.delete(projeto);
    }

    @Override
    @Transactional
    public ProjetoResponseDto removerMembro(Long projetoId, Long usuarioId) {
        ProjetoEntity projeto = projetoRepository.findByIdWithMembros(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(projetoId));

        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));
        
        projeto.getMembros().removeIf(membro -> membro.getId().equals(usuarioId));
        return toResponseDto(projetoRepository.save(projeto));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetoSettingsDto findSettingsByProjetoId(Long projetoId) {
        ProjetoEntity projeto = projetoRepository.findByIdWithMembros(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(projetoId));
        return getOrCreateSettings(projeto).toDto();
    }

    @Override
    @Transactional
    public ProjetoSettingsDto updateSettings(Long projetoId, ProjetoSettingsDto settingsDto) {
        ProjetoEntity projeto = projetoRepository.findByIdWithMembros(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(projetoId));

        aplicarSettings(projeto, settingsDto);

        ProjetoEntity projetoSalvo = projetoRepository.save(projeto);
        return getOrCreateSettings(projetoSalvo).toDto();
    }

    private void aplicarSettings(ProjetoEntity projeto, ProjetoSettingsDto settingsDto) {
        ProjetoSettingsEntity settings = getOrCreateSettings(projeto);

        if (settingsDto != null) {
            settings.setValidarResponsavelMembroProjeto(resolveBoolean(
                    settingsDto.getValidarResponsavelMembroProjeto(),
                    settings.isValidarResponsavelMembroProjeto()
            ));
            settings.setValidarLimiteWip(resolveBoolean(
                    settingsDto.getValidarLimiteWip(),
                    settings.isValidarLimiteWip()
            ));
            settings.setLimiteWip(resolveInteger(settingsDto.getLimiteWip(), settings.getLimiteWip()));
            settings.setValidarTransicaoConcluidoParaTodo(resolveBoolean(
                    settingsDto.getValidarTransicaoConcluidoParaTodo(),
                    settings.isValidarTransicaoConcluidoParaTodo()
            ));
            settings.setValidarFechamentoTarefaCriticaPorAdmin(resolveBoolean(
                    settingsDto.getValidarFechamentoTarefaCriticaPorAdmin(),
                    settings.isValidarFechamentoTarefaCriticaPorAdmin()
            ));
        }

        validarSettings(settings);
        projeto.setSettings(settings);
    }

    private ProjetoSettingsEntity getOrCreateSettings(ProjetoEntity projeto) {
        ProjetoSettingsEntity settings = projeto.getSettings();
        if (settings == null) {
            settings = ProjetoSettingsEntity.criarPadrao();
            projeto.setSettings(settings);
        }
        return settings;
    }

    private boolean resolveBoolean(Boolean novoValor, boolean valorAtual) {
        return novoValor != null ? novoValor : valorAtual;
    }

    private int resolveInteger(Integer novoValor, int valorAtual) {
        return novoValor != null ? novoValor : valorAtual;
    }

    private void validarSettings(ProjetoSettingsEntity settings) {
        if (settings.getLimiteWip() < 1) {
            throw new RegraDeNegocioException("O limite WIP configurado para o projeto deve ser maior que zero.");
        }
    }

    private ProjetoResponseDto toResponseDto(ProjetoEntity entity) {
        Set<MembroDto> membros = entity.getMembros().stream()
                .map(membro -> MembroDto.builder()
                        .id(membro.getId())
                        .nome(membro.getNome())
                        .email(membro.getEmail())
                        .build())
                .collect(Collectors.toSet());

        return ProjetoResponseDto.builder()
                .id(entity.getId())
                .nome(entity.getNome())
                .descricao(entity.getDescricao())
                .membros(membros)
                .settings(getOrCreateSettings(entity).toDto())
                .build();
    }
}

