package com.lms.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class FeedbackDtos {
    public record FeedbackRequest(String feedbackGeral, Map<Long, String> feedbackPorQuestao) {}
    public record RespostaFeedback(Long questaoId, String enunciado, String resposta, boolean correta, String feedback) {}
    public record SubmissaoFeedback(Long id, Long alunoId, String alunoNome, String atividade, Double nota,
                                    LocalDateTime dataEnvio, String feedbackGeral, java.util.List<RespostaFeedback> respostas) {}
    public record NotificacaoResponse(Long id, String mensagem, String linkReferencia, boolean lida, LocalDateTime criadaEm) {}
}
