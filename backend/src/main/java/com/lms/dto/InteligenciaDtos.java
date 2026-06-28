package com.lms.dto;

import com.lms.model.StatusSugestao;
import java.util.List;

public class InteligenciaDtos {
    public record MaterialTrilha(Long id, String titulo, String url) {}
    public record EtapaTrilha(Long tagId, String tagNome, double desempenho, int prioridade,
                              String recomendacao, StatusSugestao status, List<MaterialTrilha> materiais) {}
    public record TrilhaResponse(String resumo, List<EtapaTrilha> etapas) {}
    public record StatusRequest(StatusSugestao status) {}
    public record Destaque(String topico, double taxaErro, String recomendacao) {}
    public record RelatorioIaResponse(String titulo, String resumoExecutivo, List<Destaque> dificuldades,
                                      List<ProgressoDtos.EvolucaoTag> tendencias, long alunosAnalisados) {}
}
