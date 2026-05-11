package com.gerenciador.portifolio.client;

import com.gerenciador.portifolio.config.FeignConfig;
import com.gerenciador.portifolio.dto.response.MembroResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        name = "membro-service",
        url = "${membro-service.url}",
        configuration = FeignConfig.class
)
public interface MembroClient {

    @GetMapping("/api/membros/{id}")
    MembroResponse buscarPorId(@PathVariable Long id);

    @GetMapping("/api/membros")
    List<MembroResponse> listarTodos();
}
