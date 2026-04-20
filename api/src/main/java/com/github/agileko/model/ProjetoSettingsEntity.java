package com.github.agileko.model;

import com.github.agileko.controller.dto.ProjetoSettingsDto;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "projeto_settings_entity")
public class ProjetoSettingsEntity {

	public static final int DEFAULT_WIP_LIMIT = 5;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	@Builder.Default
	private boolean validarResponsavelMembroProjeto = true;

	@Column(nullable = false)
	@Builder.Default
	private boolean validarLimiteWip = true;

	@Column(nullable = false)
	@Builder.Default
	private int limiteWip = DEFAULT_WIP_LIMIT;

	@Column(nullable = false)
	@Builder.Default
	private boolean validarTransicaoConcluidoParaTodo = true;

	@Column(nullable = false)
	@Builder.Default
	private boolean validarFechamentoTarefaCriticaPorAdmin = true;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "projeto_id", nullable = false, unique = true)
	private ProjetoEntity projeto;

	public static ProjetoSettingsEntity criarPadrao() {
		return ProjetoSettingsEntity.builder().build();
	}

	public ProjetoSettingsDto toDto() {
		return ProjetoSettingsDto.builder()
				.validarResponsavelMembroProjeto(validarResponsavelMembroProjeto)
				.validarLimiteWip(validarLimiteWip)
				.limiteWip(limiteWip)
				.validarTransicaoConcluidoParaTodo(validarTransicaoConcluidoParaTodo)
				.validarFechamentoTarefaCriticaPorAdmin(validarFechamentoTarefaCriticaPorAdmin)
				.build();
	}
}

