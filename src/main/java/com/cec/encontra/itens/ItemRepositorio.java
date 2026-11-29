package com.cec.encontra.itens;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ItemRepositorio extends JpaRepository<Item, Long> {

    @Query("""
            select i from itens i
            where (:texto is null
                   or lower(i.nome) like lower(concat('%', :texto, '%'))
                   or lower(i.descricao) like lower(concat('%', :texto, '%')))
              and (:status is null or i.status = :status)
              and (:categoriaId is null or i.categoria.id = :categoriaId)
              and (:localId is null or i.local.id = :localId)
              and (:dataInicial is null or i.dataEncontrado >= :dataInicial)
              and (:dataFinal is null or i.dataEncontrado <= :dataFinal)
            """)
    Page<Item> filtrar(@Param("texto") String texto,
                       @Param("status") StatusItem status,
                       @Param("categoriaId") Long categoriaId,
                       @Param("localId") Long localId,
                       @Param("dataInicial") LocalDate dataInicial,
                       @Param("dataFinal") LocalDate dataFinal,
                       Pageable paginacao);

    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByLocalId(Long localId);

    boolean existsByCategoriaIdAndStatus(Long categoriaId, StatusItem status);

    boolean existsByLocalIdAndStatus(Long localId, StatusItem status);

    boolean existsByNomeIgnoreCaseAndDataEncontradoAndLocalId(String nome, LocalDate dataEncontrado, Long localId);

    boolean existsByNomeIgnoreCaseAndDataEncontradoAndLocalIdAndIdNot(String nome, LocalDate dataEncontrado, Long localId, Long id);

    long countByStatus(StatusItem status);

    List<Item> findTop3ByOrderByDataEncontradoDescIdDesc();
}
