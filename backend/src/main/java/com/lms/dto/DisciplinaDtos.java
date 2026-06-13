package com.lms.dto;

import com.lms.model.DisciplinaStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class DisciplinaDtos {

    public record DisciplinaRequest(
            @NotBlank(message = "Nome é obrigatório") String nome,
            @NotBlank(message = "Código é obrigatório") String codigo,
            @NotBlank(message = "Ementa é obrigatória") String ementa,
            @NotNull(message = "Carga horária é obrigatória") @Positive(message = "Carga horária deve ser positiva") Integer cargaHoraria
    ) {}

    public record DisciplinaResponse(
            Long id, String nome, String codigo, String ementa, Integer cargaHoraria,
            DisciplinaStatus status, Long professorId, String professorNome
    ) {}

    public record MatricularRequest(@NotBlank String email) {}
}
