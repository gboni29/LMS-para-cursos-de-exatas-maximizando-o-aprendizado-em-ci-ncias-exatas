package com.lms.controller;

import com.lms.dto.SubmissaoDtos.*;
import com.lms.model.*;
import com.lms.repository.MatriculaRepository;
import com.lms.repository.SubmissaoRepository;
import com.lms.security.AppUserDetails;
import com.lms.service.AtividadeInfo;
import com.lms.service.AtividadeService;
import com.lms.service.SubmissaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** US-06 (realização de simulados/questionários), US-07 (relatório de erros) e US-08 (sugestões de estudo). */
@RestController
@RequestMapping("/api/submissoes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ALUNO')")
public class SubmissaoController {

    private final SubmissaoRepository submissaoRepository;
    private final MatriculaRepository matriculaRepository;
    private final AtividadeService atividadeService;
    private final SubmissaoService submissaoService;

    // US-06: inicia (ou retoma) a realização de um questionário/simulado
    @PostMapping("/iniciar")
    public SubmissaoResponse iniciar(@Valid @RequestBody IniciarRequest req, @AuthenticationPrincipal AppUserDetails principal) {
        User aluno = principal.getUser();
        AtividadeInfo atividade = atividadeService.buscar(req.tipo(), req.atividadeId());
        verificarAcesso(atividade, aluno);

        Submissao submissao = submissaoRepository.findByAlunoAndTipoAndAtividadeIdOrderByIdDesc(aluno, req.tipo(), req.atividadeId())
                .stream().findFirst()
                .orElseGet(() -> {
                    Submissao nova = new Submissao();
                    nova.setAluno(aluno);
                    nova.setTipo(req.tipo());
                    nova.setAtividadeId(req.atividadeId());
                    nova.setStatus(SubmissaoStatus.EM_ANDAMENTO);
                    nova.setDataInicio(LocalDateTime.now());
                    return submissaoRepository.save(nova);
                });

        if (submissao.getStatus() == SubmissaoStatus.EM_ANDAMENTO && prazoExpirado(atividade)) {
            submissaoService.finalizar(submissao, atividade);
        }

        return toResponse(submissao, atividade);
    }

