package com.lms.submissoes.dto;

import com.lms.submissoes.model.StatusSubmissao;
import java.time.LocalDateTime;
import java.util.Map;

public record IniciarSubmissaoResponse(Long submissaoId, StatusSubmissao status, LocalDateTime dataInicio,
                                       Map<Long, String> respostas) {}
