package com.github.agileko.controller.dto.response;

import com.github.agileko.model.enums.ProfileEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {
    private String token;
    private String tipo;
    private Long id;
    private String nome;
    private String email;
    private ProfileEnum profile;
}

