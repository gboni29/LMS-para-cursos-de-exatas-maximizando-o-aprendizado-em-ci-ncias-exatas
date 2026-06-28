package com.lms.controller;

import com.lms.dto.QuestaoDtos;
import com.lms.dto.QuestionarioDtos.*;
import com.lms.model.*;
import com.lms.repository.DisciplinaRepository;
import com.lms.repository.QuestaoRepository;
import com.lms.repository.QuestionarioRepository;
import com.lms.security.AppUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** US-02: CRUD de questionários de múltipla escolha associados a uma disciplina. */
@RestController
@RequestMapping("/api/questionarios")
@RequiredArgsConstructor
public class QuestionarioController {

    private final QuestionarioRepository questionarioRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final QuestaoRepository questaoRepository;

    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<QuestionarioResponse> listar(@RequestParam(required = false) Long disciplinaId,
                                              @AuthenticationPrincipal AppUserDetails principal) {
        List<Questionario> questionarios = disciplinaId != null
                ? questionarioRepository.findByDisciplinaId(disciplinaId)
                : questionarioRepository.findAll();

        return questionarios.stream()
                .filter(q -> q.getDisciplina().getProfessor().getId().equals(principal.getUser().getId()))
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public QuestionarioResponse buscar(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Questionario q = questionarioRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Questionário não encontrado"));
        verificarAcesso(q, principal);
        return toResponse(q);
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public QuestionarioResponse criar(@Valid @RequestBody QuestionarioRequest req, @AuthenticationPrincipal AppUserDetails principal) {
        Disciplina disciplina = buscarDisciplinaDoProfessor(req.disciplinaId(), principal);
        validarPrazo(req.dataDisponibilizacao(), req.prazoEntrega());

        Questionario q = new Questionario();
        q.setTitulo(req.titulo());
        q.setDisciplina(disciplina);
        q.setDataDisponibilizacao(req.dataDisponibilizacao());
        q.setPrazoEntrega(req.prazoEntrega());
        q.setStatus(AtividadeStatus.RASCUNHO);
        q.setQuestoes(carregarQuestoes(req.questaoIds(), principal));
        questionarioRepository.save(q);
        return toResponse(q);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public QuestionarioResponse editar(@PathVariable Long id, @Valid @RequestBody QuestionarioRequest req,
                                        @AuthenticationPrincipal AppUserDetails principal) {
        Questionario q = buscarDoProfessor(id, principal);
        Disciplina disciplina = buscarDisciplinaDoProfessor(req.disciplinaId(), principal);
        validarPrazo(req.dataDisponibilizacao(), req.prazoEntrega());

        q.setTitulo(req.titulo());
        q.setDisciplina(disciplina);
        q.setDataDisponibilizacao(req.dataDisponibilizacao());
        q.setPrazoEntrega(req.prazoEntrega());
        q.setQuestoes(carregarQuestoes(req.questaoIds(), principal));
        questionarioRepository.save(q);
        return toResponse(q);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Questionario q = buscarDoProfessor(id, principal);
        questionarioRepository.delete(q);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/publicar")
    @PreAuthorize("hasRole('PROFESSOR')")
    public QuestionarioResponse publicar(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Questionario q = buscarDoProfessor(id, principal);
        q.setStatus(AtividadeStatus.PUBLICADO);
        questionarioRepository.save(q);
        return toResponse(q);
    }

    private void validarPrazo(java.time.LocalDateTime disponibilizacao, java.time.LocalDateTime prazo) {
        if (prazo.isBefore(disponibilizacao)) {
            throw new IllegalArgumentException("O prazo de entrega não pode ser anterior à data de disponibilização");
        }
    }

    private List<Questao> carregarQuestoes(List<Long> ids, AppUserDetails principal) {
        List<Questao> questoes = new ArrayList<>();
        for (Long id : ids) {
            Questao questao = questaoRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Questão não encontrada: " + id));
            if (!questao.getDisciplina().getProfessor().getId().equals(principal.getUser().getId())) {
                throw new AccessDeniedException("Questão não pertence ao professor logado");
            }
            questoes.add(questao);
        }
        return questoes;
    }

    private Disciplina buscarDisciplinaDoProfessor(Long disciplinaId, AppUserDetails principal) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        if (!disciplina.getProfessor().getId().equals(principal.getUser().getId())) {
            throw new AccessDeniedException("Disciplina não pertence ao professor logado");
        }
        return disciplina;
    }

    private Questionario buscarDoProfessor(Long id, AppUserDetails principal) {
        Questionario q = questionarioRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Questionário não encontrado"));
        verificarAcesso(q, principal);
        return q;
    }

    private void verificarAcesso(Questionario q, AppUserDetails principal) {
        if (!q.getDisciplina().getProfessor().getId().equals(principal.getUser().getId())) {
            throw new AccessDeniedException("Questionário não pertence ao professor logado");
        }
    }

    private QuestionarioResponse toResponse(Questionario q) {
        List<QuestaoDtos.QuestaoResponse> questoes = q.getQuestoes().stream().map(questao -> new QuestaoDtos.QuestaoResponse(
                questao.getId(), questao.getEnunciado(), questao.getAlternativaA(), questao.getAlternativaB(),
                questao.getAlternativaC(), questao.getAlternativaD(), questao.getGabarito(), questao.getJustificativa(),
                questao.getDisciplina().getId(), questao.getDisciplina().getNome(),
                questao.getTags().stream().map(t -> new QuestaoDtos.TagResumo(t.getId(), t.getNome())).toList()
        )).toList();

        return new QuestionarioResponse(q.getId(), q.getTitulo(), q.getDisciplina().getId(), q.getDisciplina().getNome(),
                q.getDataDisponibilizacao(), q.getPrazoEntrega(), q.getStatus(), questoes);
    }
}
