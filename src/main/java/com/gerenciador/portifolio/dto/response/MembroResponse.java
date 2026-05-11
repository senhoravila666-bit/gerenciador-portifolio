package com.gerenciador.portifolio.dto.response;

import com.gerenciador.portifolio.enuns.Atribuicao;

public record MembroResponse(

        Long id,
        String nome,
        Atribuicao atribuicao
) {

}
