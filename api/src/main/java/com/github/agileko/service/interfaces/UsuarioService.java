package com.github.agileko.service.interfaces;

import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UsuarioService {
    UsuarioResponseDto save(UsuarioDto usuarioDto);
    UsuarioResponseDto update(Long id, UsuarioDto usuarioSalvo);
    UsuarioResponseDto findById(Long id);
    Page<UsuarioResponseDto> findAll(Pageable pageable);
    void delete(Long id);
}
