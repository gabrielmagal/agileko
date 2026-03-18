package com.github.agileko.controller.dto.response;

import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.ProfileEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioResponseDto {
    private Long id;
    private String nome;
    private String email;
    private ProfileEnum profile;

    public UsuarioEntity toEntity() {
        return new UsuarioEntity(
            this.id,
            this.nome,
            null,
            this.email,
            this.profile
        );
    }
}
