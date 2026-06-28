package com.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Tentativa de um aluno em um questionário ou simulado (US-06, US-07, US-08). */
@Entity
@Table(name = "submissoes")
@Data
@NoArgsConstructor
public class Submissao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id")
    private User aluno;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAtividade tipo;

    /** id do Questionario ou Simulado, dependendo do tipo */
    @Column(name = "atividade_id", nullable = false)
    private Long atividadeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissaoStatus status = SubmissaoStatus.EM_ANDAMENTO;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio = LocalDateTime.now();

    @Column(name = "data_envio")
    private LocalDateTime dataEnvio;

    /** Percentual de acertos (0-100), calculado ao finalizar */
    private Double nota;

    @Column(name = "feedback_geral", length = 4000)
    private String feedbackGeral;

    @Column(name = "feedback_publicado_em")
    private LocalDateTime feedbackPublicadoEm;

    @OneToMany(mappedBy = "submissao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RespostaItem> respostas = new ArrayList<>();
}
