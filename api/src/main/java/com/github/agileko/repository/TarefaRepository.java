package com.github.agileko.repository;

import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.enums.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TarefaRepository extends JpaRepository<TarefaEntity, Long>, JpaSpecificationExecutor<TarefaEntity> {
    
    @Query("SELECT DISTINCT t FROM TarefaEntity t " +
           "LEFT JOIN FETCH t.projeto p " +
           "LEFT JOIN FETCH p.membros " +
           "LEFT JOIN FETCH p.settings " +
           "LEFT JOIN FETCH t.responsavel " +
           "WHERE t.id = :id")
    Optional<TarefaEntity> findByIdWithProjetoAndMembros(@Param("id") Long id);
    
    List<TarefaEntity> findByProjetoId(Long projetoId);
    List<TarefaEntity> findByResponsavelId(Long responsavelId);
    List<TarefaEntity> findByProjetoIdAndStatus(Long projetoId, StatusEnum status);
    List<TarefaEntity> findByResponsavelIdAndStatus(Long responsavelId, StatusEnum status);
    
    @Query("SELECT t.status, COUNT(t) FROM TarefaEntity t WHERE t.projeto.id = :projetoId GROUP BY t.status")
    List<Object[]> countByProjetoIdGroupByStatus(@Param("projetoId") Long projetoId);
    
    @Query("SELECT t.prioridade, COUNT(t) FROM TarefaEntity t WHERE t.projeto.id = :projetoId GROUP BY t.prioridade")
    List<Object[]> countByProjetoIdGroupByPrioridade(@Param("projetoId") Long projetoId);
    
    long countByProjetoId(Long projetoId);
}

