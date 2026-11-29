package com.cec.encontra.categorias;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "CategoriaResposta", description = "Dados públicos de uma categoria de itens.")
public record DadosListagemCategoria(Long id, String nome, String descricao, Boolean ativo) {
    public DadosListagemCategoria(Categoria dados) {
        this(dados.getId(), dados.getNome(), dados.getDescricao(), dados.getAtivo());
    }
}
