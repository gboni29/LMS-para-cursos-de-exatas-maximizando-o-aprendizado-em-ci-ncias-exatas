package com.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Questionário de múltipla escolha (US-02), associado a uma disciplina. */
@Entity
@Table(name = "questionarios")
@Data
@NoArgsConstructor
public class Questionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disciplina_id")
    private Disciplina disciplina;

    @Column(name = "data_disponibilizacao")
    private LocalDateTime dataDisponibilizacao;

    @Column(name = "prazo_entrega")
    private LocalDateTime prazoEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AtividadeStatus status = AtividadeStatus.RASCUNHO;

    @ManyToMany
    @JoinTable(
            name = "questionario_questoes",
            joinColumns = @JoinColumn(name = "questionario_id"),
            inverseJoinColumns = @JoinColumn(name = "questao_id")
    )
    @OrderColumn(name = "ordem")
    private List<Questao> questoes = new ArrayList<>();
}
