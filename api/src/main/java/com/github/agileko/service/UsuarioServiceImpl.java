package com.github.agileko.service;

import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.exception.UsuarioNaoEncontradoException;
import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.repository.UsuarioRepository;
import com.github.agileko.service.interfaces.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UsuarioResponseDto save(UsuarioDto usuarioDto) {
        UsuarioEntity usuario = usuarioDto.toEntity();
        usuario.setSenha(passwordEncoder.encode(usuarioDto.getSenha()));
        return usuarioRepository.save(usuario).toResponseDto();
    }

    @Override
    public UsuarioResponseDto update(Long id, UsuarioDto usuarioDto) {
        UsuarioEntity existingUser = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
        
        existingUser.setNome(usuarioDto.getNome());
        existingUser.setEmail(usuarioDto.getEmail());
        existingUser.setProfile(usuarioDto.getProfile());
        
        if (usuarioDto.getSenha() != null && !usuarioDto.getSenha().isEmpty()) {
            existingUser.setSenha(passwordEncoder.encode(usuarioDto.getSenha()));
        }
        
        return usuarioRepository.save(existingUser).toResponseDto();
    }

    @Override
    public UsuarioResponseDto findById(Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioEntity::toResponseDto)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
    }

    @Override
    public Page<UsuarioResponseDto> findAll(Pageable pageable) {
        return usuarioRepository.findAll(pageable)
                .map(UsuarioEntity::toResponseDto);
    }

    @Override
    public void delete(Long id) {
        usuarioRepository.findById(id).ifPresentOrElse(
                user -> usuarioRepository.delete(user),
                () -> {
                    throw new UsuarioNaoEncontradoException(id);
                }
        );
    }
}
