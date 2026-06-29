package com.lms.submissoes.dto;

import com.lms.submissoes.model.TipoAtividade;
import java.time.LocalDateTime;
import java.util.List;

public record SubmissaoProfessorResponse(Long id, Long alunoId, String alunoNome, Long atividadeId,
    TipoAtividade tipoAtividade, String atividade, Double nota, Double percentualAcertos,
    LocalDateTime dataEnvio, String feedbackGeral, List<RespostaProfessorResponse> respostas) {}
