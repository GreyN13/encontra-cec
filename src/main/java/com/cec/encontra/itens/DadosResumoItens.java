package com.cec.encontra.itens;

import java.util.List;

public record DadosResumoItens(
        long totalItens,
        long itensEncontrados,
        long itensDevolvidos,
        long totalCategorias,
        long totalLocais,
        List<DadosListagemItem> recentes
) {
}
