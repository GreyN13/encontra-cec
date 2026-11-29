package com.cec.encontra.locais;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DadosAlteracaoLocal(
        @Pattern(regexp = ".*\\S.*", message = "Nome do local não pode ficar em branco")
        @Size(max = 100, message = "Nome do local deve ter no máximo 100 caracteres") String nome,
        @Pattern(regexp = ".*\\S.*", message = "Bloco do local não pode ficar em branco")
        @Size(max = 100, message = "Bloco do local deve ter no máximo 100 caracteres") String bloco,
        @Pattern(regexp = ".*\\S.*", message = "Descrição do local não pode ficar em branco")
        @Size(max = 255, message = "Descrição do local deve ter no máximo 255 caracteres") String descricao,
        Boolean ativo
) {
}
