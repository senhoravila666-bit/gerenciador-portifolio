package com.gerenciador.portifolio.service;

import com.gerenciador.portifolio.dto.response.MembroResponse;

import java.util.List;

public interface MembroService {

    MembroResponse buscarPorId(Long id);

    List<MembroResponse> listarTodos();

    boolean isFuncionario(Long membroId);
}
