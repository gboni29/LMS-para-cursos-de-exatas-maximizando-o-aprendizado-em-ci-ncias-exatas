package com.lms.submissoes.dto;

import com.lms.submissoes.model.StatusSubmissao;
import com.lms.submissoes.model.TipoAtividade;
import java.time.LocalDateTime;
import java.util.List;

public record ResultadoSubmissaoResponse(Long submissaoId, Long alunoId, Long atividadeId,
    TipoAtividade tipoAtividade, double nota, double percentualAcertos, StatusSubmissao status,
    LocalDateTime dataInicio, LocalDateTime dataFinalizacao, List<RespostaCorrigidaResponse> respostas,
    List<DesempenhoPorTagResponse> desempenhoPorTag, List<String> recomendacoes,
    String feedbackGeral, LocalDateTime feedbackPublicadoEm) {}
