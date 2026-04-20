package com.github.agileko.repository;

import com.github.agileko.model.ProjetoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjetoRepository extends JpaRepository<ProjetoEntity, Long> {
    List<ProjetoEntity> findByMembrosId(Long usuarioId);
    
    @Query("SELECT DISTINCT p FROM ProjetoEntity p LEFT JOIN FETCH p.membros LEFT JOIN FETCH p.settings WHERE p.id = :id")
    Optional<ProjetoEntity> findByIdWithMembros(@Param("id") Long id);
}

