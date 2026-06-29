package com.lms.submissoes.dto;

import java.util.List;

public record QuestaoApiResponse(Long id, String enunciado, String gabarito, String justificativa,
                                 List<TagResumo> tags) {
    public record TagResumo(Long id, String nome) {}
}
