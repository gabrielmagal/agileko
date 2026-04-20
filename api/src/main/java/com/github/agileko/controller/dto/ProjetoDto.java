package com.github.agileko.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoDto {
    private Long id;
    
    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    private String nome;
    
    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    private String descricao;
    
    private Set<Long> membrosIds;

    @Valid
    private ProjetoSettingsDto settings;

    @Builder.Default
    private List<UsuarioDto> membros = new ArrayList<>();

    @Builder.Default
    private List<TarefaDto> tarefas = new ArrayList<>();
}

