package com.lms.service;

import com.lms.model.AtividadeStatus;
import com.lms.model.Disciplina;
import com.lms.model.Questao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/** Visão unificada de Questionário ou Simulado, usada na realização de atividades (US-06/07/08). */
public record AtividadeInfo(
        Long id,
        String titulo,
        List<Questao> questoes,
        LocalDateTime dataDisponibilizacao,
        LocalDateTime prazoEntrega,
        AtividadeStatus status,
        Set<Disciplina> disciplinas
) {}
