package com.github.agileko.controller.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponsavelDto {
    private Long id;
    private String nome;
    private String email;
}