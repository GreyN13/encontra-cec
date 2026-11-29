package com.cec.encontra.itens;

import com.cec.encontra.devolucoes.DadosListagemDevolucao;
import com.cec.encontra.devolucoes.Devolucao;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(name = "ItemDetalhadoResposta", description = "Dados completos de um item, incluindo a devolução quando houver.")
public record DadosDetalhamentoItem(Long id, String nome, String descricao, LocalDate dataEncontrado,
                                    StatusItem status, String imagemUrl, LocalDateTime createdAt,
                                    Long categoriaId, String categoriaNome,
                                    Long localId, String localNome, String localBloco,
                                    DadosListagemDevolucao devolucao) {
    public DadosDetalhamentoItem(Item dados, Devolucao devolucao) {
        this(dados.getId(), dados.getNome(), dados.getDescricao(), dados.getDataEncontrado(),
                dados.getStatus(), dados.getImagemUrl(), dados.getCreatedAt(),
                dados.getCategoria().getId(), dados.getCategoria().getNome(),
                dados.getLocal().getId(), dados.getLocal().getNome(), dados.getLocal().getBloco(),
                devolucao == null ? null : new DadosListagemDevolucao(devolucao));
    }
}
