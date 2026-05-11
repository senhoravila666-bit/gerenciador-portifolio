package com.gerenciador.portifolio.dto.response;

import com.gerenciador.portifolio.enuns.StatusProjeto;

import java.math.BigDecimal;
import java.util.Map;

public record RelatorioPortifolioResponse(

        Map<StatusProjeto, Long> quantidadePorStatus,
        Map<StatusProjeto, BigDecimal> totalOrcadoPorStatus,
        Double mediaDuracaoProjetosEncerradosEmDias,
        Long totalMembrosUnicos
) {
}
