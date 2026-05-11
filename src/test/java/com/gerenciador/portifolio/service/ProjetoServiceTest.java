package com.gerenciador.portifolio.service;

import com.gerenciador.portifolio.domain.Projeto;
import com.gerenciador.portifolio.dto.request.ProjetoRequest;
import com.gerenciador.portifolio.dto.response.MembroResponse;
import com.gerenciador.portifolio.enuns.Atribuicao;
import com.gerenciador.portifolio.enuns.StatusProjeto;
import com.gerenciador.portifolio.exception.RegraNegocioException;
import com.gerenciador.portifolio.repository.ProjetoRepository;
import com.gerenciador.portifolio.service.impl.ProjetoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceTest {

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private MembroService membroService;

    @InjectMocks
    private ProjetoServiceImpl projetoService;

    private MembroResponse gerenteResponse;
    private Projeto projetoBase;

    @BeforeEach
    void setUp() {
        gerenteResponse = new MembroResponse(1L, "Carlos Silva", Atribuicao.GERENTE);

        projetoBase = Projeto.builder()
                .id(1L)
                .nome("Sistema de RH")
                .dataInicio(LocalDate.now())
                .previsaoTermino(LocalDate.now().plusMonths(2))
                .orcamentoTotal(new BigDecimal("50000"))
                .status(StatusProjeto.EM_ANALISE)
                .gerenteId(1L)
                .membrosIds(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Deve criar projeto com status inicial EM_ANALISE")
    void deveCriarProjetoComStatusInicial() {
        ProjetoRequest request = new ProjetoRequest(
                "Sistema de RH", LocalDate.now(), LocalDate.now().plusMonths(2),
                null, new BigDecimal("50000"), "Desc", 1L
        );

        when(membroService.buscarPorId(1L)).thenReturn(gerenteResponse);
        when(projetoRepository.save(any())).thenReturn(projetoBase);

        var response = projetoService.criar(request);

        assertThat(response.status()).isEqualTo(StatusProjeto.EM_ANALISE);
        verify(projetoRepository).save(any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar excluir projeto INICIADO")
    void deveLancarExcecaoAoExcluirProjetoIniciado() {
        projetoBase.setStatus(StatusProjeto.INICIADO);
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));

        assertThatThrownBy(() -> projetoService.excluir(1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não podem ser excluídos");
    }

    @Test
    @DisplayName("Deve lançar exceção ao pular etapa de status")
    void deveLancarExcecaoAoPularEtapaStatus() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));

        assertThatThrownBy(() -> projetoService.alterarStatus(1L, StatusProjeto.INICIADO))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não é permitida");
    }

    @Test
    @DisplayName("Deve permitir cancelar projeto em qualquer status")
    void devePermitirCancelarEmQualquerStatus() {
        projetoBase.setStatus(StatusProjeto.EM_ANDAMENTO);

        Projeto cancelado = Projeto.builder()
                .id(1L)
                .nome("Sistema de RH")
                .dataInicio(LocalDate.now())
                .previsaoTermino(LocalDate.now().plusMonths(2))
                .orcamentoTotal(new BigDecimal("50000"))
                .status(StatusProjeto.CANCELADO)
                .gerenteId(1L)
                .membrosIds(new HashSet<>())
                .build();

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));
        when(projetoRepository.save(any())).thenReturn(cancelado);
        when(membroService.buscarPorId(1L)).thenReturn(gerenteResponse);

        var response = projetoService.alterarStatus(1L, StatusProjeto.CANCELADO);

        assertThat(response.status()).isEqualTo(StatusProjeto.CANCELADO);
    }

    @Test
    @DisplayName("Deve lançar exceção ao adicionar membro não-funcionário")
    void deveLancarExcecaoAoAdicionarMembroNaoFuncionario() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));
        when(membroService.isFuncionario(2L)).thenReturn(false);

        assertThatThrownBy(() -> projetoService.adicionarMembro(1L, 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("FUNCIONARIO");
    }

    @Test
    @DisplayName("Deve lançar exceção quando membro já está em 3 projetos ativos")
    void deveLancarExcecaoQuandoMembroJaEstaEm3ProjetosAtivos() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));
        when(membroService.isFuncionario(3L)).thenReturn(true);
        when(projetoRepository.countProjetosAtivosDoMembro(eq(3L), any())).thenReturn(3L);

        assertThatThrownBy(() -> projetoService.adicionarMembro(1L, 3L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("3 projetos ativos");
    }

    @Test
    @DisplayName("Deve lançar exceção ao remover único membro do projeto")
    void deveLancarExcecaoAoRemoverUnicoMembro() {
        projetoBase.getMembrosIds().add(3L);

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));

        assertThatThrownBy(() -> projetoService.removerMembro(1L, 3L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("mínimo 1 membro");
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar adicionar membro já alocado no projeto")
    void deveLancarExcecaoAoAdicionarMembroDuplicado() {
        projetoBase.getMembrosIds().add(3L);

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));
        when(membroService.isFuncionario(3L)).thenReturn(true);

        assertThatThrownBy(() -> projetoService.adicionarMembro(1L, 3L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já está associado");
    }

    @Test
    @DisplayName("Deve lançar exceção ao atingir limite de 10 membros no projeto")
    void deveLancarExcecaoAoUltrapassarLimiteDeMembros() {
        for (long i = 1; i <= 10; i++) {
            projetoBase.getMembrosIds().add(i);
        }

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projetoBase));
        when(membroService.isFuncionario(11L)).thenReturn(true);

        assertThatThrownBy(() -> projetoService.adicionarMembro(1L, 11L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("limite máximo de 10");
    }
}