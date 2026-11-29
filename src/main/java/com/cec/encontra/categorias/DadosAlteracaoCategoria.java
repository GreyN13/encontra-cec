package com.cec.encontra.categorias;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DadosAlteracaoCategoria(
        @Pattern(regexp = ".*\\S.*", message = "Nome da categoria não pode ficar em branco")
        @Size(max = 100, message = "Nome da categoria deve ter no máximo 100 caracteres") String nome,
        @Pattern(regexp = ".*\\S.*", message = "Descrição da categoria não pode ficar em branco")
        @Size(max = 255, message = "Descrição da categoria deve ter no máximo 255 caracteres") String descricao,
        Boolean ativo
) {
}
