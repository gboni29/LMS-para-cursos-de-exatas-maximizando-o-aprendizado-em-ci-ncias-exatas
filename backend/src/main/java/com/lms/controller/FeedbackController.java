package com.lms.controller;

import com.lms.dto.FeedbackDtos.FeedbackRequest;
import com.lms.dto.FeedbackDtos.RespostaFeedback;
import com.lms.dto.FeedbackDtos.SubmissaoFeedback;
import com.lms.model.*;
import com.lms.repository.*;
import com.lms.security.AppUserDetails;
import com.lms.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROFESSOR')")
public class FeedbackController {
    private final SubmissaoRepository submissaoRepository;
    private final RespostaItemRepository respostaItemRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final AtividadeService atividadeService;

    @GetMapping("/submissoes")
    public List<SubmissaoFeedback> listar(@AuthenticationPrincipal AppUserDetails principal) {
        return submissaoRepository.findAll().stream()
                .filter(s -> s.getStatus() == SubmissaoStatus.ENVIADO)
                .filter(s -> atividadeService.buscar(s.getTipo(), s.getAtividadeId()).disciplinas().stream()
                        .anyMatch(d -> d.getProfessor().getId().equals(principal.getUser().getId())))
                .sorted((a, b) -> b.getDataEnvio().compareTo(a.getDataEnvio()))
                .map(s -> new SubmissaoFeedback(s.getId(), s.getAluno().getId(), s.getAluno().getNome(),
                        atividadeService.buscar(s.getTipo(), s.getAtividadeId()).titulo(), s.getNota(), s.getDataEnvio(),
                        s.getFeedbackGeral(), s.getRespostas().stream().map(r -> new RespostaFeedback(r.getQuestao().getId(),
                                r.getQuestao().getEnunciado(), r.getResposta(), Boolean.TRUE.equals(r.getCorreta()),
                                r.getFeedbackProfessor())).toList())).toList();
    }

    @PutMapping("/submissoes/{id}")
    public void publicar(@PathVariable Long id, @RequestBody FeedbackRequest request,
                         @AuthenticationPrincipal AppUserDetails principal) {
        Submissao submissao = submissaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Submissão não encontrada"));
        AtividadeInfo atividade = atividadeService.buscar(submissao.getTipo(), submissao.getAtividadeId());
        if (atividade.disciplinas().stream().noneMatch(d -> d.getProfessor().getId().equals(principal.getUser().getId())))
            throw new AccessDeniedException("Submissão não pertence às suas turmas");
        if (submissao.getStatus() != SubmissaoStatus.ENVIADO)
            throw new IllegalStateException("A atividade ainda não foi enviada");

        submissao.setFeedbackGeral(request.feedbackGeral());
        submissao.setFeedbackPublicadoEm(LocalDateTime.now());
        if (request.feedbackPorQuestao() != null) {
            submissao.getRespostas().forEach(item -> {
                if (request.feedbackPorQuestao().containsKey(item.getQuestao().getId())) {
                    item.setFeedbackProfessor(request.feedbackPorQuestao().get(item.getQuestao().getId()));
                    respostaItemRepository.save(item);
                }
            });
        }
        submissaoRepository.save(submissao);

        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(submissao.getAluno());
        notificacao.setMensagem("Seu professor publicou um feedback em " + atividade.titulo());
        notificacao.setLinkReferencia("/aluno?historico=" + submissao.getId());
        notificacaoRepository.save(notificacao);
    }
}
