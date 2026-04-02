package com.github.agileko.repository;

import com.github.agileko.model.TarefaHistoricoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TarefaHistoricoRepository extends JpaRepository<TarefaHistoricoEntity, Long> {

    @Query("SELECT h FROM TarefaHistoricoEntity h " +
           "LEFT JOIN FETCH h.alteradoPor " +
           "WHERE h.tarefa.id = :tarefaId " +
           "ORDER BY h.dataAlteracao DESC")
    List<TarefaHistoricoEntity> findByTarefaIdOrderByDataAlteracaoDesc(@Param("tarefaId") Long tarefaId);
}

