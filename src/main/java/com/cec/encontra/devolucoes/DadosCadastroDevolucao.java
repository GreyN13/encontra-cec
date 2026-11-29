package com.cec.encontra.devolucoes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record DadosCadastroDevolucao(
        @NotBlank(message = "Nome do recebedor é obrigatório")
        @Size(max = 100, message = "Nome do recebedor deve ter no máximo 100 caracteres") String nomeRecebedor,
        @NotBlank(message = "Turma ou setor é obrigatório")
        @Size(max = 100, message = "Turma ou setor deve ter no máximo 100 caracteres") String turmaOuSetor,
        @NotNull(message = "Data da devolução é obrigatória")
        @PastOrPresent(message = "Data da devolução não pode ser futura") LocalDate dataDevolucao,
        @Size(max = 255, message = "Observação deve ter no máximo 255 caracteres") String observacao
) {
}
