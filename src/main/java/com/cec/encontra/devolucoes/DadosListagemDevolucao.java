package com.cec.encontra.devolucoes;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "DevolucaoResposta", description = "Dados do histórico de devolução de um item.")
public record DadosListagemDevolucao(Long id, Long itemId, String nomeRecebedor, String turmaOuSetor,
                                     LocalDate dataDevolucao, String observacao) {
    public DadosListagemDevolucao(Devolucao dados) {
        this(dados.getId(), dados.getItem().getId(), dados.getNomeRecebedor(), dados.getTurmaOuSetor(),
                dados.getDataDevolucao(), dados.getObservacao());
    }
}
