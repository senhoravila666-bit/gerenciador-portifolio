package com.gerenciador.portifolio.dto.request;


import com.gerenciador.portifolio.enuns.Atribuicao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MembroRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotNull(message = "A atribuição é obrigatória")
        Atribuicao atribuicao
) {
}
