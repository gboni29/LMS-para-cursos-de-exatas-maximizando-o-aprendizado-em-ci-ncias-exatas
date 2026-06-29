package com.lms.submissoes.dto;

public record DesempenhoPorTagResponse(String tag, int totalQuestoes, int acertos, int erros,
                                       double percentualAcertos) {}
