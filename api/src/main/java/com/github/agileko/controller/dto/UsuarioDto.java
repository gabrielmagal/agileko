package com.github.agileko.controller.dto;

import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.model.enums.ProfileEnum;
import com.github.agileko.model.UsuarioEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDto {
    private Long id;
    
    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres")
    private String nome;
    
    private String senha;
    
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    private String email;
    
    @NotNull(message = "Perfil é obrigatório")
    private ProfileEnum profile;

    public UsuarioEntity toEntity() {
            return new UsuarioEntity(
                this.id,
                this.nome,
                this.senha,
                this.email,
                this.profile
            );
    }

    public UsuarioResponseDto toResponseDto() {
        return new UsuarioResponseDto(
            this.id,
            this.nome,
            this.email,
            this.profile
        );
    }
}
