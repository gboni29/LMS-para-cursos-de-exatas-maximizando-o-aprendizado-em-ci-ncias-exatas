package com.lms.controller;

import com.lms.dto.DisciplinaDtos.*;
import com.lms.model.*;
import com.lms.repository.DisciplinaRepository;
import com.lms.repository.MatriculaRepository;
import com.lms.repository.UserRepository;
import com.lms.security.AppUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/disciplinas")
@RequiredArgsConstructor
public class DisciplinaController {

    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final UserRepository userRepository;

    // US-01: listagem do professor após criação
    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<DisciplinaResponse> listarDoProfessor(@AuthenticationPrincipal AppUserDetails principal) {
        User professor = principal.getUser();
        return disciplinaRepository.findByProfessor(professor).stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public DisciplinaResponse buscar(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Disciplina d = disciplinaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        verificarAcesso(d, principal);
        return toResponse(d);
    }

    // US-01: criação de disciplina (rascunho), validação de campos obrigatórios
    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<DisciplinaResponse> criar(@Valid @RequestBody DisciplinaRequest req,
                                                      @AuthenticationPrincipal AppUserDetails principal) {
        if (disciplinaRepository.existsByCodigo(req.codigo())) {
            throw new IllegalArgumentException("Já existe uma disciplina com este código");
        }
        Disciplina d = new Disciplina();
        d.setNome(req.nome());
        d.setCodigo(req.codigo());
        d.setEmenta(req.ementa());
        d.setCargaHoraria(req.cargaHoraria());
        d.setStatus(DisciplinaStatus.RASCUNHO);
        d.setProfessor(principal.getUser());
        disciplinaRepository.save(d);
        return ResponseEntity.ok(toResponse(d));
    }

    // US-01: editar disciplinas não publicadas
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public DisciplinaResponse editar(@PathVariable Long id, @Valid @RequestBody DisciplinaRequest req,
                                      @AuthenticationPrincipal AppUserDetails principal) {
        Disciplina d = buscarDoProfessor(id, principal);
        if (d.getStatus() == DisciplinaStatus.PUBLICADA) {
            throw new IllegalStateException("Disciplinas publicadas não podem ser editadas");
        }
        if (!d.getCodigo().equals(req.codigo()) && disciplinaRepository.existsByCodigo(req.codigo())) {
            throw new IllegalArgumentException("Já existe uma disciplina com este código");
        }
        d.setNome(req.nome());
        d.setCodigo(req.codigo());
        d.setEmenta(req.ementa());
        d.setCargaHoraria(req.cargaHoraria());
        disciplinaRepository.save(d);
        return toResponse(d);
    }

    // US-01: excluir disciplinas não publicadas
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Disciplina d = buscarDoProfessor(id, principal);
        if (d.getStatus() == DisciplinaStatus.PUBLICADA) {
            throw new IllegalStateException("Disciplinas publicadas não podem ser excluídas");
        }
        disciplinaRepository.delete(d);
        return ResponseEntity.noContent().build();
    }

    // US-01: publicar disciplina (sai do estado de rascunho)
    @PostMapping("/{id}/publicar")
    @PreAuthorize("hasRole('PROFESSOR')")
    public DisciplinaResponse publicar(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Disciplina d = buscarDoProfessor(id, principal);
        d.setStatus(DisciplinaStatus.PUBLICADA);
        disciplinaRepository.save(d);
        return toResponse(d);
    }

    // Matricula um aluno na disciplina (necessário para a US-03)
    @PostMapping("/{id}/matricular")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<Void> matricular(@PathVariable Long id, @Valid @RequestBody MatricularRequest req,
                                            @AuthenticationPrincipal AppUserDetails principal) {
        Disciplina d = buscarDoProfessor(id, principal);
        User aluno = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("Aluno não encontrado"));
        if (aluno.getRole() != Role.ALUNO) {
            throw new IllegalArgumentException("Usuário informado não é um aluno");
        }
        if (matriculaRepository.existsByAlunoAndDisciplina(aluno, d)) {
            throw new IllegalStateException("Aluno já matriculado nesta disciplina");
        }
        Matricula m = new Matricula();
        m.setAluno(aluno);
        m.setDisciplina(d);
        matriculaRepository.save(m);
        return ResponseEntity.noContent().build();
    }

    private Disciplina buscarDoProfessor(Long id, AppUserDetails principal) {
        Disciplina d = disciplinaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        if (!d.getProfessor().getId().equals(principal.getUser().getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Disciplina não pertence ao professor logado");
        }
        return d;
    }

    private void verificarAcesso(Disciplina d, AppUserDetails principal) {
        User user = principal.getUser();
        if (user.getRole() == Role.PROFESSOR) {
            if (!d.getProfessor().getId().equals(user.getId())) {
                throw new org.springframework.security.access.AccessDeniedException("Acesso negado");
            }
        } else {
            boolean matriculado = matriculaRepository.existsByAlunoAndDisciplina(user, d);
            if (!matriculado || d.getStatus() != DisciplinaStatus.PUBLICADA) {
                throw new org.springframework.security.access.AccessDeniedException("Acesso negado");
            }
        }
    }

    private DisciplinaResponse toResponse(Disciplina d) {
        return new DisciplinaResponse(d.getId(), d.getNome(), d.getCodigo(), d.getEmenta(), d.getCargaHoraria(),
                d.getStatus(), d.getProfessor().getId(), d.getProfessor().getNome());
    }
}
