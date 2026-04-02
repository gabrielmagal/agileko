package com.github.agileko.model;

import com.github.agileko.controller.dto.ResponsavelDto;
import com.github.agileko.controller.dto.response.TarefaHistoricoResponseDto;
import com.github.agileko.model.enums.CampoAlteradoEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "tarefa_historico",
    indexes = {
        @Index(name = "idx_historico_tarefa", columnList = "tarefa_id"),
        @Index(name = "idx_historico_data",   columnList = "dataAlteracao")
    }
)
public class TarefaHistoricoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarefa_id", nullable = false)
    private TarefaEntity tarefa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alterado_por_id")
    private UsuarioEntity alteradoPor;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime dataAlteracao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CampoAlteradoEnum campo;

    @Column(length = 2000)
    private String valorAnterior;

    @Column(length = 2000)
    private String valorNovo;

    public TarefaHistoricoResponseDto toResponseDto() {
        ResponsavelDto alteradoPorDto = null;
        if (this.alteradoPor != null) {
            alteradoPorDto = ResponsavelDto.builder()
                    .id(this.alteradoPor.getId())
                    .nome(this.alteradoPor.getNome())
                    .email(this.alteradoPor.getEmail())
                    .build();
        }

        return TarefaHistoricoResponseDto.builder()
                .id(this.id)
                .tarefaId(this.tarefa.getId())
                .tarefaTitulo(this.tarefa.getTitulo())
                .alteradoPor(alteradoPorDto)
                .dataAlteracao(this.dataAlteracao)
                .campo(this.campo.name())
                .valorAnterior(this.valorAnterior)
                .valorNovo(this.valorNovo)
                .build();
    }
}

