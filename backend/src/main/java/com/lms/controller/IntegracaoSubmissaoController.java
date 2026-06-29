package com.lms.controller;

import com.lms.dto.IntegracaoSubmissaoDtos.ContextoProfessorResponse;
import com.lms.dto.IntegracaoSubmissaoDtos.NotificarFeedbackRequest;
import com.lms.model.Notificacao;
import com.lms.model.Role;
import com.lms.model.TipoAtividade;
import com.lms.model.User;
import com.lms.repository.MatriculaRepository;
import com.lms.repository.NotificacaoRepository;
import com.lms.repository.UserRepository;
import com.lms.security.AppUserDetails;
import com.lms.service.AtividadeInfo;
import com.lms.service.AtividadeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

/** Contratos internos usados pelo microsserviço, sem compartilhamento de banco. */
@RestController
@RequestMapping("/api/integracoes/submissoes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROFESSOR')")
public class IntegracaoSubmissaoController {
    private final AtividadeService atividadeService;
    private final MatriculaRepository matriculaRepository;
    private final UserRepository userRepository;
    private final NotificacaoRepository notificacaoRepository;

    @Value("${integrations.submissoes-service-key}")
    private String serviceKey;

    @GetMapping("/contexto-professor")
    public ContextoProfessorResponse contextoProfessor(@RequestParam TipoAtividade tipoAtividade,
            @RequestParam Long atividadeId, @RequestParam Long alunoId,
            @RequestHeader("X-Service-Key") String receivedServiceKey,
            @AuthenticationPrincipal AppUserDetails principal) {
        validarServiceKey(receivedServiceKey);
        AtividadeInfo atividade = validarAcesso(tipoAtividade, atividadeId, alunoId, principal);
        User aluno = userRepository.findById(alunoId)
                .filter(user -> user.getRole() == Role.ALUNO)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado"));
        return new ContextoProfessorResponse(aluno.getId(), aluno.getNome(), atividadeId,
                tipoAtividade, atividade.titulo());
    }

    @PostMapping("/notificar-feedback")
    public void notificarFeedback(@RequestBody NotificarFeedbackRequest request,
            @RequestHeader("X-Service-Key") String receivedServiceKey,
            @AuthenticationPrincipal AppUserDetails principal) {
        validarServiceKey(receivedServiceKey);
        AtividadeInfo atividade = validarAcesso(request.tipoAtividade(), request.atividadeId(),
                request.alunoId(), principal);
        User aluno = userRepository.findById(request.alunoId())
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado"));
        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(aluno);
        notificacao.setMensagem("Seu professor publicou um feedback em " + atividade.titulo());
        notificacao.setLinkReferencia("/aluno?historico=" + request.submissaoId());
        notificacaoRepository.save(notificacao);
    }

    private AtividadeInfo validarAcesso(TipoAtividade tipo, Long atividadeId, Long alunoId,
            AppUserDetails principal) {
        AtividadeInfo atividade = atividadeService.buscar(tipo, atividadeId);
        boolean pertenceAoProfessor = atividade.disciplinas().stream()
                .anyMatch(d -> d.getProfessor().getId().equals(principal.getUser().getId()));
        if (!pertenceAoProfessor) throw new AccessDeniedException("Atividade não pertence ao professor");
        User aluno = userRepository.findById(alunoId)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado"));
        boolean alunoDaTurma = atividade.disciplinas().stream()
                .anyMatch(d -> matriculaRepository.existsByAlunoAndDisciplina(aluno, d));
        if (!alunoDaTurma) throw new AccessDeniedException("Aluno não pertence à turma da atividade");
        return atividade;
    }

    private void validarServiceKey(String receivedServiceKey) {
        if (!serviceKey.equals(receivedServiceKey)) {
            throw new AccessDeniedException("Credencial de integração inválida");
        }
    }
}
