package com.gerenciador.portifolio.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjetoRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotNull(message = "A data de início é obrigatória")
        LocalDate dataInicio,

        @NotNull(message = "A previsão de término é obrigatória")
        LocalDate previsaoTermino,

        LocalDate dataRealTermino,

        @NotNull(message = "O orçamento é obrigatório")
        @DecimalMin(value = "0.01", message = "O orçamento deve ser maior que zero")
        BigDecimal orcamentoTotal,

        String descricao,

        @NotNull(message = "O gerente é obrigatório")
        Long gerenteId
) {
}
