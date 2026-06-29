package com.lms.submissoes.controller;

import com.lms.submissoes.config.UsuarioAutenticado;
import com.lms.submissoes.dto.*;
import com.lms.submissoes.service.SubmissaoService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/submissoes")
public class SubmissaoController {
    private final SubmissaoService service;
    public SubmissaoController(SubmissaoService service) { this.service = service; }

    @PostMapping("/iniciar")
    public IniciarSubmissaoResponse iniciar(@Valid @RequestBody IniciarSubmissaoRequest request,
                                             @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.iniciar(request, usuario.id());
    }

    @PostMapping("/{submissaoId}/respostas")
    public IniciarSubmissaoResponse salvarResposta(@PathVariable Long submissaoId,
        @Valid @RequestBody SalvarRespostaRequest request, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.salvarResposta(submissaoId, request, usuario.id());
    }

    @PostMapping("/{submissaoId}/finalizar")
    public ResultadoSubmissaoResponse finalizar(@PathVariable Long submissaoId,
        @RequestBody(required = false) FinalizarSubmissaoRequest request,
        @RequestHeader("Authorization") String authorization,
        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.finalizar(submissaoId, usuario.id(), authorization);
    }

    @GetMapping("/{submissaoId}/resultado")
    public ResultadoSubmissaoResponse resultado(@PathVariable Long submissaoId,
        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.resultado(submissaoId, usuario.id());
    }

    @GetMapping("/aluno/{alunoId}")
    public List<SubmissaoResumoResponse> listarDoAluno(@PathVariable Long alunoId,
        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.listarDoAluno(alunoId, usuario.id());
    }
}
