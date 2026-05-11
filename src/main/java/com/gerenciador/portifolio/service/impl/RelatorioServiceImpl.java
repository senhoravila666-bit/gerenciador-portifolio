package com.gerenciador.portifolio.service.impl;

import com.gerenciador.portifolio.dto.response.RelatorioPortifolioResponse;
import com.gerenciador.portifolio.enuns.StatusProjeto;
import com.gerenciador.portifolio.repository.ProjetoRepository;
import com.gerenciador.portifolio.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RelatorioServiceImpl implements RelatorioService {

    private final ProjetoRepository projetoRepository;

    @Override
    @Transactional(readOnly = true)
    public RelatorioPortifolioResponse gerarRelatorio() {
        log.info("Gerando relatório de portifólio");
        Map<StatusProjeto, Long> quantidadePorStatus = new HashMap<>();
        Map<StatusProjeto, BigDecimal> totalOrcadoPorStatus = new HashMap<>();

        projetoRepository.agruparPorStatus().forEach(row -> {
            StatusProjeto status = (StatusProjeto) row[0];
            quantidadePorStatus.put(status, (Long) row[1]);
            totalOrcadoPorStatus.put(status, (BigDecimal) row[2]);
        });

        Double mediaDuracao = projetoRepository.mediaDuracaoProjetosEncerrados();
        Long totalMembros = projetoRepository.totalMembrosUnicosAlocados();

        log.info("Relatório gerado: statusDistinct={}, mediaDuracao={}, totalMembros={}",
                quantidadePorStatus.size(), mediaDuracao, totalMembros);

        return new RelatorioPortifolioResponse(
                quantidadePorStatus,
                totalOrcadoPorStatus,
                mediaDuracao,
                totalMembros != null ? totalMembros : 0L
        );
    }
}
