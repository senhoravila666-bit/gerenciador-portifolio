package com.gerenciador.portifolio.dto.response;

import com.gerenciador.portifolio.domain.Projeto;
import com.gerenciador.portifolio.enuns.ClassificacaoRisco;
import com.gerenciador.portifolio.enuns.StatusProjeto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public record ProjetoResponse(

        Long id,
        String nome,
        LocalDate dataInicio,
        LocalDate previsaoTermino,
        LocalDate dataRealTermino,
        BigDecimal orcamentoTotal,
        String descricao,
        StatusProjeto status,
        ClassificacaoRisco classificacaoRisco,
        MembroResponse gerente,
        Set<MembroResponse> membros
) {
    public static ProjetoResponse from(
            Projeto projeto,
            ClassificacaoRisco risco,
            MembroResponse gerente,
            Set<MembroResponse> membros
    ) {
        return new ProjetoResponse(
                projeto.getId(),
                projeto.getNome(),
                projeto.getDataInicio(),
                projeto.getPrevisaoTermino(),
                projeto.getDataRealTermino(),
                projeto.getOrcamentoTotal(),
                projeto.getDescricao(),
                projeto.getStatus(),
                risco,
                gerente,
                membros
        );
    }
}
