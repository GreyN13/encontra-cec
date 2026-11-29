package com.cec.encontra.categorias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DadosCadastroCategoria(
        @NotBlank(message = "Nome da categoria é obrigatório")
        @Size(max = 100, message = "Nome da categoria deve ter no máximo 100 caracteres") String nome,
        @NotBlank(message = "Descrição da categoria é obrigatória")
        @Size(max = 255, message = "Descrição da categoria deve ter no máximo 255 caracteres") String descricao
) {
}
