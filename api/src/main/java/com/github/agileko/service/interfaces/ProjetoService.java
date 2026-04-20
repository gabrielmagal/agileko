package com.github.agileko.service.interfaces;

import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.ProjetoSettingsDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProjetoService {
    ProjetoResponseDto save(ProjetoDto projetoDto);
    ProjetoResponseDto update(Long id, ProjetoDto projetoDto);
    ProjetoResponseDto findById(Long id);
    Page<ProjetoResponseDto> findAll(Pageable pageable);
    List<ProjetoResponseDto> findByMembro(Long usuarioId);
    void delete(Long id);
    ProjetoResponseDto adicionarMembro(Long projetoId, Long usuarioId);
    ProjetoResponseDto removerMembro(Long projetoId, Long usuarioId);
    ProjetoSettingsDto findSettingsByProjetoId(Long projetoId);
    ProjetoSettingsDto updateSettings(Long projetoId, ProjetoSettingsDto settingsDto);
}

