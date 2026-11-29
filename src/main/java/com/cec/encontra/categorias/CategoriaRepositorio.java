package com.cec.encontra.categorias;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {
    List<Categoria> findByAtivoTrue();

    List<Categoria> findByAtivoTrueAndNomeContainingIgnoreCase(String nome);

    Page<Categoria> findByAtivoTrue(Pageable pageable);

    Page<Categoria> findByAtivoTrueAndNomeContainingIgnoreCase(String nome, Pageable pageable);

    long countByAtivoTrue();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
