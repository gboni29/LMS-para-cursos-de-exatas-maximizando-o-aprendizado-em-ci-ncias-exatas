package com.lms.submissoes.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resultados_submissao")
public class ResultadoSubmissao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "submissao_id", unique = true) private Submissao submissao;
    @Column(nullable = false) private LocalDateTime geradoEm = LocalDateTime.now();
    @OneToMany(mappedBy = "resultado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DesempenhoPorTag> desempenhos = new ArrayList<>();
    @ElementCollection @CollectionTable(name = "resultado_recomendacoes", joinColumns = @JoinColumn(name = "resultado_id"))
    @Column(name = "recomendacao", length = 1000) private List<String> recomendacoes = new ArrayList<>();

    public Long getId() { return id; }
    public Submissao getSubmissao() { return submissao; }
    public void setSubmissao(Submissao submissao) { this.submissao = submissao; }
    public LocalDateTime getGeradoEm() { return geradoEm; }
    public List<DesempenhoPorTag> getDesempenhos() { return desempenhos; }
    public List<String> getRecomendacoes() { return recomendacoes; }
}
