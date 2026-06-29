package com.lms.submissoes.dto;

public record RespostaProfessorResponse(Long questaoId, String enunciado, String resposta,
    boolean correta, String feedback) {}
