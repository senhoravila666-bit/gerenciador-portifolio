package com.gerenciador.portifolio.service;

import com.gerenciador.portifolio.dto.request.ProjetoRequest;
import com.gerenciador.portifolio.dto.response.ProjetoResponse;
import com.gerenciador.portifolio.enuns.StatusProjeto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProjetoService {

    ProjetoResponse criar(ProjetoRequest request);

    Page<ProjetoResponse> listar(StatusProjeto status, Long gerenteId, Pageable pageable);

    ProjetoResponse buscarPorId(Long id);

    ProjetoResponse atualizar(Long id, ProjetoRequest request);

    void excluir(Long id);

    ProjetoResponse alterarStatus(Long id, StatusProjeto novoStatus);

    ProjetoResponse adicionarMembro(Long projetoId, Long membroId);

    ProjetoResponse removerMembro(Long projetoId, Long membroId);
}
