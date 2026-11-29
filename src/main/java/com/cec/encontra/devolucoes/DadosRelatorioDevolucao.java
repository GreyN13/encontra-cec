package com.cec.encontra.devolucoes;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "DevolucaoRelatorio", description = "Registro completo de devolução com dados do item.")
public record DadosRelatorioDevolucao(
        Long id,
        Long itemId,
        String itemNome,
        String categoriaNome,
        String localNome,
        String nomeRecebedor,
        String turmaOuSetor,
        LocalDate dataDevolucao,
        String observacao
) {
    public DadosRelatorioDevolucao(Devolucao d) {
        this(
                d.getId(),
                d.getItem() != null ? d.getItem().getId() : null,
                d.getItem() != null ? d.getItem().getNome() : null,
                (d.getItem() != null && d.getItem().getCategoria() != null) ? d.getItem().getCategoria().getNome() : null,
                (d.getItem() != null && d.getItem().getLocal() != null) ? d.getItem().getLocal().getNome() : null,
                d.getNomeRecebedor(),
                d.getTurmaOuSetor(),
                d.getDataDevolucao(),
                d.getObservacao()
        );
    }
}
