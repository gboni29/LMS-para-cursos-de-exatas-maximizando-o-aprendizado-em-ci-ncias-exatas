package com.lms.dto;

import com.lms.model.TipoAtividade;

public class IntegracaoSubmissaoDtos {
    public record ContextoProfessorResponse(Long alunoId, String alunoNome, Long atividadeId,
                                             TipoAtividade tipoAtividade, String atividadeTitulo) {}

    public record NotificarFeedbackRequest(Long submissaoId, Long alunoId, Long atividadeId,
                                            TipoAtividade tipoAtividade) {}
}
