package com.lms.controller;

import com.lms.dto.AtividadeResponse;
import com.lms.dto.AtividadeDetalheResponse;
import com.lms.dto.DisciplinaDoAlunoResponse;
import com.lms.model.*;
import com.lms.repository.*;
import com.lms.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.lms.service.AtividadeInfo;
import com.lms.service.AtividadeService;
import org.springframework.security.access.AccessDeniedException;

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
    private final MatriculaRepository matriculaRepository;
    private final AtividadeService atividadeService;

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

    /** Dados de apresentação da atividade; correção e gabarito permanecem fora deste contrato. */
    @GetMapping("/atividades/{tipo}/{id}")
    public AtividadeDetalheResponse detalheAtividade(@PathVariable TipoAtividade tipo, @PathVariable Long id,
                                                      @AuthenticationPrincipal AppUserDetails principal) {
        AtividadeInfo atividade = atividadeService.buscar(tipo, id);
        if (atividade.status() != AtividadeStatus.PUBLICADO || atividade.disciplinas().stream()
                .noneMatch(d -> matriculaRepository.existsByAlunoAndDisciplina(principal.getUser(), d))) {
            throw new AccessDeniedException("Atividade não disponível para o aluno");
        }
        var questoes = atividade.questoes().stream().map(q ->
                new AtividadeDetalheResponse.QuestaoAlunoResponse(q.getId(), q.getEnunciado(), q.getAlternativaA(),
                        q.getAlternativaB(), q.getAlternativaC(), q.getAlternativaD())).toList();
        return new AtividadeDetalheResponse(id, tipo, atividade.titulo(), atividade.prazoEntrega(), questoes);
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
