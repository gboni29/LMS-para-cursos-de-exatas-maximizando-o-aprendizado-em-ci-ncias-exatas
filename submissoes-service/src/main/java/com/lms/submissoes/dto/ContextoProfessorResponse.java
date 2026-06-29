package com.lms.submissoes.dto;

import com.lms.submissoes.model.TipoAtividade;

public record ContextoProfessorResponse(Long alunoId, String alunoNome, Long atividadeId,
    TipoAtividade tipoAtividade, String atividadeTitulo) {}
