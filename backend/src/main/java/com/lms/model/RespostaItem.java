package com.lms.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "resposta_itens", uniqueConstraints = @UniqueConstraint(columnNames = {"submissao_id", "questao_id"}))
@Data
@NoArgsConstructor
public class RespostaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submissao_id")
    @JsonIgnore
    private Submissao submissao;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "questao_id")
    private Questao questao;

    /** Letra escolhida pelo aluno: A, B, C ou D (pode ser null se não respondida) */
    @Column(length = 1)
    private String resposta;

    /** Calculado ao finalizar a submissão */
    private Boolean correta;

    @Column(name = "feedback_professor", length = 3000)
    private String feedbackProfessor;
}
