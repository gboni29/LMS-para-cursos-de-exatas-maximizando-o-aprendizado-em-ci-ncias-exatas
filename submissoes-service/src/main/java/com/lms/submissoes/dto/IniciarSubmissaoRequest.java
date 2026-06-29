package com.lms.submissoes.dto;

import com.lms.submissoes.model.TipoAtividade;
import jakarta.validation.constraints.NotNull;

public record IniciarSubmissaoRequest(@NotNull Long alunoId, @NotNull Long atividadeId,
                                      @NotNull TipoAtividade tipoAtividade) {}
