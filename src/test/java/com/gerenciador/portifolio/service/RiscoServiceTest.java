package com.gerenciador.portifolio.service;

import com.gerenciador.portifolio.domain.Projeto;
import com.gerenciador.portifolio.enuns.ClassificacaoRisco;
import com.gerenciador.portifolio.enuns.StatusProjeto;
import com.gerenciador.portifolio.service.util.RiscoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class RiscoServiceTest {

    private Projeto criarProjeto(BigDecimal orcamento, int meses) {
        return Projeto.builder()
                .id(1L)
                .nome("P")
                .dataInicio(LocalDate.now())
                .previsaoTermino(LocalDate.now().plusMonths(meses))
                .orcamentoTotal(orcamento)
                .status(StatusProjeto.EM_ANALISE)
                .gerenteId(1L)
                .membrosIds(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Baixo risco: orçamento ≤ 100k e prazo ≤ 3 meses")
    void deveClassificarBaixoRisco() {
        var projeto = criarProjeto(new BigDecimal("80000"), 2);
        assertThat(RiscoService.calcular(projeto)).isEqualTo(ClassificacaoRisco.BAIXO);
    }

    @Test
    @DisplayName("Médio risco: orçamento entre 100k e 500k")
    void deveClassificarMedioRiscoPorOrcamento() {
        var projeto = criarProjeto(new BigDecimal("250000"), 2);
        assertThat(RiscoService.calcular(projeto)).isEqualTo(ClassificacaoRisco.MEDIO);
    }

    @Test
    @DisplayName("Médio risco: prazo entre 3 e 6 meses")
    void deveClassificarMedioRiscoPorPrazo() {
        var projeto = criarProjeto(new BigDecimal("50000"), 5);
        assertThat(RiscoService.calcular(projeto)).isEqualTo(ClassificacaoRisco.MEDIO);
    }

    @Test
    @DisplayName("Alto risco: orçamento acima de 500k")
    void deveClassificarAltoRiscoPorOrcamento() {
        var projeto = criarProjeto(new BigDecimal("600000"), 2);
        assertThat(RiscoService.calcular(projeto)).isEqualTo(ClassificacaoRisco.ALTO);
    }

    @Test
    @DisplayName("Alto risco: prazo superior a 6 meses")
    void deveClassificarAltoRiscoPorPrazo() {
        var projeto = criarProjeto(new BigDecimal("50000"), 8);
        assertThat(RiscoService.calcular(projeto)).isEqualTo(ClassificacaoRisco.ALTO);
    }
}