package com.lms.dto;

import com.lms.model.AtividadeStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class QuestionarioDtos {

    public record QuestionarioRequest(
            @NotBlank(message = "Título é obrigatório") String titulo,
            @NotNull(message = "Disciplina é obrigatória") Long disciplinaId,
            @NotEmpty(message = "Selecione ao menos uma questão") List<Long> questaoIds,
            @NotNull(message = "Data de disponibilização é obrigatória") LocalDateTime dataDisponibilizacao,
            @NotNull(message = "Prazo de entrega é obrigatório") LocalDateTime prazoEntrega
    ) {}

    public record QuestionarioResponse(
            Long id, String titulo, Long disciplinaId, String disciplinaNome,
            LocalDateTime dataDisponibilizacao, LocalDateTime prazoEntrega,
            AtividadeStatus status, List<QuestaoDtos.QuestaoResponse> questoes
    ) {}
}
