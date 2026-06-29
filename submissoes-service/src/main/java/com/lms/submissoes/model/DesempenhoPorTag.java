package com.lms.submissoes.model;

import jakarta.persistence.*;

@Entity
@Table(name = "desempenhos_por_tag")
public class DesempenhoPorTag {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "resultado_id") private ResultadoSubmissao resultado;
    @Column(nullable = false) private String tag;
    private int totalQuestoes;
    private int acertos;
    private int erros;
    private double percentualAcertos;

    public ResultadoSubmissao getResultado() { return resultado; }
    public void setResultado(ResultadoSubmissao resultado) { this.resultado = resultado; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public int getTotalQuestoes() { return totalQuestoes; }
    public void setTotalQuestoes(int totalQuestoes) { this.totalQuestoes = totalQuestoes; }
    public int getAcertos() { return acertos; }
    public void setAcertos(int acertos) { this.acertos = acertos; }
    public int getErros() { return erros; }
    public void setErros(int erros) { this.erros = erros; }
    public double getPercentualAcertos() { return percentualAcertos; }
    public void setPercentualAcertos(double percentualAcertos) { this.percentualAcertos = percentualAcertos; }
}
