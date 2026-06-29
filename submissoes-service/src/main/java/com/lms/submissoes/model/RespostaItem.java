package com.lms.submissoes.model;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "respostas_itens", uniqueConstraints = @UniqueConstraint(columnNames = {"submissao_id", "questao_id"}))
public class RespostaItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "submissao_id") private Submissao submissao;
    @Column(name = "questao_id", nullable = false) private Long questaoId;
    @Column(nullable = false, length = 1) private String alternativaSelecionada;
    private Boolean correta;
    @Column(length = 2000) private String enunciado;
    @Column(length = 1) private String alternativaCorreta;
    @Column(length = 3000) private String comentarioGabarito;
    @Column(length = 3000) private String feedbackProfessor;
    @ElementCollection @CollectionTable(name = "resposta_tags", joinColumns = @JoinColumn(name = "resposta_id"))
    @Column(name = "tag") private Set<String> tags = new LinkedHashSet<>();

    public Long getId() { return id; }
    public Submissao getSubmissao() { return submissao; }
    public void setSubmissao(Submissao submissao) { this.submissao = submissao; }
    public Long getQuestaoId() { return questaoId; }
    public void setQuestaoId(Long questaoId) { this.questaoId = questaoId; }
    public String getAlternativaSelecionada() { return alternativaSelecionada; }
    public void setAlternativaSelecionada(String alternativaSelecionada) { this.alternativaSelecionada = alternativaSelecionada; }
    public Boolean getCorreta() { return correta; }
    public void setCorreta(Boolean correta) { this.correta = correta; }
    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }
    public String getAlternativaCorreta() { return alternativaCorreta; }
    public void setAlternativaCorreta(String alternativaCorreta) { this.alternativaCorreta = alternativaCorreta; }
    public String getComentarioGabarito() { return comentarioGabarito; }
    public void setComentarioGabarito(String comentarioGabarito) { this.comentarioGabarito = comentarioGabarito; }
    public String getFeedbackProfessor() { return feedbackProfessor; }
    public void setFeedbackProfessor(String feedbackProfessor) { this.feedbackProfessor = feedbackProfessor; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }
}
