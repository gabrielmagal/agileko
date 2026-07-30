package com.github.agileko.model;

import com.github.agileko.controller.dto.ProjetoResumoDto;
import com.github.agileko.controller.dto.ResponsavelDto;
import com.github.agileko.controller.dto.TarefaDto;
import com.github.agileko.controller.dto.response.TarefaResponseDto;
import com.github.agileko.model.enums.PrioridadeEnum;
import com.github.agileko.model.enums.StatusEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "tarefa_entity",
    indexes = {
        @Index(name = "idx_tarefa_titulo", columnList = "titulo"),
        @Index(name = "idx_tarefa_status", columnList = "status"),
        @Index(name = "idx_tarefa_prioridade", columnList = "prioridade"),
        @Index(name = "idx_tarefa_projeto", columnList = "projeto_id"),
        @Index(name = "idx_tarefa_prazo", columnList = "prazo"),
        @Index(name = "idx_tarefa_data_criacao", columnList = "dataCriacao"),
        @Index(name = "idx_tarefa_coluna", columnList = "coluna_id")
    }
)
public class TarefaEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private String titulo;

    @Column(length = 4000)
    private String descricao;

    @NotNull
    @Enumerated(EnumType.STRING)
    private StatusEnum status;

    @NotNull
    @Enumerated(EnumType.STRING)
    private PrioridadeEnum prioridade;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime dataCriacao;

    @UpdateTimestamp
    private LocalDateTime dataAtualizacao;

    private LocalDate prazo;

    @ManyToOne
    @JoinColumn(name = "responsavel_id")
    private UsuarioEntity responsavel;

    @ManyToOne
    @JoinColumn(name = "projeto_id")
    private ProjetoEntity projeto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coluna_id")
    private BoardColunaEntity coluna;

    @OneToMany(mappedBy = "tarefa", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<TarefaHistoricoEntity> historicos = new HashSet<>();

    /**
     * Move a tarefa para uma coluna mantendo o status sincronizado com a categoria da coluna.
     */
    public void moverParaColuna(BoardColunaEntity novaColuna) {
        this.coluna = novaColuna;
        if (novaColuna != null) {
            this.status = novaColuna.getCategoria();
        }
    }

    public TarefaDto toDto() {
        return TarefaDto.builder()
                .id(this.id)
                .titulo(this.titulo)
                .descricao(this.descricao)
                .status(this.status)
                .prioridade(this.prioridade)
                .prazo(this.prazo)
                .responsavelId(this.responsavel != null ? this.responsavel.getId() : null)
                .projetoId(this.projeto != null ? this.projeto.getId() : null)
                .build();
    }

    public TarefaResponseDto toResponseDto() {
        ResponsavelDto responsavelDto = null;
        if (getResponsavel() != null) {
            responsavelDto = ResponsavelDto.builder()
                    .id(getResponsavel().getId())
                    .nome(getResponsavel().getNome())
                    .email(getResponsavel().getEmail())
                    .build();
        }

        ProjetoResumoDto projetoDto = null;
        if (getProjeto() != null) {
            projetoDto = ProjetoResumoDto.builder()
                    .id(getProjeto().getId())
                    .nome(getProjeto().getNome())
                    .build();
        }

        return TarefaResponseDto.builder()
                .id(getId())
                .titulo(getTitulo())
                .descricao(getDescricao())
                .status(getStatus())
                .coluna(getColuna() != null ? getColuna().toResponseDto() : null)
                .prioridade(getPrioridade())
                .dataCriacao(getDataCriacao())
                .dataAtualizacao(getDataAtualizacao())
                .prazo(getPrazo())
                .responsavel(responsavelDto)
                .projeto(projetoDto)
                .build();
    }
}

