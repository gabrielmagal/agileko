package com.github.agileko.controller.dto;

import com.github.agileko.model.ProjetoSettingsEntity;
import jakarta.validation.constraints.Min;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoSettingsDto {

    @Builder.Default
    private Boolean validarResponsavelMembroProjeto = true;

    @Builder.Default
    private Boolean validarLimiteWip = true;

    @Min(value = 1, message = "Limite WIP deve ser maior que zero")
    @Builder.Default
    private Integer limiteWip = ProjetoSettingsEntity.DEFAULT_WIP_LIMIT;

    @Builder.Default
    private Boolean validarTransicaoConcluidoParaTodo = true;

    @Builder.Default
    private Boolean validarFechamentoTarefaCriticaPorAdmin = true;
}

