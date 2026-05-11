package com.gerenciador.portifolio.service.util;

import com.gerenciador.portifolio.domain.Projeto;
import com.gerenciador.portifolio.enuns.ClassificacaoRisco;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

public class RiscoService {

    private static final Logger log = LoggerFactory.getLogger(RiscoService.class);

    private static final BigDecimal LIMITE_BAIXO  = new BigDecimal("100000");
    private static final BigDecimal LIMITE_MEDIO  = new BigDecimal("500000");

    private RiscoService() {}

    public static ClassificacaoRisco calcular(Projeto projeto) {
        long meses = ChronoUnit.MONTHS.between(projeto.getDataInicio(), projeto.getPrevisaoTermino());
        BigDecimal orcamento = projeto.getOrcamentoTotal();

        log.debug("Calculando risco do projeto id={}: orcamento={}, meses={}", projeto.getId(), orcamento, meses);

        ClassificacaoRisco risco;
        if (orcamento.compareTo(LIMITE_MEDIO) > 0 || meses > 6) {
            risco = ClassificacaoRisco.ALTO;
        } else if (orcamento.compareTo(LIMITE_BAIXO) > 0 || meses > 3) {
            risco = ClassificacaoRisco.MEDIO;
        } else {
            risco = ClassificacaoRisco.BAIXO;
        }

        log.debug("Risco calculado para projeto id={}: {}", projeto.getId(), risco);
        return risco;
    }
}
