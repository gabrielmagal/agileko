package com.github.agileko.controller.dto;

import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TarefaFiltroDto {
    
    // Busca textual (título ou descrição)
    private String texto;
    
    private StatusEnum status;
    private PrioridadeEnum prioridade;
    private Long responsavelId;
    private Long projetoId;
    
    // Range de datas para data de criação
    private LocalDateTime dataCriacaoInicio;
    private LocalDateTime dataCriacaoFim;
    
    // Range de datas para prazo/deadline
    private LocalDateTime prazoInicio;
    private LocalDateTime prazoFim;
    
    // Ordenação
    private String ordenarPor; // prioridade, dataCriacao, prazo
    private String direcao; // ASC, DESC
}

