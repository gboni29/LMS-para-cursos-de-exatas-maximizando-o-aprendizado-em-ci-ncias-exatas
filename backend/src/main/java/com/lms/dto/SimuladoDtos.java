package com.lms.dto;

import com.lms.model.AtividadeStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class SimuladoDtos {

    public record SimuladoRequest(
            @NotBlank(message = "Título é obrigatório") String titulo,
            @NotEmpty(message = "Selecione ao menos uma disciplina") List<Long> disciplinaIds,
            @NotEmpty(message = "Selecione ao menos uma questão") List<Long> questaoIds,
            LocalDateTime dataDisponibilizacao,
            LocalDateTime prazoEntrega
    ) {}

    public record DisciplinaResumo(Long id, String nome) {}

    public record SimuladoResponse(
            Long id, String titulo, LocalDateTime dataDisponibilizacao, LocalDateTime prazoEntrega,
            AtividadeStatus status, List<DisciplinaResumo> disciplinas, List<QuestaoDtos.QuestaoResponse> questoes
    ) {}

    public record AdicionarDisciplinaRequest(@NotNull Long disciplinaId) {}
}
