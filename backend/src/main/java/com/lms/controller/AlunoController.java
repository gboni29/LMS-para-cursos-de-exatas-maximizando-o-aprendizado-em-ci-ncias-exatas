package com.lms.controller;

import com.lms.dto.AtividadeResponse;
import com.lms.dto.DisciplinaDoAlunoResponse;
import com.lms.model.*;
import com.lms.repository.*;
import com.lms.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/** US-03: visão do aluno sobre suas disciplinas e atividades. */
@RestController
@RequestMapping("/api/aluno")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ALUNO')")
public class AlunoController {

    private final DisciplinaRepository disciplinaRepository;
    private final QuestionarioRepository questionarioRepository;
    private final SimuladoRepository simuladoRepository;
    private final SubmissaoRepository submissaoRepository;

    @GetMapping("/disciplinas")
    public List<DisciplinaDoAlunoResponse> minhasDisciplinas(@AuthenticationPrincipal AppUserDetails principal) {
        User aluno = principal.getUser();
        return disciplinaRepository.findDisciplinasMatriculadas(aluno, DisciplinaStatus.PUBLICADA).stream()
                .map(d -> new DisciplinaDoAlunoResponse(d.getId(), d.getNome(), d.getCodigo(), d.getProfessor().getNome()))
                .toList();
    }

    @GetMapping("/atividades")
    public List<AtividadeResponse> minhasAtividades(@AuthenticationPrincipal AppUserDetails principal) {
        User aluno = principal.getUser();
        List<Disciplina> disciplinas = disciplinaRepository.findDisciplinasMatriculadas(aluno, DisciplinaStatus.PUBLICADA);
        List<Long> disciplinaIds = disciplinas.stream().map(Disciplina::getId).toList();
        if (disciplinaIds.isEmpty()) {
            return List.of();
        }

        LocalDateTime agora = LocalDateTime.now();
        List<AtividadeResponse> resultado = new java.util.ArrayList<>();

        for (Questionario q : questionarioRepository.findByDisciplinaIdIn(disciplinaIds)) {
            if (q.getStatus() != AtividadeStatus.PUBLICADO) continue;
            boolean entregue = submissaoRepository
                    .findByAlunoAndTipoAndAtividadeIdOrderByIdDesc(aluno, TipoAtividade.QUESTIONARIO, q.getId())
                    .stream().findFirst()
                    .map(s -> s.getStatus() == SubmissaoStatus.ENVIADO)
                    .orElse(false);
            resultado.add(montarAtividade(q.getId(), TipoAtividade.QUESTIONARIO, q.getTitulo(), q.getDisciplina(),
                    q.getDataDisponibilizacao(), q.getPrazoEntrega(), entregue, agora));
        }

        for (Simulado s : simuladoRepository.findByDisciplinaIdIn(disciplinaIds)) {
            if (s.getStatus() != AtividadeStatus.PUBLICADO) continue;
            boolean entregue = submissaoRepository
                    .findByAlunoAndTipoAndAtividadeIdOrderByIdDesc(aluno, TipoAtividade.SIMULADO, s.getId())
                    .stream().findFirst()
                    .map(sub -> sub.getStatus() == SubmissaoStatus.ENVIADO)
                    .orElse(false);
            // simulado pode estar associado a mais de uma disciplina do aluno; usa a primeira em comum
            Disciplina disciplina = s.getDisciplinas().stream()
                    .filter(d -> disciplinaIds.contains(d.getId()))
                    .findFirst().orElse(null);
            if (disciplina == null) continue;
            resultado.add(montarAtividade(s.getId(), TipoAtividade.SIMULADO, s.getTitulo(), disciplina,
                    s.getDataDisponibilizacao(), s.getPrazoEntrega(), entregue, agora));
        }

        return resultado;
    }

    private AtividadeResponse montarAtividade(Long id, TipoAtividade tipo, String titulo, Disciplina disciplina,
                                               LocalDateTime disponibilizacao, LocalDateTime prazo,
                                               boolean entregue, LocalDateTime agora) {
        String status;
        boolean prazoProximo = false;
        if (entregue) {
            status = "entregue";
        } else if (prazo != null && prazo.isBefore(agora)) {
            status = "encerrada";
        } else {
            status = "pendente";
            if (prazo != null && !prazo.isAfter(agora.plusHours(48))) {
                prazoProximo = true;
            }
        }
        return new AtividadeResponse(id, tipo, titulo, disciplina.getId(), disciplina.getNome(),
                disponibilizacao, prazo, status, prazoProximo);
    }
}
