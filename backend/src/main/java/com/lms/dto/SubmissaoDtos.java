package com.lms.dto;

import com.lms.model.SubmissaoStatus;
import com.lms.model.TipoAtividade;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SubmissaoDtos {

    public record IniciarRequest(@NotNull TipoAtividade tipo, @NotNull Long atividadeId) {}

    public record ResponderRequest(
            @NotNull Long questaoId,
            @Pattern(regexp = "[A-Da-d]", message = "Resposta deve ser A, B, C ou D") String resposta
    ) {}

    public record QuestaoAlunoResponse(Long id, String enunciado, String alternativaA, String alternativaB,
                                        String alternativaC, String alternativaD) {}

    public record SubmissaoResponse(
            Long id, TipoAtividade tipo, Long atividadeId, String titulo, SubmissaoStatus status,
            LocalDateTime dataInicio, LocalDateTime dataEnvio, LocalDateTime prazoEntrega, Double nota,
            List<QuestaoAlunoResponse> questoes, Map<Long, String> respostas
    ) {}

    public record HistoricoItem(
            Long id, TipoAtividade tipo, String titulo, SubmissaoStatus status,
            LocalDateTime dataInicio, LocalDateTime dataEnvio, Double nota, Double variacao
    ) {}

    // US-07
    public record ItemRelatorio(Long questaoId, String enunciado, String respostaAluno, String gabarito,
                                 String justificativa, boolean correta, List<String> tags, String feedbackProfessor) {}

    public record TagDesempenho(Long tagId, String tagNome, int totalQuestoes, int acertos, double percentualAcerto) {}

    // US-08
    public record MaterialResumo(Long id, String titulo, String url) {}

    public record Sugestao(Long tagId, String tagNome, double taxaErro, List<MaterialResumo> materiais) {}

    public record RelatorioResponse(
            Long submissaoId, String titulo, Double nota, LocalDateTime dataEnvio,
            List<ItemRelatorio> itens, List<ItemRelatorio> itensErrados, List<TagDesempenho> percentuaisPorTag,
            List<Sugestao> sugestoes, String feedbackGeral, LocalDateTime feedbackPublicadoEm
    ) {}
}
