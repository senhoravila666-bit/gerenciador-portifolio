package com.gerenciador.portifolio.controller;

import com.gerenciador.portifolio.dto.request.AlterarStatusRequest;
import com.gerenciador.portifolio.dto.request.ProjetoRequest;
import com.gerenciador.portifolio.dto.response.ProjetoResponse;
import com.gerenciador.portifolio.enuns.StatusProjeto;
import com.gerenciador.portifolio.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projetos")
@RequiredArgsConstructor
@Tag(name = "Projetos", description = "Gerenciamento do portfólio de projetos")
public class ProjetoController {

    private final ProjetoService projetoService;

    @PostMapping
    @Operation(summary = "Criar projeto")
    public ResponseEntity<ProjetoResponse> criar(@RequestBody @Valid ProjetoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projetoService.criar(request));
    }

    @GetMapping
    @Operation(summary = "Listar projetos com paginação e filtros")
    public ResponseEntity<Page<ProjetoResponse>> listar(
            @Parameter(description = "Filtrar por status") @RequestParam(required = false) StatusProjeto status,
            @Parameter(description = "Filtrar por ID do gerente") @RequestParam(required = false) Long gerenteId,
            @PageableDefault(size = 10, sort = "nome") Pageable pageable
    ) {
        return ResponseEntity.ok(projetoService.listar(status, gerenteId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por ID")
    public ResponseEntity<ProjetoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar projeto")
    public ResponseEntity<ProjetoResponse> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ProjetoRequest request
    ) {
        return ResponseEntity.ok(projetoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir projeto")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        projetoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Alterar status do projeto respeitando a sequência lógica")
    public ResponseEntity<ProjetoResponse> alterarStatus(
            @PathVariable Long id,
            @RequestBody @Valid AlterarStatusRequest request
    ) {
        return ResponseEntity.ok(projetoService.alterarStatus(id, request.novoStatus()));
    }

    @PostMapping("/{projetoId}/membros/{membroId}")
    @Operation(summary = "Adicionar membro ao projeto")
    public ResponseEntity<ProjetoResponse> adicionarMembro(
            @PathVariable Long projetoId,
            @PathVariable Long membroId
    ) {
        return ResponseEntity.ok(projetoService.adicionarMembro(projetoId, membroId));
    }

    @DeleteMapping("/{projetoId}/membros/{membroId}")
    @Operation(summary = "Remover membro do projeto")
    public ResponseEntity<ProjetoResponse> removerMembro(
            @PathVariable Long projetoId,
            @PathVariable Long membroId
    ) {
        return ResponseEntity.ok(projetoService.removerMembro(projetoId, membroId));
    }
}
