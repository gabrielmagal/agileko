package com.github.agileko.controller.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembroDto {
    private Long id;
    private String nome;
    private String email;
}