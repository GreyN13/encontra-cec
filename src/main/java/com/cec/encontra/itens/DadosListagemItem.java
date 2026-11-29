package com.cec.encontra.itens;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "ItemResposta", description = "Dados públicos de um item encontrado.")
public record DadosListagemItem(Long id, String nome, String descricao, LocalDate dataEncontrado,
                                StatusItem status, String imagemUrl,
                                Long categoriaId, String categoriaNome,
                                Long localId, String localNome, String localBloco) {
    public DadosListagemItem(Item dados) {
        this(dados.getId(), dados.getNome(), dados.getDescricao(), dados.getDataEncontrado(),
                dados.getStatus(), dados.getImagemUrl(),
                dados.getCategoria().getId(), dados.getCategoria().getNome(),
                dados.getLocal().getId(), dados.getLocal().getNome(), dados.getLocal().getBloco());
    }
}
