package com.github.agileko.controller;

import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.ProjetoSettingsDto;
import com.github.agileko.controller.dto.response.ProjetoResponseDto;
import com.github.agileko.service.interfaces.ProjetoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projeto")
public class ProjetoController {

    @Autowired
    private ProjetoService projetoService;

    @PostMapping
    public ResponseEntity<ProjetoResponseDto> criar(@Valid @RequestBody ProjetoDto projetoDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projetoService.save(projetoDto));
    }

    @PostMapping("/{projetoId}/membros/{usuarioId}")
    public ResponseEntity<ProjetoResponseDto> adicionarMembro(
            @PathVariable Long projetoId,
            @PathVariable Long usuarioId) {
        return ResponseEntity.ok(projetoService.adicionarMembro(projetoId, usuarioId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjetoResponseDto> atualizar(@PathVariable Long id, @Valid @RequestBody ProjetoDto projetoDto) {
        return ResponseEntity.ok(projetoService.update(id, projetoDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjetoResponseDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.findById(id));
    }

    @GetMapping("/{id}/settings")
    public ResponseEntity<ProjetoSettingsDto> buscarSettings(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.findSettingsByProjetoId(id));
    }

    @GetMapping
    public ResponseEntity<Page<ProjetoResponseDto>> listarTodos(@PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(projetoService.findAll(pageable));
    }

    @GetMapping("/membro/{usuarioId}")
    public ResponseEntity<List<ProjetoResponseDto>> listarPorMembro(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(projetoService.findByMembro(usuarioId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        projetoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{projetoId}/membros/{usuarioId}")
    public ResponseEntity<ProjetoResponseDto> removerMembro(
            @PathVariable Long projetoId,
            @PathVariable Long usuarioId) {
        return ResponseEntity.ok(projetoService.removerMembro(projetoId, usuarioId));
    }

    @PatchMapping("/{id}/settings")
    public ResponseEntity<ProjetoSettingsDto> atualizarSettings(
            @PathVariable Long id,
            @Valid @RequestBody ProjetoSettingsDto settingsDto) {
        return ResponseEntity.ok(projetoService.updateSettings(id, settingsDto));
    }
}

