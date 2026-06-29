package com.lms.submissoes.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "submissoes")
public class Submissao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long alunoId;
    @Column(nullable = false) private Long atividadeId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TipoAtividade tipoAtividade;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private StatusSubmissao status = StatusSubmissao.INICIADA;
    @Column(nullable = false) private LocalDateTime dataInicio = LocalDateTime.now();
    private LocalDateTime dataFinalizacao;
    private Double nota;
    private Double percentualAcertos;
    @Column(length = 4000) private String feedbackGeral;
    private LocalDateTime feedbackPublicadoEm;
    @OneToMany(mappedBy = "submissao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespostaItem> respostas = new ArrayList<>();
    @OneToOne(mappedBy = "submissao", cascade = CascadeType.ALL, orphanRemoval = true)
    private ResultadoSubmissao resultado;

    public Long getId() { return id; }
    public Long getAlunoId() { return alunoId; }
    public void setAlunoId(Long alunoId) { this.alunoId = alunoId; }
    public Long getAtividadeId() { return atividadeId; }
    public void setAtividadeId(Long atividadeId) { this.atividadeId = atividadeId; }
    public TipoAtividade getTipoAtividade() { return tipoAtividade; }
    public void setTipoAtividade(TipoAtividade tipoAtividade) { this.tipoAtividade = tipoAtividade; }
    public StatusSubmissao getStatus() { return status; }
    public void setStatus(StatusSubmissao status) { this.status = status; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public LocalDateTime getDataFinalizacao() { return dataFinalizacao; }
    public void setDataFinalizacao(LocalDateTime dataFinalizacao) { this.dataFinalizacao = dataFinalizacao; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }
    public Double getPercentualAcertos() { return percentualAcertos; }
    public void setPercentualAcertos(Double percentualAcertos) { this.percentualAcertos = percentualAcertos; }
    public String getFeedbackGeral() { return feedbackGeral; }
    public void setFeedbackGeral(String feedbackGeral) { this.feedbackGeral = feedbackGeral; }
    public LocalDateTime getFeedbackPublicadoEm() { return feedbackPublicadoEm; }
    public void setFeedbackPublicadoEm(LocalDateTime feedbackPublicadoEm) { this.feedbackPublicadoEm = feedbackPublicadoEm; }
    public List<RespostaItem> getRespostas() { return respostas; }
    public ResultadoSubmissao getResultado() { return resultado; }
    public void setResultado(ResultadoSubmissao resultado) { this.resultado = resultado; }
}
