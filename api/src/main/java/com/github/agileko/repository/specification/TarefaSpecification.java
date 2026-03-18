package com.github.agileko.repository.specification;

import com.github.agileko.controller.dto.TarefaFiltroDto;
import com.github.agileko.model.TarefaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TarefaSpecification {

    public static Specification<TarefaEntity> comFiltros(TarefaFiltroDto filtro) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.getTexto() != null && !filtro.getTexto().isBlank()) {
                String textoLower = "%" + filtro.getTexto().toLowerCase() + "%";
                Predicate tituloLike = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("titulo")), textoLower);
                Predicate descricaoLike = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("descricao")), textoLower);
                predicates.add(criteriaBuilder.or(tituloLike, descricaoLike));
            }

            if (filtro.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), filtro.getStatus()));
            }

            if (filtro.getPrioridade() != null) {
                predicates.add(criteriaBuilder.equal(root.get("prioridade"), filtro.getPrioridade()));
            }

            if (filtro.getResponsavelId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("responsavel").get("id"), filtro.getResponsavelId()));
            }

            if (filtro.getProjetoId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("projeto").get("id"), filtro.getProjetoId()));
            }

            if (filtro.getDataCriacaoInicio() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("dataCriacao"), filtro.getDataCriacaoInicio()));
            }

            if (filtro.getDataCriacaoFim() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("dataCriacao"), filtro.getDataCriacaoFim()));
            }

            if (filtro.getPrazoInicio() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("prazo"), filtro.getPrazoInicio()));
            }
            if (filtro.getPrazoFim() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("prazo"), filtro.getPrazoFim()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Specification específica para busca textual.
     * Busca no título e descrição de forma case-insensitive.
     */
    public static Specification<TarefaEntity> buscaTextual(String texto) {
        return (root, query, criteriaBuilder) -> {
            if (texto == null || texto.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            
            String textoLower = "%" + texto.toLowerCase() + "%";
            Predicate tituloLike = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("titulo")), textoLower);
            Predicate descricaoLike = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("descricao")), textoLower);
            
            return criteriaBuilder.or(tituloLike, descricaoLike);
        };
    }
}

