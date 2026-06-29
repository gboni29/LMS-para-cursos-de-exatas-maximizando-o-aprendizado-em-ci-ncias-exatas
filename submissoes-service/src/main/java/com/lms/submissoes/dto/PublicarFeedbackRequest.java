package com.lms.submissoes.dto;

import java.util.Map;

public record PublicarFeedbackRequest(String feedbackGeral, Map<Long, String> feedbackPorQuestao) {}
