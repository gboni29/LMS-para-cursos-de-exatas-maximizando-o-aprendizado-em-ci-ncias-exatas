package com.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "trilha_preferencias", uniqueConstraints = @UniqueConstraint(columnNames = {"aluno_id", "tag_id"}))
@Data @NoArgsConstructor
public class TrilhaPreferencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "aluno_id")
    private User aluno;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "tag_id")
    private Tag tag;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatusSugestao status = StatusSugestao.PENDENTE;
}
