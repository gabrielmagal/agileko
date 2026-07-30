package com.github.agileko.controller.dto;

import com.github.agileko.model.enums.StatusEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardColunaDto {

    @NotBlank(message = "Nome da coluna é obrigatório")
    @Size(min = 2, max = 100, message = "Nome da coluna deve ter entre 2 e 100 caracteres")
    private String nome;

    @Size(max = 20, message = "Cor deve ter no máximo 20 caracteres")
    private String cor;

    @NotNull(message = "Categoria é obrigatória")
    private StatusEnum categoria;

    @Min(value = 1, message = "Limite WIP deve ser no mínimo 1")
    private Integer limiteWip;

    private Long projetoId;
}
