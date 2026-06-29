package com.lms.submissoes.dto;

import java.util.List;

public record RespostaCorrigidaResponse(Long questaoId, String enunciado, String alternativaSelecionada,
    String alternativaCorreta, boolean correta, String comentarioGabarito, List<String> tags,
    String feedbackProfessor) {}
