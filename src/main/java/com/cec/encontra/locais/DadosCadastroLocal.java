package com.cec.encontra.locais;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DadosCadastroLocal(
        @NotBlank(message = "Nome do local é obrigatório")
        @Size(max = 100, message = "Nome do local deve ter no máximo 100 caracteres") String nome,
        @NotBlank(message = "Bloco do local é obrigatório")
        @Size(max = 100, message = "Bloco do local deve ter no máximo 100 caracteres") String bloco,
        @NotBlank(message = "Descrição do local é obrigatória")
        @Size(max = 255, message = "Descrição do local deve ter no máximo 255 caracteres") String descricao
) {
}
