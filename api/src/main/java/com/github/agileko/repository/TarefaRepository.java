package com.github.agileko.repository;

import com.github.agileko.model.BoardColunaEntity;
import com.github.agileko.model.TarefaEntity;
import com.github.agileko.model.enums.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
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

    long countByColunaId(Long colunaId);

    @Modifying
    @Query("UPDATE TarefaEntity t SET t.coluna = :destino, t.status = :status WHERE t.coluna = :origem")
    void moverTarefasDeColuna(@Param("origem") BoardColunaEntity origem,
                              @Param("destino") BoardColunaEntity destino,
                              @Param("status") StatusEnum status);

    @Modifying
    @Query("UPDATE TarefaEntity t SET t.status = :status WHERE t.coluna = :coluna")
    void sincronizarStatusPorColuna(@Param("coluna") BoardColunaEntity coluna,
                                    @Param("status") StatusEnum status);

    @Query("SELECT c.nome, COUNT(t) FROM TarefaEntity t JOIN t.coluna c WHERE t.projeto.id = :projetoId GROUP BY c.id, c.nome, c.ordem ORDER BY c.ordem")
    List<Object[]> countByProjetoIdGroupByColuna(@Param("projetoId") Long projetoId);
}

