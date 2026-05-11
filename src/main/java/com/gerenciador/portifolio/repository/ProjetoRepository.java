package com.gerenciador.portifolio.repository;

import com.gerenciador.portifolio.domain.Projeto;
import com.gerenciador.portifolio.enuns.StatusProjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    Page<Projeto> findByStatus(StatusProjeto status, Pageable pageable);

    Page<Projeto> findByGerenteId(Long gerenteId, Pageable pageable);

    Page<Projeto> findByStatusAndGerenteId(StatusProjeto status, Long gerenteId, Pageable pageable);

    @Query("""
        SELECT COUNT(p) FROM Projeto p
        WHERE :membroId MEMBER OF p.membrosIds
        AND p.status NOT IN :statusExcluidos
        """)
    long countProjetosAtivosDoMembro(
            @Param("membroId") Long membroId,
            @Param("statusExcluidos") List<StatusProjeto> statusExcluidos
    );

    @Query("""
        SELECT p.status, COUNT(p), SUM(p.orcamentoTotal)
        FROM Projeto p
        GROUP BY p.status
        """)
    List<Object[]> agruparPorStatus();

    @Query(value = """
        SELECT AVG(data_real_termino - data_inicio)
        FROM projetos
        WHERE status = 'ENCERRADO'
        AND data_real_termino IS NOT NULL
        """, nativeQuery = true)
    Double mediaDuracaoProjetosEncerrados();

    @Query("""
        SELECT COUNT(DISTINCT m)
        FROM Projeto p
        JOIN p.membrosIds m
        """)
    Long totalMembrosUnicosAlocados();
}
