package com.gerenciador.portifolio.controller;

import com.gerenciador.portifolio.dto.response.RelatorioPortifolioResponse;
import com.gerenciador.portifolio.service.RelatorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
@RequiredArgsConstructor
@Tag(name = "Relatórios", description = "Relatórios consolidados do portfólio")
public class RelatorioController {

    private final RelatorioService relatorioService;

    @GetMapping("/portifolio")
    @Operation(summary = "Gerar relatório resumido do portfólio")
    public ResponseEntity<RelatorioPortifolioResponse> gerarRelatorio() {
        return ResponseEntity.ok(relatorioService.gerarRelatorio());
    }
}
