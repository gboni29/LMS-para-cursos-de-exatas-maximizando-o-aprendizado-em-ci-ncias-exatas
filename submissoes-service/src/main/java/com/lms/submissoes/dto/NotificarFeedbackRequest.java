package com.lms.submissoes.dto;

import com.lms.submissoes.model.TipoAtividade;

public record NotificarFeedbackRequest(Long submissaoId, Long alunoId, Long atividadeId,
                                       TipoAtividade tipoAtividade) {}
