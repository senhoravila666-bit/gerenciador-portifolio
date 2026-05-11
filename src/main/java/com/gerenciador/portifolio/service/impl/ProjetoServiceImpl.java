package com.gerenciador.portifolio.service.impl;

import com.gerenciador.portifolio.domain.Projeto;
import com.gerenciador.portifolio.dto.request.ProjetoRequest;
import com.gerenciador.portifolio.dto.response.MembroResponse;
import com.gerenciador.portifolio.dto.response.ProjetoResponse;
import com.gerenciador.portifolio.enuns.StatusProjeto;
import com.gerenciador.portifolio.exception.RecursoNaoEncontradoException;
import com.gerenciador.portifolio.exception.RegraNegocioException;
import com.gerenciador.portifolio.repository.ProjetoRepository;
import com.gerenciador.portifolio.service.MembroService;
import com.gerenciador.portifolio.service.ProjetoService;
import com.gerenciador.portifolio.service.util.RiscoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjetoServiceImpl implements ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final MembroService membroService;

    private static final List<StatusProjeto> STATUS_INATIVOS =
            List.of(StatusProjeto.ENCERRADO, StatusProjeto.CANCELADO);

    @Override
    @Transactional
    public ProjetoResponse criar(ProjetoRequest request) {
        log.info("Criando projeto '{}' com gerente id: {}", request.nome(), request.gerenteId());
        membroService.buscarPorId(request.gerenteId());

        Projeto projeto = Projeto.builder()
                .nome(request.nome())
                .dataInicio(request.dataInicio())
                .previsaoTermino(request.previsaoTermino())
                .dataRealTermino(request.dataRealTermino())
                .orcamentoTotal(request.orcamentoTotal())
                .descricao(request.descricao())
                .gerenteId(request.gerenteId())
                .status(StatusProjeto.EM_ANALISE)
                .build();

        ProjetoResponse response = toResponse(projetoRepository.save(projeto));
        log.info("Projeto criado com sucesso. id: {}", response.id());
        return response;
    }

    @Override
    public Page<ProjetoResponse> listar(StatusProjeto status, Long gerenteId, Pageable pageable) {
        log.debug("Listando projetos. status={}, gerenteId={}", status, gerenteId);
        Page<Projeto> pagina;

        if (status != null && gerenteId != null) {
            pagina = projetoRepository.findByStatusAndGerenteId(status, gerenteId, pageable);
        } else if (status != null) {
            pagina = projetoRepository.findByStatus(status, pageable);
        } else if (gerenteId != null) {
            pagina = projetoRepository.findByGerenteId(gerenteId, pageable);
        } else {
            pagina = projetoRepository.findAll(pageable);
        }

        log.debug("Total de projetos encontrados: {}", pagina.getTotalElements());
        return pagina.map(this::toResponse);
    }

    @Override
    public ProjetoResponse buscarPorId(Long id) {
        log.debug("Buscando projeto com id: {}", id);
        return toResponse(buscarEntidade(id));
    }

    @Override
    @Transactional
    public ProjetoResponse atualizar(Long id, ProjetoRequest request) {
        log.info("Atualizando projeto id: {}", id);
        Projeto projeto = buscarEntidade(id);

        membroService.buscarPorId(request.gerenteId());

        projeto.setNome(request.nome());
        projeto.setDataInicio(request.dataInicio());
        projeto.setPrevisaoTermino(request.previsaoTermino());
        projeto.setDataRealTermino(request.dataRealTermino());
        projeto.setOrcamentoTotal(request.orcamentoTotal());
        projeto.setDescricao(request.descricao());
        projeto.setGerenteId(request.gerenteId());

        ProjetoResponse response = toResponse(projetoRepository.save(projeto));
        log.info("Projeto id: {} atualizado com sucesso", id);
        return response;
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        log.info("Excluindo projeto id: {}", id);
        Projeto projeto = buscarEntidade(id);

        if (projeto.getStatus().impedeExclusao()) {
            log.warn("Tentativa de excluir projeto id: {} com status: {}", id, projeto.getStatus());
            throw new RegraNegocioException(
                    "Projetos com status '" + projeto.getStatus() + "' não podem ser excluídos."
            );
        }

        projetoRepository.delete(projeto);
        log.info("Projeto id: {} excluído com sucesso", id);
    }

    @Override
    @Transactional
    public ProjetoResponse alterarStatus(Long id, StatusProjeto novoStatus) {
        log.info("Alterando status do projeto id: {} para: {}", id, novoStatus);
        Projeto projeto = buscarEntidade(id);

        if (!projeto.getStatus().podeTransicionarPara(novoStatus)) {
            log.warn("Transição inválida para projeto id: {} de '{}' para '{}'", id, projeto.getStatus(), novoStatus);
            throw new RegraNegocioException(
                    "Transição de '" + projeto.getStatus() + "' para '" + novoStatus + "' não é permitida."
            );
        }

        projeto.setStatus(novoStatus);
        ProjetoResponse response = toResponse(projetoRepository.save(projeto));
        log.info("Status do projeto id: {} alterado com sucesso para: {}", id, novoStatus);
        return response;
    }

    @Override
    @Transactional
    public ProjetoResponse adicionarMembro(Long projetoId, Long membroId) {
        log.info("Adicionando membro id: {} ao projeto id: {}", membroId, projetoId);
        Projeto projeto = buscarEntidade(projetoId);

        if (!membroService.isFuncionario(membroId)) {
            log.warn("Membro id: {} não possui atribuição FUNCIONARIO", membroId);
            throw new RegraNegocioException(
                    "Apenas membros com atribuição 'FUNCIONARIO' podem ser associados a projetos."
            );
        }

        if (projeto.getMembrosIds().size() >= 10) {
            log.warn("Projeto id: {} já atingiu o limite de 10 membros", projetoId);
            throw new RegraNegocioException("O projeto já atingiu o limite máximo de 10 membros.");
        }

        if (projeto.getMembrosIds().contains(membroId)) {
            log.warn("Membro id: {} já está associado ao projeto id: {}", membroId, projetoId);
            throw new RegraNegocioException("O membro já está associado a este projeto.");
        }

        long projetosAtivos = projetoRepository.countProjetosAtivosDoMembro(membroId, STATUS_INATIVOS);
        if (projetosAtivos >= 3) {
            log.warn("Membro id: {} já está alocado em {} projetos ativos", membroId, projetosAtivos);
            throw new RegraNegocioException("O membro já está alocado em 3 projetos ativos simultaneamente.");
        }

        projeto.getMembrosIds().add(membroId);
        ProjetoResponse response = toResponse(projetoRepository.save(projeto));
        log.info("Membro id: {} adicionado ao projeto id: {} com sucesso", membroId, projetoId);
        return response;
    }

    @Override
    @Transactional
    public ProjetoResponse removerMembro(Long projetoId, Long membroId) {
        log.info("Removendo membro id: {} do projeto id: {}", membroId, projetoId);
        Projeto projeto = buscarEntidade(projetoId);

        if (!projeto.getMembrosIds().contains(membroId)) {
            log.warn("Membro id: {} não está associado ao projeto id: {}", membroId, projetoId);
            throw new RegraNegocioException("O membro não está associado a este projeto.");
        }

        if (projeto.getMembrosIds().size() <= 1) {
            log.warn("Tentativa de remover último membro do projeto id: {}", projetoId);
            throw new RegraNegocioException("O projeto deve ter no mínimo 1 membro alocado.");
        }

        projeto.getMembrosIds().remove(membroId);
        ProjetoResponse response = toResponse(projetoRepository.save(projeto));
        log.info("Membro id: {} removido do projeto id: {} com sucesso", membroId, projetoId);
        return response;
    }

    private ProjetoResponse toResponse(Projeto projeto) {
        MembroResponse gerente = membroService.buscarPorId(projeto.getGerenteId());

        Set<MembroResponse> membros = projeto.getMembrosIds().stream()
                .map(membroService::buscarPorId)
                .collect(Collectors.toSet());

        return ProjetoResponse.from(projeto, RiscoService.calcular(projeto), gerente, membros);
    }

    private Projeto buscarEntidade(Long id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Projeto não encontrado com id: {}", id);
                    return new RecursoNaoEncontradoException("Projeto não encontrado com id: " + id);
                });
    }
}
