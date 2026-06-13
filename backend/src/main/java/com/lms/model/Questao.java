package com.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "questoes")
@Data
@NoArgsConstructor
public class Questao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2000)
    private String enunciado;

    @Column(nullable = false, length = 1000)
    private String alternativaA;

    @Column(nullable = false, length = 1000)
    private String alternativaB;

    @Column(nullable = false, length = 1000)
    private String alternativaC;

    @Column(nullable = false, length = 1000)
    private String alternativaD;

    /** Letra correta: A, B, C ou D */
    @Column(nullable = false, length = 1)
    private String gabarito;

    @Column(length = 2000)
    private String justificativa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disciplina_id")
    private Disciplina disciplina;

    @ManyToMany
    @JoinTable(
            name = "questao_tags",
            joinColumns = @JoinColumn(name = "questao_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
}
