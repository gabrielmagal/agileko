package com.github.agileko.controller;

import com.github.agileko.controller.dto.RelatorioProjetoDto;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.controller.dto.TarefaFiltroDto;
import com.github.agileko.controller.dto.response.TarefaHistoricoResponseDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import com.github.agileko.service.interfaces.TarefaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/tarefa")
public class TarefaController {

    @Autowired
    private TarefaService tarefaService;

    @PostMapping
    public ResponseEntity<TarefaResponseDto> criar(@Valid @RequestBody TarefaDto tarefaDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.save(tarefaDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TarefaResponseDto> atualizar(@PathVariable Long id, @Valid @RequestBody TarefaDto tarefaDto) {
        return ResponseEntity.ok(tarefaService.update(id, tarefaDto));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TarefaResponseDto> atualizarStatus(
            @PathVariable Long id,
            @RequestParam StatusEnum status) {
        return ResponseEntity.ok(tarefaService.atualizarStatus(id, status));
    }

    @PatchMapping("/{id}/coluna")
    public ResponseEntity<TarefaResponseDto> moverParaColuna(
            @PathVariable Long id,
            @RequestParam Long colunaId) {
        return ResponseEntity.ok(tarefaService.moverParaColuna(id, colunaId));
    }

    @PatchMapping("/{id}/responsavel")
    public ResponseEntity<TarefaResponseDto> atribuirResponsavel(
            @PathVariable Long id,
            @RequestParam(required = false) Long responsavelId) {
        return ResponseEntity.ok(tarefaService.atribuirResponsavel(id, responsavelId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TarefaResponseDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<TarefaResponseDto>> listarTodos(@PageableDefault(size = 20, sort = "dataCriacao") Pageable pageable) {
        return ResponseEntity.ok(tarefaService.findAll(pageable));
    }

    @GetMapping("/filtrar")
    public ResponseEntity<Page<TarefaResponseDto>> buscarComFiltros(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) StatusEnum status,
            @RequestParam(required = false) PrioridadeEnum prioridade,
            @RequestParam(required = false) Long responsavelId,
            @RequestParam(required = false) Long projetoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataCriacaoInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataCriacaoFim,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate prazoInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate prazoFim,
            @RequestParam(required = false, defaultValue = "dataCriacao") String ordenarPor,
            @RequestParam(required = false, defaultValue = "DESC") String direcao,
            @PageableDefault(size = 20) Pageable pageable) {
        
        TarefaFiltroDto filtro = TarefaFiltroDto.builder()
                .texto(texto)
                .status(status)
                .prioridade(prioridade)
                .responsavelId(responsavelId)
                .projetoId(projetoId)
                .dataCriacaoInicio(dataCriacaoInicio)
                .dataCriacaoFim(dataCriacaoFim)
                .prazoInicio(prazoInicio)
                .prazoFim(prazoFim)
                .ordenarPor(ordenarPor)
                .direcao(direcao)
                .build();
        
        return ResponseEntity.ok(tarefaService.buscarComFiltros(filtro, pageable));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<TarefaResponseDto>> buscarPorTexto(@RequestParam String texto) {
        return ResponseEntity.ok(tarefaService.buscarPorTexto(texto));
    }

    @GetMapping("/projeto/{projetoId}")
    public ResponseEntity<List<TarefaResponseDto>> listarPorProjeto(@PathVariable Long projetoId) {
        return ResponseEntity.ok(tarefaService.findByProjeto(projetoId));
    }

    @GetMapping("/projeto/{projetoId}/relatorio")
    public ResponseEntity<RelatorioProjetoDto> gerarRelatorioProjeto(@PathVariable Long projetoId) {
        return ResponseEntity.ok(tarefaService.gerarRelatorioProjeto(projetoId));
    }

    @GetMapping("/responsavel/{responsavelId}")
    public ResponseEntity<List<TarefaResponseDto>> listarPorResponsavel(@PathVariable Long responsavelId) {
        return ResponseEntity.ok(tarefaService.findByResponsavel(responsavelId));
    }

    @GetMapping("/projeto/{projetoId}/status/{status}")
    public ResponseEntity<List<TarefaResponseDto>> listarPorProjetoEStatus(
            @PathVariable Long projetoId, 
            @PathVariable StatusEnum status) {
        return ResponseEntity.ok(tarefaService.findByProjetoAndStatus(projetoId, status));
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<List<TarefaHistoricoResponseDto>> buscarHistorico(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.findHistorico(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        tarefaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

