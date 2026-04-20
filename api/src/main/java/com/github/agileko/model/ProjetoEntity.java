package com.github.agileko.model;

import com.github.agileko.controller.dto.ProjetoDto;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private String nome;

    @Column(length = 2000)
    private String descricao;

    @ManyToMany
    @JoinTable(
        name = "projeto_membros",
        joinColumns = @JoinColumn(name = "projeto_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    @Builder.Default
    private Set<UsuarioEntity> membros = new HashSet<>();

    @OneToMany(mappedBy = "projeto", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<TarefaEntity> tarefas = new HashSet<>();

    @OneToOne(mappedBy = "projeto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private ProjetoSettingsEntity settings = ProjetoSettingsEntity.criarPadrao();

    public void setSettings(ProjetoSettingsEntity settings) {
        this.settings = settings != null ? settings : ProjetoSettingsEntity.criarPadrao();
        this.settings.setProjeto(this);
    }

    @PrePersist
    @PreUpdate
    private void sincronizarSettings() {
        if (this.settings == null) {
            this.settings = ProjetoSettingsEntity.criarPadrao();
        }
        this.settings.setProjeto(this);
    }

    public ProjetoDto toDto() {
        return ProjetoDto.builder()
                .id(this.id)
                .nome(this.nome)
                .descricao(this.descricao)
                .membros(this.membros.stream().map(UsuarioEntity::toDto).toList())
                .tarefas(this.tarefas.stream().map(TarefaEntity::toDto).toList())
                .settings(this.settings != null ? this.settings.toDto() : ProjetoSettingsEntity.criarPadrao().toDto())
                .build();
    }
}

