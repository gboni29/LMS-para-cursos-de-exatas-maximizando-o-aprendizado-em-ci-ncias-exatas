package com.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Simulado montado a partir do banco de questões, filtrando por tag (US-05). */
@Entity
@Table(name = "simulados")
@Data
@NoArgsConstructor
public class Simulado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(name = "data_disponibilizacao")
    private LocalDateTime dataDisponibilizacao;

    @Column(name = "prazo_entrega")
    private LocalDateTime prazoEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AtividadeStatus status = AtividadeStatus.RASCUNHO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criado_por_id")
    private User criadoPor;

    /** Disciplinas/turmas em que o simulado foi publicado (permite reutilização). */
    @ManyToMany
    @JoinTable(
            name = "simulado_disciplinas",
            joinColumns = @JoinColumn(name = "simulado_id"),
            inverseJoinColumns = @JoinColumn(name = "disciplina_id")
    )
    private Set<Disciplina> disciplinas = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "simulado_questoes",
            joinColumns = @JoinColumn(name = "simulado_id"),
            inverseJoinColumns = @JoinColumn(name = "questao_id")
    )
    @OrderColumn(name = "ordem")
    private List<Questao> questoes = new ArrayList<>();
}
