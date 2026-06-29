package com.lms.submissoes.dto;

import com.lms.submissoes.model.StatusSubmissao;
import com.lms.submissoes.model.TipoAtividade;
import java.time.LocalDateTime;

public record SubmissaoResumoResponse(Long submissaoId, Long alunoId, Long atividadeId,
    TipoAtividade tipoAtividade, StatusSubmissao status, Double nota, Double percentualAcertos,
    LocalDateTime dataInicio, LocalDateTime dataFinalizacao) {}
