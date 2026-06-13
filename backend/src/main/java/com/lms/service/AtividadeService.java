package com.lms.service;

import com.lms.model.Questionario;
import com.lms.model.Simulado;
import com.lms.model.TipoAtividade;
import com.lms.repository.QuestionarioRepository;
import com.lms.repository.SimuladoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AtividadeService {

    private final QuestionarioRepository questionarioRepository;
    private final SimuladoRepository simuladoRepository;

    public AtividadeInfo buscar(TipoAtividade tipo, Long id) {
        if (tipo == TipoAtividade.QUESTIONARIO) {
            Questionario q = questionarioRepository.findById(id)
                    .orElseThrow(() -> new NoSuchElementException("Questionário não encontrado"));
            return new AtividadeInfo(q.getId(), q.getTitulo(), q.getQuestoes(), q.getDataDisponibilizacao(),
                    q.getPrazoEntrega(), q.getStatus(), Set.of(q.getDisciplina()));
        }
        Simulado s = simuladoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Simulado não encontrado"));
        return new AtividadeInfo(s.getId(), s.getTitulo(), s.getQuestoes(), s.getDataDisponibilizacao(),
                s.getPrazoEntrega(), s.getStatus(), s.getDisciplinas());
    }
}
