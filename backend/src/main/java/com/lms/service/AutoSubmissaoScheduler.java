package com.lms.service;

import com.lms.model.Submissao;
import com.lms.model.SubmissaoStatus;
import com.lms.repository.SubmissaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * US-06: ao encerrar o prazo, a submissão em andamento é enviada automaticamente,
 * mesmo que o aluno não esteja com a página aberta.
 */
@Component
@RequiredArgsConstructor
public class AutoSubmissaoScheduler {

    private final SubmissaoRepository submissaoRepository;
    private final AtividadeService atividadeService;
    private final SubmissaoService submissaoService;

    @Scheduled(fixedRate = 60_000)
    public void finalizarSubmissoesComPrazoEncerrado() {
        for (Submissao submissao : submissaoRepository.findByStatus(SubmissaoStatus.EM_ANDAMENTO)) {
            AtividadeInfo atividade = atividadeService.buscar(submissao.getTipo(), submissao.getAtividadeId());
            if (atividade.prazoEntrega() != null && atividade.prazoEntrega().isBefore(LocalDateTime.now())) {
                submissaoService.finalizar(submissao, atividade);
            }
        }
    }
}
