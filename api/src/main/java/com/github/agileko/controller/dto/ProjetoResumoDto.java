package com.github.agileko.controller.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoResumoDto {
    private Long id;
    private String nome;
}