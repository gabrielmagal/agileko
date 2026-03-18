package com.github.agileko.controller.dto;

import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TarefaDto {
    private Long id;
    
    @NotBlank(message = "Título é obrigatório")
    @Size(min = 3, max = 100, message = "Título deve ter entre 3 e 100 caracteres")
    private String titulo;
    
    @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres")
    private String descricao;
    
    @NotNull(message = "Status é obrigatório")
    private StatusEnum status;
    
    @NotNull(message = "Prioridade é obrigatória")
    private PrioridadeEnum prioridade;
    
    @FutureOrPresent(message = "Prazo deve ser uma data presente ou futura")
    private LocalDateTime prazo;
    
    private Long responsavelId;
    
    @NotNull(message = "Projeto é obrigatório")
    private Long projetoId;

    public TarefaEntity toEntity() {
        return TarefaEntity.builder()
                .id(this.id)
                .titulo(this.titulo)
                .descricao(this.descricao)
                .status(this.status)
                .prioridade(this.prioridade)
                .prazo(this.prazo)
                .build();
    }
}

