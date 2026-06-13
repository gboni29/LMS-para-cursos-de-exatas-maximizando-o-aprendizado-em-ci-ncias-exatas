package com.lms.controller;

import com.lms.dto.QuestaoDtos;
import com.lms.dto.SimuladoDtos.*;
import com.lms.model.*;
import com.lms.repository.DisciplinaRepository;
import com.lms.repository.QuestaoRepository;
import com.lms.repository.SimuladoRepository;
import com.lms.security.AppUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/** US-05: montagem de simulados a partir do banco de questões, filtrando por tag, com reuso entre turmas. */
@RestController
@RequestMapping("/api/simulados")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROFESSOR')")
public class SimuladoController {

    private final SimuladoRepository simuladoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final QuestaoRepository questaoRepository;

    @GetMapping
    public List<SimuladoResponse> listar(@AuthenticationPrincipal AppUserDetails principal) {
        return simuladoRepository.findByCriadoPorId(principal.getUser().getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    public SimuladoResponse criar(@Valid @RequestBody SimuladoRequest req, @AuthenticationPrincipal AppUserDetails principal) {
        Simulado s = new Simulado();
        s.setTitulo(req.titulo());
        s.setDataDisponibilizacao(req.dataDisponibilizacao());
        s.setPrazoEntrega(req.prazoEntrega());
        s.setStatus(AtividadeStatus.RASCUNHO);
        s.setCriadoPor(principal.getUser());
        s.setDisciplinas(carregarDisciplinas(req.disciplinaIds(), principal));
        s.setQuestoes(carregarQuestoes(req.questaoIds(), principal));
        simuladoRepository.save(s);
        return toResponse(s);
    }

    @PutMapping("/{id}")
    public SimuladoResponse editar(@PathVariable Long id, @Valid @RequestBody SimuladoRequest req,
                                    @AuthenticationPrincipal AppUserDetails principal) {
        Simulado s = buscarDoProfessor(id, principal);
        s.setTitulo(req.titulo());
        s.setDataDisponibilizacao(req.dataDisponibilizacao());
        s.setPrazoEntrega(req.prazoEntrega());
        s.setDisciplinas(carregarDisciplinas(req.disciplinaIds(), principal));
        s.setQuestoes(carregarQuestoes(req.questaoIds(), principal));
        simuladoRepository.save(s);
        return toResponse(s);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Simulado s = buscarDoProfessor(id, principal);
        simuladoRepository.delete(s);
        return ResponseEntity.noContent().build();
    }

    // Salva como rascunho até este ponto; publicar disponibiliza para os alunos das disciplinas associadas
    @PostMapping("/{id}/publicar")
    public SimuladoResponse publicar(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Simulado s = buscarDoProfessor(id, principal);
        s.setStatus(AtividadeStatus.PUBLICADO);
        simuladoRepository.save(s);
        return toResponse(s);
    }

    // Reutilização do simulado em outra turma/disciplina
    @PostMapping("/{id}/disciplinas")
    public SimuladoResponse adicionarDisciplina(@PathVariable Long id, @Valid @RequestBody AdicionarDisciplinaRequest req,
                                                  @AuthenticationPrincipal AppUserDetails principal) {
        Simulado s = buscarDoProfessor(id, principal);
        Disciplina disciplina = disciplinaRepository.findById(req.disciplinaId())
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        if (!disciplina.getProfessor().getId().equals(principal.getUser().getId())) {
            throw new AccessDeniedException("Disciplina não pertence ao professor logado");
        }
        s.getDisciplinas().add(disciplina);
        simuladoRepository.save(s);
        return toResponse(s);
    }

    private Set<Disciplina> carregarDisciplinas(List<Long> ids, AppUserDetails principal) {
        Set<Disciplina> disciplinas = new HashSet<>();
        for (Long id : ids) {
            Disciplina d = disciplinaRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada: " + id));
            if (!d.getProfessor().getId().equals(principal.getUser().getId())) {
                throw new AccessDeniedException("Disciplina não pertence ao professor logado");
            }
            disciplinas.add(d);
        }
        return disciplinas;
    }

    private List<Questao> carregarQuestoes(List<Long> ids, AppUserDetails principal) {
        List<Questao> questoes = new ArrayList<>();
        for (Long id : ids) {
            Questao q = questaoRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Questão não encontrada: " + id));
            if (!q.getDisciplina().getProfessor().getId().equals(principal.getUser().getId())) {
                throw new AccessDeniedException("Questão não pertence ao professor logado");
            }
            questoes.add(q);
        }
        return questoes;
    }

    private Simulado buscarDoProfessor(Long id, AppUserDetails principal) {
        Simulado s = simuladoRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Simulado não encontrado"));
        if (!s.getCriadoPor().getId().equals(principal.getUser().getId())) {
            throw new AccessDeniedException("Simulado não pertence ao professor logado");
        }
        return s;
    }

    private SimuladoResponse toResponse(Simulado s) {
        List<DisciplinaResumo> disciplinas = s.getDisciplinas().stream()
                .map(d -> new DisciplinaResumo(d.getId(), d.getNome())).toList();
        List<QuestaoDtos.QuestaoResponse> questoes = s.getQuestoes().stream().map(q -> new QuestaoDtos.QuestaoResponse(
                q.getId(), q.getEnunciado(), q.getAlternativaA(), q.getAlternativaB(), q.getAlternativaC(), q.getAlternativaD(),
                q.getGabarito(), q.getJustificativa(), q.getDisciplina().getId(), q.getDisciplina().getNome(),
                q.getTags().stream().map(t -> new QuestaoDtos.TagResumo(t.getId(), t.getNome())).toList()
        )).toList();
        return new SimuladoResponse(s.getId(), s.getTitulo(), s.getDataDisponibilizacao(), s.getPrazoEntrega(),
                s.getStatus(), disciplinas, questoes);
    }
}
