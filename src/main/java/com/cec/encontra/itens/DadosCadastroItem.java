package com.cec.encontra.itens;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record DadosCadastroItem(
        @NotBlank(message = "Nome do item é obrigatório")
        @Size(max = 100, message = "Nome do item deve ter no máximo 100 caracteres") String nome,
        @NotBlank(message = "Descrição do item é obrigatória")
        @Size(max = 255, message = "Descrição do item deve ter no máximo 255 caracteres") String descricao,
        @NotNull(message = "Data em que o item foi encontrado é obrigatória")
        @PastOrPresent(message = "Data em que o item foi encontrado não pode ser futura") LocalDate dataEncontrado,
        @Size(max = 500, message = "URL da imagem deve ter no máximo 500 caracteres") String imagemUrl,
        @NotNull(message = "Categoria é obrigatória") Long categoriaId,
        @NotNull(message = "Local é obrigatório") Long localId
) {
}
