package com.lms.controller;

import com.lms.dto.QuestaoDtos.*;
import com.lms.model.Disciplina;
import com.lms.model.Questao;
import com.lms.model.Tag;
import com.lms.repository.DisciplinaRepository;
import com.lms.repository.QuestaoRepository;
import com.lms.repository.TagRepository;
import com.lms.security.AppUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/** US-02 (cadastro de questões) e US-04 (associação a tags). */
@RestController
@RequestMapping("/api/questoes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROFESSOR')")
public class QuestaoController {

    private final QuestaoRepository questaoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final TagRepository tagRepository;

    @Value("${integrations.submissoes-service-key}")
    private String submissoesServiceKey;

    @GetMapping
    public List<QuestaoResponse> listar(@RequestParam(required = false) Long disciplinaId,
                                         @RequestParam(required = false) Long tagId,
                                         @AuthenticationPrincipal AppUserDetails principal) {
        return questaoRepository.buscar(disciplinaId, tagId).stream()
                .filter(q -> q.getDisciplina().getProfessor().getId().equals(principal.getUser().getId()))
                .map(this::toResponse)
                .toList();
    }

    /** Contrato HTTP usado pelo bounded context de Submissões e Correção. */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public QuestaoResponse buscarPorId(@PathVariable Long id,
                                       @RequestHeader("X-Service-Key") String serviceKey) {
        if (!submissoesServiceKey.equals(serviceKey)) {
            throw new AccessDeniedException("Credencial de integração inválida");
        }
        Questao questao = questaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Questão não encontrada"));
        return toResponse(questao);
    }

    @PostMapping
    public QuestaoResponse criar(@Valid @RequestBody QuestaoRequest req, @AuthenticationPrincipal AppUserDetails principal) {
        Disciplina disciplina = buscarDisciplinaDoProfessor(req.disciplinaId(), principal);

        Questao q = new Questao();
        aplicar(q, req, disciplina);
        questaoRepository.save(q);
        return toResponse(q);
    }

    @PutMapping("/{id}")
    public QuestaoResponse editar(@PathVariable Long id, @Valid @RequestBody QuestaoRequest req,
                                   @AuthenticationPrincipal AppUserDetails principal) {
        Questao q = buscarDoProfessor(id, principal);
        Disciplina disciplina = buscarDisciplinaDoProfessor(req.disciplinaId(), principal);
        aplicar(q, req, disciplina);
        questaoRepository.save(q);
        return toResponse(q);
    }

    @DeleteMapping("/{id}")
    public org.springframework.http.ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Questao q = buscarDoProfessor(id, principal);
        questaoRepository.delete(q);
        return org.springframework.http.ResponseEntity.noContent().build();
    }

    private void aplicar(Questao q, QuestaoRequest req, Disciplina disciplina) {
        q.setEnunciado(req.enunciado());
        q.setAlternativaA(req.alternativaA());
        q.setAlternativaB(req.alternativaB());
        q.setAlternativaC(req.alternativaC());
        q.setAlternativaD(req.alternativaD());
        q.setGabarito(req.gabarito().toUpperCase());
        q.setJustificativa(req.justificativa());
        q.setDisciplina(disciplina);

        Set<Tag> tags = new HashSet<>();
        if (req.tagIds() != null) {
            for (Long tagId : req.tagIds()) {
                tags.add(tagRepository.findById(tagId).orElseThrow(() -> new NoSuchElementException("Tag não encontrada: " + tagId)));
            }
        }
        q.setTags(tags);
    }

    private Disciplina buscarDisciplinaDoProfessor(Long disciplinaId, AppUserDetails principal) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        if (!disciplina.getProfessor().getId().equals(principal.getUser().getId())) {
            throw new AccessDeniedException("Disciplina não pertence ao professor logado");
        }
        return disciplina;
    }

    private Questao buscarDoProfessor(Long id, AppUserDetails principal) {
        Questao q = questaoRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Questão não encontrada"));
        if (!q.getDisciplina().getProfessor().getId().equals(principal.getUser().getId())) {
            throw new AccessDeniedException("Questão não pertence ao professor logado");
        }
        return q;
    }

    private QuestaoResponse toResponse(Questao q) {
        List<TagResumo> tags = q.getTags().stream().map(t -> new TagResumo(t.getId(), t.getNome())).toList();
        return new QuestaoResponse(q.getId(), q.getEnunciado(), q.getAlternativaA(), q.getAlternativaB(),
                q.getAlternativaC(), q.getAlternativaD(), q.getGabarito(), q.getJustificativa(),
                q.getDisciplina().getId(), q.getDisciplina().getNome(), tags);
    }
}
