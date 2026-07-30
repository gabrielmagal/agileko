package com.github.agileko.repository;

import com.github.agileko.model.BoardColunaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardColunaRepository extends JpaRepository<BoardColunaEntity, Long> {

    @Query("SELECT c FROM BoardColunaEntity c WHERE c.projeto.id = :projetoId ORDER BY c.ordem ASC")
    List<BoardColunaEntity> findByProjetoIdOrderByOrdemAsc(@Param("projetoId") Long projetoId);

    @Query("SELECT c FROM BoardColunaEntity c WHERE c.projeto IS NULL ORDER BY c.ordem ASC")
    List<BoardColunaEntity> findByProjetoIsNullOrderByOrdemAsc();

    @Query("SELECT COUNT(c) FROM BoardColunaEntity c WHERE c.projeto.id = :projetoId")
    long countByProjetoId(@Param("projetoId") Long projetoId);

    @Query("SELECT COUNT(c) FROM BoardColunaEntity c WHERE c.projeto IS NULL")
    long countByProjetoIsNull();
}
