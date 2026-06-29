package com.lms.submissoes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SalvarRespostaRequest(@NotNull Long questaoId,
    @NotBlank @Pattern(regexp = "[A-Da-d]", message = "A alternativa deve ser A, B, C ou D")
    String alternativaSelecionada) {}
