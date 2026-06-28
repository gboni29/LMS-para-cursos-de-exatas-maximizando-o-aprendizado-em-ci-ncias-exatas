package com.lms.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ProgressoDtos {
    public record DesempenhoTag(Long tagId, String tagNome, long total, long acertos, double percentual, boolean destaque) {}
    public record EvolucaoTag(Long submissaoId, Long tagId, String tagNome, LocalDateTime data, double percentual) {}
    public record HistoricoSimulado(Long submissaoId, String titulo, LocalDateTime data, double nota, Double variacao) {}
    public record ProgressoAluno(Long alunoId, String alunoNome, List<DesempenhoTag> desempenhoPorTag,
                                List<EvolucaoTag> evolucao, List<HistoricoSimulado> historico) {}
    public record DesempenhoAluno(Long alunoId, String alunoNome, long atividades, double media) {}
    public record ProgressoTurma(List<DesempenhoAluno> alunos, List<DesempenhoTag> desempenhoPorTag,
                                List<EvolucaoTag> tendencias) {}
}
