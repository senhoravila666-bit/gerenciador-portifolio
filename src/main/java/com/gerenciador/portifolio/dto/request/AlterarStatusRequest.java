package com.gerenciador.portifolio.dto.request;


import com.gerenciador.portifolio.enuns.StatusProjeto;
import jakarta.validation.constraints.NotNull;

public record AlterarStatusRequest(

        @NotNull(message = "O novo status é obrigatório")
        StatusProjeto novoStatus
) {
}
