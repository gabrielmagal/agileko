package com.github.agileko.controller;

import com.github.agileko.controller.dto.BoardColunaDto;
import com.github.agileko.controller.dto.response.BoardColunaResponseDto;
import com.github.agileko.service.interfaces.BoardColunaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coluna")
public class BoardColunaController {

    @Autowired
    private BoardColunaService colunaService;

    @GetMapping
    public ResponseEntity<List<BoardColunaResponseDto>> listar(@RequestParam(required = false) Long projetoId) {
        return ResponseEntity.ok(colunaService.listar(projetoId));
    }

    @PostMapping
    public ResponseEntity<BoardColunaResponseDto> criar(@Valid @RequestBody BoardColunaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(colunaService.criar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BoardColunaResponseDto> atualizar(@PathVariable Long id, @Valid @RequestBody BoardColunaDto dto) {
        return ResponseEntity.ok(colunaService.atualizar(id, dto));
    }

    @PatchMapping("/reordenar")
    public ResponseEntity<List<BoardColunaResponseDto>> reordenar(@RequestBody List<Long> colunaIds) {
        return ResponseEntity.ok(colunaService.reordenar(colunaIds));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @RequestParam(required = false) Long destinoId) {
        colunaService.excluir(id, destinoId);
        return ResponseEntity.noContent().build();
    }
}
