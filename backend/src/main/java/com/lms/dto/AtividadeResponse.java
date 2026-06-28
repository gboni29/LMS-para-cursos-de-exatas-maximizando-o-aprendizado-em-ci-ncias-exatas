package com.lms.dto;

import com.lms.model.TipoAtividade;

import java.time.LocalDateTime;

public record AtividadeResponse(
        Long id,
        TipoAtividade tipo,
        String titulo,
        Long disciplinaId,
        String disciplinaNome,
        LocalDateTime dataDisponibilizacao,
        LocalDateTime prazoEntrega,
        String status,      // pendente | entregue | encerrada
        boolean prazoProximo // true se faltam <= 48h e ainda está pendente
) {}
