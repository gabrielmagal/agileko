package com.github.agileko.controller.dto.response;

import com.github.agileko.controller.dto.ResponsavelDto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TarefaHistoricoResponseDto {
    private Long id;
    private Long tarefaId;
    private String tarefaTitulo;
    private ResponsavelDto alteradoPor;
    private LocalDateTime dataAlteracao;
    private String campo;
    private String valorAnterior;
    private String valorNovo;
}

