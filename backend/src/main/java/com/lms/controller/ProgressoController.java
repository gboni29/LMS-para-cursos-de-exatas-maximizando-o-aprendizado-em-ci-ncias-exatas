package com.lms.controller;

import com.lms.dto.ProgressoDtos.*;
import com.lms.model.Role;
import com.lms.model.User;
import com.lms.repository.UserRepository;
import com.lms.security.AppUserDetails;
import com.lms.service.ProgressoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/progresso")
@RequiredArgsConstructor
public class ProgressoController {
    private final ProgressoService progressoService;
    private final UserRepository userRepository;

    @GetMapping("/meu")
    @PreAuthorize("hasRole('ALUNO')")
    public ProgressoAluno meu(@AuthenticationPrincipal AppUserDetails principal) {
        return progressoService.doAluno(principal.getUser());
    }

    @GetMapping("/turma")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ProgressoTurma turma(@RequestParam(required = false) Long disciplinaId,
                                @RequestParam(required = false) Long simuladoId,
                                @RequestParam(required = false) Long tagId,
                                @AuthenticationPrincipal AppUserDetails principal) {
        return progressoService.daTurma(principal.getUser(), disciplinaId, simuladoId, tagId);
    }

    @GetMapping("/alunos/{alunoId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ProgressoAluno aluno(@PathVariable Long alunoId, @AuthenticationPrincipal AppUserDetails principal) {
        User aluno = userRepository.findById(alunoId).filter(u -> u.getRole() == Role.ALUNO)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado"));
        ProgressoAluno resultado = progressoService.doAlunoParaProfessor(aluno, principal.getUser());
        if (resultado.historico().isEmpty() && resultado.desempenhoPorTag().isEmpty())
            throw new org.springframework.security.access.AccessDeniedException("Aluno não possui dados nas suas turmas");
        return resultado;
    }
}
