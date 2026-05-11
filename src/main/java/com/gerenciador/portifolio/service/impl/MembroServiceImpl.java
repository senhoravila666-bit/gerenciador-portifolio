package com.gerenciador.portifolio.service.impl;

import com.gerenciador.portifolio.client.MembroClient;
import com.gerenciador.portifolio.dto.response.MembroResponse;
import com.gerenciador.portifolio.enuns.Atribuicao;
import com.gerenciador.portifolio.exception.MembroServiceException;
import com.gerenciador.portifolio.exception.RecursoNaoEncontradoException;
import com.gerenciador.portifolio.service.MembroService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MembroServiceImpl implements MembroService {

    private final MembroClient membroClient;

    @Override
    public MembroResponse buscarPorId(Long id) {
        log.debug("Buscando membro com id: {}", id);
        try {
            MembroResponse membro = membroClient.buscarPorId(id);
            log.debug("Membro encontrado: {}", id);
            return membro;
        } catch (FeignException.NotFound ex) {
            log.warn("Membro não encontrado com id: {}", id);
            throw new RecursoNaoEncontradoException("Membro não encontrado com id: " + id);
        } catch (FeignException ex) {
            log.error("Erro ao comunicar com o serviço de membros ao buscar id {}: {}", id, ex.getMessage());
            throw new MembroServiceException("Erro ao comunicar com o serviço de membros: " + ex.getMessage());
        }
    }

    @Override
    public List<MembroResponse> listarTodos() {
        log.debug("Listando todos os membros");
        try {
            List<MembroResponse> membros = membroClient.listarTodos();
            log.debug("Total de membros retornados: {}", membros.size());
            return membros;
        } catch (FeignException ex) {
            log.error("Erro ao comunicar com o serviço de membros ao listar: {}", ex.getMessage());
            throw new MembroServiceException("Erro ao comunicar com o serviço de membros: " + ex.getMessage());
        }
    }

    @Override
    public boolean isFuncionario(Long membroId) {
        log.debug("Verificando se membro {} é funcionário", membroId);
        boolean resultado = buscarPorId(membroId).atribuicao() == Atribuicao.FUNCIONARIO;
        log.debug("Membro {} é funcionário: {}", membroId, resultado);
        return resultado;
    }
}
