package com.github.agileko.controller.dto.response;

import com.github.agileko.controller.dto.MembroDto;
import com.github.agileko.controller.dto.ProjetoDto;
import com.github.agileko.controller.dto.ProjetoSettingsDto;
import com.github.agileko.controller.dto.UsuarioDto;
import lombok.*;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoResponseDto {
    private Long id;
    private String nome;
    private String descricao;
    private Set<MembroDto> membros;
    private ProjetoSettingsDto settings;

    public ProjetoDto toDto() {
        return ProjetoDto.builder()
                .id(this.id)
                .nome(this.nome)
                .descricao(this.descricao)
                .membros(this.membros != null ? this.membros.stream()
                        .map(membro -> UsuarioDto.builder()
                                .id(membro.getId())
                                .nome(membro.getNome())
                                .email(membro.getEmail())
                                .build())
                        .toList() : List.of())
                .settings(this.settings)
                .build();
    }
}

