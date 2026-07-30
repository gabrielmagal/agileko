package com.github.agileko.controller.dto.response;

import com.github.agileko.controller.dto.ProjetoResumoDto;
import com.github.agileko.controller.dto.ResponsavelDto;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TarefaResponseDto {
    private Long id;
    private String titulo;
    private String descricao;
    private StatusEnum status;
    private BoardColunaResponseDto coluna;
    private PrioridadeEnum prioridade;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private LocalDate prazo;
    private ResponsavelDto responsavel;
    private ProjetoResumoDto projeto;

    public TarefaDto toDto() {
        return TarefaDto.builder()
                .id(this.id)
                .titulo(this.titulo)
                .descricao(this.descricao)
                .status(this.status)
                .prioridade(this.prioridade)
                .prazo(this.prazo)
                .responsavelId(this.responsavel != null ? this.responsavel.getId() : null)
                .projetoId(this.projeto != null ? this.projeto.getId() : null)
                .build();
    }
}

