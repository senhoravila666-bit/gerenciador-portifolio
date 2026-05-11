package com.gerenciador.portifolio.enuns;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class StatusProjetoTest {

    @Test
    @DisplayName("Deve permitir transição sequencial válida")
    void devePermitirTransicaoSequencial() {
        assertThat(StatusProjeto.EM_ANALISE.podeTransicionarPara(StatusProjeto.ANALISE_REALIZADA)).isTrue();
        assertThat(StatusProjeto.ANALISE_REALIZADA.podeTransicionarPara(StatusProjeto.ANALISE_APROVADA)).isTrue();
        assertThat(StatusProjeto.ANALISE_APROVADA.podeTransicionarPara(StatusProjeto.INICIADO)).isTrue();
    }

    @Test
    @DisplayName("Não deve permitir pular etapas")
    void naoDevePermitirPularEtapas() {
        assertThat(StatusProjeto.EM_ANALISE.podeTransicionarPara(StatusProjeto.INICIADO)).isFalse();
        assertThat(StatusProjeto.EM_ANALISE.podeTransicionarPara(StatusProjeto.ENCERRADO)).isFalse();
    }

    @Test
    @DisplayName("Deve permitir cancelar de qualquer status")
    void devePermitirCancelarDeQualquerStatus() {
        for (StatusProjeto status : StatusProjeto.values()) {
            if (status != StatusProjeto.CANCELADO) {
                assertThat(status.podeTransicionarPara(StatusProjeto.CANCELADO)).isTrue();
            }
        }
    }

    @Test
    @DisplayName("Deve indicar corretamente os status que impedem exclusão")
    void deveIndicarStatusQueImpedemExclusao() {
        assertThat(StatusProjeto.INICIADO.impedeExclusao()).isTrue();
        assertThat(StatusProjeto.EM_ANDAMENTO.impedeExclusao()).isTrue();
        assertThat(StatusProjeto.ENCERRADO.impedeExclusao()).isTrue();
        assertThat(StatusProjeto.EM_ANALISE.impedeExclusao()).isFalse();
        assertThat(StatusProjeto.CANCELADO.impedeExclusao()).isFalse();
    }
}