    // US-06: salvamento automático de respostas, uma a uma
    @PutMapping("/{id}/respostas")
    public SubmissaoResponse responder(@PathVariable Long id, @Valid @RequestBody ResponderRequest req,
                                        @AuthenticationPrincipal AppUserDetails principal) {
        Submissao submissao = buscarDoAluno(id, principal);
        AtividadeInfo atividade = atividadeService.buscar(submissao.getTipo(), submissao.getAtividadeId());

        if (submissao.getStatus() != SubmissaoStatus.EM_ANDAMENTO) {
            throw new IllegalStateException("Esta atividade já foi enviada e não pode ser alterada");
        }
        if (prazoExpirado(atividade)) {
            submissaoService.finalizar(submissao, atividade);
            throw new IllegalStateException("O prazo desta atividade foi encerrado; a submissão foi enviada automaticamente");
        }

        Questao questao = atividade.questoes().stream()
                .filter(q -> q.getId().equals(req.questaoId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Questão não pertence a esta atividade"));

        RespostaItem item = submissao.getRespostas().stream()
                .filter(r -> r.getQuestao().getId().equals(questao.getId()))
                .findFirst()
                .orElseGet(() -> {
                    RespostaItem novo = new RespostaItem();
                    novo.setSubmissao(submissao);
                    novo.setQuestao(questao);
                    submissao.getRespostas().add(novo);
                    return novo;
                });

        item.setResposta(req.resposta() == null ? null : req.resposta().toUpperCase());
        submissaoRepository.save(submissao);

        return toResponse(submissao, atividade);
    }

    @GetMapping("/{id}")
    public SubmissaoResponse buscar(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Submissao submissao = buscarDoAluno(id, principal);
        AtividadeInfo atividade = atividadeService.buscar(submissao.getTipo(), submissao.getAtividadeId());
        return toResponse(submissao, atividade);
    }

    // US-06: revisão/alteração antes do envio + envio (manual ou ao final do prazo)
    @PostMapping("/{id}/finalizar")
    public RelatorioResponse finalizar(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Submissao submissao = buscarDoAluno(id, principal);
        AtividadeInfo atividade = atividadeService.buscar(submissao.getTipo(), submissao.getAtividadeId());

        if (submissao.getStatus() == SubmissaoStatus.EM_ANDAMENTO) {
            submissaoService.finalizar(submissao, atividade);
        }
        return submissaoService.gerarRelatorio(submissao, atividade.titulo());
    }

    // US-07: relatório de erros (fica salvo no histórico do aluno)
    @GetMapping("/{id}/relatorio")
    public RelatorioResponse relatorio(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Submissao submissao = buscarDoAluno(id, principal);
        if (submissao.getStatus() != SubmissaoStatus.ENVIADO) {
            throw new IllegalStateException("Esta atividade ainda não foi enviada");
        }
        AtividadeInfo atividade = atividadeService.buscar(submissao.getTipo(), submissao.getAtividadeId());
        return submissaoService.gerarRelatorio(submissao, atividade.titulo());
    }

    // Histórico do aluno (US-07 / base para US-11)
    @GetMapping("/historico")
    public List<HistoricoItem> historico(@AuthenticationPrincipal AppUserDetails principal) {
        List<Submissao> submissoes = submissaoRepository.findByAlunoOrderByDataInicioDesc(principal.getUser()).stream()
                .filter(s -> s.getStatus() == SubmissaoStatus.ENVIADO)
                .toList();

        // calcula a variação de nota em relação à submissão anterior do MESMO tipo de atividade
        Map<TipoAtividade, Double> ultimaNota = new LinkedHashMap<>();
        List<Submissao> emOrdemCronologica = submissoes.stream()
                .sorted((a, b) -> a.getDataInicio().compareTo(b.getDataInicio())).toList();

        Map<Long, Double> variacaoPorSubmissao = new LinkedHashMap<>();
        for (Submissao s : emOrdemCronologica) {
            Double anterior = ultimaNota.get(s.getTipo());
            variacaoPorSubmissao.put(s.getId(), anterior == null ? null : (s.getNota() - anterior));
            ultimaNota.put(s.getTipo(), s.getNota());
        }

        return submissoes.stream().map(s -> {
            AtividadeInfo atividade = atividadeService.buscar(s.getTipo(), s.getAtividadeId());
            return new HistoricoItem(s.getId(), s.getTipo(), atividade.titulo(), s.getStatus(),
                    s.getDataInicio(), s.getDataEnvio(), s.getNota(), variacaoPorSubmissao.get(s.getId()));
        }).toList();
    }

    private boolean prazoExpirado(AtividadeInfo atividade) {
        return atividade.prazoEntrega() != null && atividade.prazoEntrega().isBefore(LocalDateTime.now());
    }

    private void verificarAcesso(AtividadeInfo atividade, User aluno) {
        if (atividade.status() != AtividadeStatus.PUBLICADO) {
            throw new AccessDeniedException("Atividade não está disponível");
        }
        boolean matriculado = atividade.disciplinas().stream()
                .anyMatch(d -> matriculaRepository.existsByAlunoAndDisciplina(aluno, d));
        if (!matriculado) {
            throw new AccessDeniedException("Aluno não está matriculado na disciplina desta atividade");
        }
    }

    private Submissao buscarDoAluno(Long id, AppUserDetails principal) {
        Submissao submissao = submissaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Submissão não encontrada"));
        if (!submissao.getAluno().getId().equals(principal.getUser().getId())) {
            throw new AccessDeniedException("Submissão não pertence ao aluno logado");
        }
        return submissao;
    }

    private SubmissaoResponse toResponse(Submissao submissao, AtividadeInfo atividade) {
        List<QuestaoAlunoResponse> questoes = atividade.questoes().stream()
                .map(q -> new QuestaoAlunoResponse(q.getId(), q.getEnunciado(), q.getAlternativaA(),
                        q.getAlternativaB(), q.getAlternativaC(), q.getAlternativaD()))
                .toList();

        Map<Long, String> respostas = new LinkedHashMap<>();
        for (RespostaItem item : submissao.getRespostas()) {
            if (item.getResposta() != null) {
                respostas.put(item.getQuestao().getId(), item.getResposta());
            }
        }

        return new SubmissaoResponse(submissao.getId(), submissao.getTipo(), submissao.getAtividadeId(),
                atividade.titulo(), submissao.getStatus(), submissao.getDataInicio(), submissao.getDataEnvio(),
                atividade.prazoEntrega(), submissao.getNota(), questoes, respostas);
    }
}
