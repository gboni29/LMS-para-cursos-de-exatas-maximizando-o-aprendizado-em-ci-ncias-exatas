package com.lms.dto;

import com.lms.model.TipoAtividade;
import java.time.LocalDateTime;
import java.util.List;

public record AtividadeDetalheResponse(Long id, TipoAtividade tipo, String titulo,
    LocalDateTime prazoEntrega, List<QuestaoAlunoResponse> questoes) {
    public record QuestaoAlunoResponse(Long id, String enunciado, String alternativaA, String alternativaB,
                                       String alternativaC, String alternativaD) {}
}
