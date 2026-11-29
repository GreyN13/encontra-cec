package com.cec.encontra.itens;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record DadosAlteracaoItem(
        @Pattern(regexp = ".*\\S.*", message = "Nome do item não pode ficar em branco")
        @Size(max = 100, message = "Nome do item deve ter no máximo 100 caracteres") String nome,
        @Pattern(regexp = ".*\\S.*", message = "Descrição do item não pode ficar em branco")
        @Size(max = 255, message = "Descrição do item deve ter no máximo 255 caracteres") String descricao,
        @PastOrPresent(message = "Data em que o item foi encontrado não pode ser futura") LocalDate dataEncontrado,
        @Size(max = 500, message = "URL da imagem deve ter no máximo 500 caracteres") String imagemUrl,
        Long categoriaId,
        Long localId
) {
}
