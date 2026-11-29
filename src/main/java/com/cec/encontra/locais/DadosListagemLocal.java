package com.cec.encontra.locais;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LocalResposta", description = "Dados públicos de um local da escola.")
public record DadosListagemLocal(Long id, String nome, String bloco, String descricao, Boolean ativo) {
    public DadosListagemLocal(Local dados) {
        this(dados.getId(), dados.getNome(), dados.getBloco(), dados.getDescricao(), dados.getAtivo());
    }
}
