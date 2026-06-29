package com.lms.submissoes.service;

import com.lms.submissoes.dto.*;
import com.lms.submissoes.model.*;
import com.lms.submissoes.repository.RespostaItemRepository;
import com.lms.submissoes.repository.SubmissaoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SubmissaoService {
    private final SubmissaoRepository submissaoRepository;
    private final RespostaItemRepository respostaRepository;
    private final QuestaoClient questaoClient;
    private final ContextoProfessorClient contextoProfessorClient;

    public SubmissaoService(SubmissaoRepository submissaoRepository, RespostaItemRepository respostaRepository,
                            QuestaoClient questaoClient, ContextoProfessorClient contextoProfessorClient) {
        this.submissaoRepository = submissaoRepository;
        this.respostaRepository = respostaRepository;
        this.questaoClient = questaoClient;
        this.contextoProfessorClient = contextoProfessorClient;
    }

    @Transactional
    public IniciarSubmissaoResponse iniciar(IniciarSubmissaoRequest request, Long alunoAutenticado) {
        validarAluno(request.alunoId(), alunoAutenticado);
        Submissao submissao = submissaoRepository
            .findFirstByAlunoIdAndAtividadeIdAndTipoAtividadeOrderByIdDesc(
                request.alunoId(), request.atividadeId(), request.tipoAtividade())
            .orElseGet(() -> {
                Submissao nova = new Submissao();
                nova.setAlunoId(request.alunoId());
                nova.setAtividadeId(request.atividadeId());
                nova.setTipoAtividade(request.tipoAtividade());
                return submissaoRepository.save(nova);
            });
        return inicioResponse(submissao);
    }

    @Transactional
    public IniciarSubmissaoResponse salvarResposta(Long submissaoId, SalvarRespostaRequest request,
                                                    Long alunoAutenticado) {
        Submissao submissao = buscarDoAluno(submissaoId, alunoAutenticado);
        if (submissao.getStatus() == StatusSubmissao.FINALIZADA || submissao.getStatus() == StatusSubmissao.CORRIGIDA) {
            throw new IllegalStateException("Uma submissão finalizada não aceita novas respostas");
        }
        RespostaItem item = respostaRepository.findBySubmissaoIdAndQuestaoId(submissaoId, request.questaoId())
            .orElseGet(() -> {
                RespostaItem nova = new RespostaItem();
                nova.setSubmissao(submissao);
                nova.setQuestaoId(request.questaoId());
                submissao.getRespostas().add(nova);
                return nova;
            });
        item.setAlternativaSelecionada(request.alternativaSelecionada().toUpperCase(Locale.ROOT));
        submissao.setStatus(StatusSubmissao.EM_ANDAMENTO);
        submissaoRepository.save(submissao);
        return inicioResponse(submissao);
    }

    @Transactional
    public ResultadoSubmissaoResponse finalizar(Long submissaoId, Long alunoAutenticado, String authorization) {
        Submissao submissao = buscarDoAluno(submissaoId, alunoAutenticado);
        if (submissao.getStatus() == StatusSubmissao.CORRIGIDA) return toResultado(submissao);
        if (submissao.getRespostas().isEmpty()) {
            throw new IllegalStateException("A submissão precisa ter ao menos uma resposta para ser finalizada");
        }
        submissao.setStatus(StatusSubmissao.FINALIZADA);

        int acertos = 0;
        Map<String, int[]> contagemTags = new LinkedHashMap<>();
        for (RespostaItem item : submissao.getRespostas()) {
            QuestaoApiResponse questao = questaoClient.buscar(item.getQuestaoId(), authorization);
            boolean correta = questao.gabarito().equalsIgnoreCase(item.getAlternativaSelecionada());
            item.setCorreta(correta);
            item.setEnunciado(questao.enunciado());
            item.setAlternativaCorreta(questao.gabarito().toUpperCase(Locale.ROOT));
            item.setComentarioGabarito(questao.justificativa());
            Set<String> tags = questao.tags() == null ? new LinkedHashSet<>() : questao.tags().stream()
                .map(QuestaoApiResponse.TagResumo::nome).collect(Collectors.toCollection(LinkedHashSet::new));
            if (tags.isEmpty()) tags.add("Sem tag");
            item.setTags(tags);
            if (correta) acertos++;
            tags.forEach(tag -> {
                int[] valores = contagemTags.computeIfAbsent(tag, ignored -> new int[2]);
                valores[0]++;
                if (correta) valores[1]++;
            });
        }

        int total = submissao.getRespostas().size();
        double percentual = arredondar(acertos * 100.0 / total);
        submissao.setPercentualAcertos(percentual);
        submissao.setNota(arredondar(percentual / 10.0));
        submissao.setDataFinalizacao(LocalDateTime.now());

        ResultadoSubmissao resultado = new ResultadoSubmissao();
        resultado.setSubmissao(submissao);
        contagemTags.forEach((tag, valores) -> {
            DesempenhoPorTag desempenho = new DesempenhoPorTag();
            desempenho.setResultado(resultado);
            desempenho.setTag(tag);
            desempenho.setTotalQuestoes(valores[0]);
            desempenho.setAcertos(valores[1]);
            desempenho.setErros(valores[0] - valores[1]);
            desempenho.setPercentualAcertos(arredondar(valores[1] * 100.0 / valores[0]));
            resultado.getDesempenhos().add(desempenho);
        });
        resultado.getDesempenhos().stream()
            .filter(d -> d.getErros() > 0)
            .sorted(Comparator.comparingInt(DesempenhoPorTag::getErros).reversed().thenComparing(DesempenhoPorTag::getTag))
            .forEach(d -> resultado.getRecomendacoes().add(
                "Revisar o conteúdo de " + d.getTag() + " e refazer exercícios relacionados ao tema."));
        submissao.setResultado(resultado);
        submissao.setStatus(StatusSubmissao.CORRIGIDA);
        submissaoRepository.save(submissao);
        return toResultado(submissao);
    }

    @Transactional
    public ResultadoSubmissaoResponse resultado(Long submissaoId, Long alunoAutenticado) {
        Submissao submissao = buscarDoAluno(submissaoId, alunoAutenticado);
        if (submissao.getStatus() != StatusSubmissao.CORRIGIDA || submissao.getResultado() == null) {
            throw new IllegalStateException("A submissão ainda não foi corrigida");
        }
        return toResultado(submissao);
    }

    @Transactional
    public List<SubmissaoResumoResponse> listarDoAluno(Long alunoId, Long alunoAutenticado) {
        validarAluno(alunoId, alunoAutenticado);
        return submissaoRepository.findByAlunoIdOrderByDataInicioDesc(alunoId).stream().map(s ->
            new SubmissaoResumoResponse(s.getId(), s.getAlunoId(), s.getAtividadeId(), s.getTipoAtividade(),
                s.getStatus(), s.getNota(), s.getPercentualAcertos(), s.getDataInicio(), s.getDataFinalizacao()))
            .toList();
    }

    @Transactional
    public List<SubmissaoProfessorResponse> listarParaProfessor(String authorization) {
        List<SubmissaoProfessorResponse> resultado = new ArrayList<>();
        for (Submissao submissao : submissaoRepository
                .findByStatusOrderByDataFinalizacaoDesc(StatusSubmissao.CORRIGIDA)) {
            contextoProfessorClient.buscar(submissao, authorization).ifPresent(contexto ->
                resultado.add(toProfessorResponse(submissao, contexto)));
        }
        return resultado;
    }

    @Transactional
    public SubmissaoProfessorResponse publicarFeedback(Long submissaoId, PublicarFeedbackRequest request,
                                                        String authorization) {
        Submissao submissao = submissaoRepository.findById(submissaoId)
            .orElseThrow(() -> new NoSuchElementException("Submissão não encontrada"));
        if (submissao.getStatus() != StatusSubmissao.CORRIGIDA) {
            throw new IllegalStateException("A submissão ainda não foi corrigida");
        }
        ContextoProfessorResponse contexto = contextoProfessorClient.exigirAcesso(submissao, authorization);
        submissao.setFeedbackGeral(request.feedbackGeral());
        submissao.setFeedbackPublicadoEm(LocalDateTime.now());
        if (request.feedbackPorQuestao() != null) {
            submissao.getRespostas().forEach(resposta -> {
                if (request.feedbackPorQuestao().containsKey(resposta.getQuestaoId())) {
                    resposta.setFeedbackProfessor(request.feedbackPorQuestao().get(resposta.getQuestaoId()));
                }
            });
        }
        submissaoRepository.save(submissao);
        contextoProfessorClient.notificarFeedback(submissao, authorization);
        return toProfessorResponse(submissao, contexto);
    }

    private Submissao buscarDoAluno(Long id, Long alunoId) {
        Submissao submissao = submissaoRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Submissão não encontrada"));
        validarAluno(submissao.getAlunoId(), alunoId);
        return submissao;
    }

    private void validarAluno(Long dono, Long autenticado) {
        if (!Objects.equals(dono, autenticado)) throw new SecurityException("A submissão não pertence ao aluno autenticado");
    }

    private IniciarSubmissaoResponse inicioResponse(Submissao submissao) {
        Map<Long, String> respostas = submissao.getRespostas().stream().collect(Collectors.toMap(
            RespostaItem::getQuestaoId, RespostaItem::getAlternativaSelecionada, (a, b) -> b, LinkedHashMap::new));
        return new IniciarSubmissaoResponse(submissao.getId(), submissao.getStatus(), submissao.getDataInicio(), respostas);
    }

    private ResultadoSubmissaoResponse toResultado(Submissao s) {
        List<RespostaCorrigidaResponse> respostas = s.getRespostas().stream().map(r ->
            new RespostaCorrigidaResponse(r.getQuestaoId(), r.getEnunciado(), r.getAlternativaSelecionada(),
                r.getAlternativaCorreta(), Boolean.TRUE.equals(r.getCorreta()), r.getComentarioGabarito(),
                List.copyOf(r.getTags()), r.getFeedbackProfessor())).toList();
        List<DesempenhoPorTagResponse> desempenhos = s.getResultado().getDesempenhos().stream().map(d ->
            new DesempenhoPorTagResponse(d.getTag(), d.getTotalQuestoes(), d.getAcertos(), d.getErros(),
                d.getPercentualAcertos())).toList();
        return new ResultadoSubmissaoResponse(s.getId(), s.getAlunoId(), s.getAtividadeId(), s.getTipoAtividade(),
            s.getNota(), s.getPercentualAcertos(), s.getStatus(), s.getDataInicio(), s.getDataFinalizacao(),
            respostas, desempenhos, List.copyOf(s.getResultado().getRecomendacoes()),
            s.getFeedbackGeral(), s.getFeedbackPublicadoEm());
    }

    private SubmissaoProfessorResponse toProfessorResponse(Submissao s, ContextoProfessorResponse contexto) {
        List<RespostaProfessorResponse> respostas = s.getRespostas().stream().map(r ->
            new RespostaProfessorResponse(r.getQuestaoId(), r.getEnunciado(), r.getAlternativaSelecionada(),
                Boolean.TRUE.equals(r.getCorreta()), r.getFeedbackProfessor())).toList();
        return new SubmissaoProfessorResponse(s.getId(), s.getAlunoId(), contexto.alunoNome(), s.getAtividadeId(),
            s.getTipoAtividade(), contexto.atividadeTitulo(), s.getNota(), s.getPercentualAcertos(),
            s.getDataFinalizacao(), s.getFeedbackGeral(), respostas);
    }

    private double arredondar(double valor) { return Math.round(valor * 10.0) / 10.0; }
}
