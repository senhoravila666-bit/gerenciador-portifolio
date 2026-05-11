package com.gerenciador.portifolio.domain;

import com.gerenciador.portifolio.enuns.StatusProjeto;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projetos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private LocalDate dataInicio;

    @Column(nullable = false)
    private LocalDate previsaoTermino;

    private LocalDate dataRealTermino;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal orcamentoTotal;

    @Column(length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProjeto status;

    @Column(nullable = false)
    private Long gerenteId;

    @ElementCollection
    @CollectionTable(
            name = "projeto_membros",
            joinColumns = @JoinColumn(name = "projeto_id")
    )
    @Column(name = "membro_id")
    @Builder.Default
    private Set<Long> membrosIds = new HashSet<>();
}
