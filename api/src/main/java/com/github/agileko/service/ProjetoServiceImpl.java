package com.github.agileko.service;

import com.github.agileko.controller.dto.MembroDto;
import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import com.github.agileko.exception.ProjetoNaoEncontradoException;
import com.github.agileko.exception.UsuarioNaoEncontradoException;
import com.github.agileko.model.ProjetoEntity;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.repository.ProjetoRepository;
import com.github.agileko.repository.UsuarioRepository;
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

    @Override
    @Transactional
    public ProjetoResponseDto save(ProjetoDto projetoDto) {
        ProjetoEntity projeto = new ProjetoEntity();
        projeto.setNome(projetoDto.getNome());
        projeto.setDescricao(projetoDto.getDescricao());
        projeto.setMembros(new HashSet<>());
        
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
        
        return toResponseDto(projetoRepository.save(projeto));
    }

    @Override
    @Transactional
    public ProjetoResponseDto update(Long id, ProjetoDto projetoDto) {
        ProjetoEntity projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(id));
        
        projeto.setNome(projetoDto.getNome());
        projeto.setDescricao(projetoDto.getDescricao());
        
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
        ProjetoEntity projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(projetoId));

        UsuarioEntity usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));

        projeto.getMembros().add(usuario);
        return toResponseDto(projetoRepository.save(projeto));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetoResponseDto findById(Long id) {
        return projetoRepository.findById(id)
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
        ProjetoEntity projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(id));
        projetoRepository.delete(projeto);
    }

    @Override
    @Transactional
    public ProjetoResponseDto removerMembro(Long projetoId, Long usuarioId) {
        ProjetoEntity projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException(projetoId));

        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));
        
        projeto.getMembros().removeIf(membro -> membro.getId().equals(usuarioId));
        return toResponseDto(projetoRepository.save(projeto));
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
                .build();
    }
}

