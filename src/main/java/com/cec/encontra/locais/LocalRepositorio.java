package com.cec.encontra.locais;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LocalRepositorio extends JpaRepository<Local, Long> {
    List<Local> findByAtivoTrue();

    @Query("""
            SELECT l FROM locais l
            WHERE l.ativo = true
              AND (:nome IS NULL OR LOWER(l.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
              AND (:bloco IS NULL OR LOWER(l.bloco) LIKE LOWER(CONCAT('%', :bloco, '%')))
            """)
    List<Local> filtrarAtivos(@Param("nome") String nome, @Param("bloco") String bloco);

    @Query("""
            SELECT l FROM locais l
            WHERE l.ativo = true
              AND (:nome IS NULL OR LOWER(l.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
              AND (:bloco IS NULL OR LOWER(l.bloco) LIKE LOWER(CONCAT('%', :bloco, '%')))
            """)
    Page<Local> filtrarAtivos(@Param("nome") String nome, @Param("bloco") String bloco, Pageable pageable);

    long countByAtivoTrue();

    boolean existsByNomeIgnoreCaseAndBlocoIgnoreCase(String nome, String bloco);

    boolean existsByNomeIgnoreCaseAndBlocoIgnoreCaseAndIdNot(String nome, String bloco, Long id);
}
