package com.lms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.Set;

public class QuestaoDtos {

    public record QuestaoRequest(
            @NotBlank(message = "Enunciado é obrigatório") String enunciado,
            @NotBlank(message = "Alternativa A é obrigatória") String alternativaA,
            @NotBlank(message = "Alternativa B é obrigatória") String alternativaB,
            @NotBlank(message = "Alternativa C é obrigatória") String alternativaC,
            @NotBlank(message = "Alternativa D é obrigatória") String alternativaD,
            @NotBlank(message = "Gabarito é obrigatório")
            @Pattern(regexp = "[A-Da-d]", message = "Gabarito deve ser A, B, C ou D") String gabarito,
            String justificativa,
            @NotNull(message = "Disciplina é obrigatória") Long disciplinaId,
            Set<Long> tagIds
    ) {}

    public record TagResumo(Long id, String nome) {}

    public record QuestaoResponse(
            Long id, String enunciado, String alternativaA, String alternativaB, String alternativaC,
            String alternativaD, String gabarito, String justificativa, Long disciplinaId, String disciplinaNome,
            List<TagResumo> tags
    ) {}
}
