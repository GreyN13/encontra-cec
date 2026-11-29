package com.cec.encontra.devolucoes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DevolucaoRepositorio extends JpaRepository<Devolucao, Long> {
    Optional<Devolucao> findFirstByItemId(Long itemId);

    boolean existsByItemId(Long itemId);

    @Query("""
            SELECT d FROM devolucoes d
            JOIN FETCH d.item i
            LEFT JOIN FETCH i.categoria
            LEFT JOIN FETCH i.local
            WHERE (:texto IS NULL
                   OR LOWER(d.nomeRecebedor) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(d.turmaOuSetor) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(i.nome) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:dataInicial IS NULL OR d.dataDevolucao >= :dataInicial)
              AND (:dataFinal IS NULL OR d.dataDevolucao <= :dataFinal)
            ORDER BY d.dataDevolucao DESC, d.id DESC
            """)
    List<Devolucao> filtrar(
            @Param("texto") String texto,
            @Param("dataInicial") LocalDate dataInicial,
            @Param("dataFinal") LocalDate dataFinal
    );
}
