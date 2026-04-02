package com.github.agileko.controller.dto;

import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TarefaFiltroDto {
    
    private String texto;
    
    private StatusEnum status;
    private PrioridadeEnum prioridade;
    private Long responsavelId;
    private Long projetoId;
    
    private LocalDateTime dataCriacaoInicio;
    private LocalDateTime dataCriacaoFim;
    
    private LocalDate prazoInicio;
    private LocalDate prazoFim;
    
    private String ordenarPor;
    private String direcao;
}

