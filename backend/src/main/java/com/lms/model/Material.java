package com.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * Material de estudo (PDF/link/vídeo) associado a tags.
 * Modelo mínimo necessário para as sugestões da US-08; CRUD completo é da US-09 (Épico 4).
 */
@Entity
@Table(name = "materiais")
@Data
@NoArgsConstructor
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 2000)
    private String descricao;

    /** URL externa, de vídeo (embed) ou caminho de um PDF anexado */
    @Column(nullable = false, length = 1000)
    private String url;

    @Enumerated(EnumType.STRING)
    private TipoMaterial tipo;

    @Column(name = "arquivo_nome")
    private String arquivoNome;

    @Column(name = "arquivo_path", length = 1000)
    private String arquivoPath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disciplina_id")
    private Disciplina disciplina;

    @ManyToMany
    @JoinTable(
            name = "material_tags",
            joinColumns = @JoinColumn(name = "material_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
}
