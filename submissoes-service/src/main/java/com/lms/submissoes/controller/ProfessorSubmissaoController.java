package com.lms.submissoes.controller;

import com.lms.submissoes.dto.PublicarFeedbackRequest;
import com.lms.submissoes.dto.SubmissaoProfessorResponse;
import com.lms.submissoes.service.SubmissaoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professor/submissoes")
public class ProfessorSubmissaoController {
    private final SubmissaoService service;

    public ProfessorSubmissaoController(SubmissaoService service) { this.service = service; }

    @GetMapping
    public List<SubmissaoProfessorResponse> listar(
            @RequestHeader("Authorization") String authorization) {
        return service.listarParaProfessor(authorization);
    }

    @PutMapping("/{submissaoId}/feedback")
    public SubmissaoProfessorResponse publicarFeedback(@PathVariable Long submissaoId,
            @RequestBody PublicarFeedbackRequest request,
            @RequestHeader("Authorization") String authorization) {
        return service.publicarFeedback(submissaoId, request, authorization);
    }
}
