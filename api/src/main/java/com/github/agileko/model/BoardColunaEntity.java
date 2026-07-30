package com.github.agileko.model;

import com.github.agileko.controller.dto.response.BoardColunaResponseDto;
import com.github.agileko.model.enums.StatusEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "board_coluna",
    indexes = {
        @Index(name = "idx_coluna_projeto", columnList = "projeto_id")
    }
)
public class BoardColunaEntity {

    public static final String COR_PADRAO = "#818cf8";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(length = 100)
    private String nome;

    @NotNull
    @Column(length = 20)
    private String cor;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private StatusEnum categoria;

    @NotNull
    private Integer ordem;

    private Integer limiteWip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ProjetoEntity projeto;

    public Long getProjetoId() {
        return projeto != null ? projeto.getId() : null;
    }

    public BoardColunaResponseDto toResponseDto() {
        return BoardColunaResponseDto.builder()
                .id(id)
                .nome(nome)
                .cor(cor)
                .categoria(categoria)
                .ordem(ordem)
                .limiteWip(limiteWip)
                .projetoId(getProjetoId())
                .build();
    }
}
