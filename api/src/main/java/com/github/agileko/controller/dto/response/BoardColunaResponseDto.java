package com.github.agileko.controller.dto.response;

import com.github.agileko.model.enums.StatusEnum;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardColunaResponseDto {
    private Long id;
    private String nome;
    private String cor;
    private StatusEnum categoria;
    private Integer ordem;
    private Integer limiteWip;
    private Long projetoId;
}
