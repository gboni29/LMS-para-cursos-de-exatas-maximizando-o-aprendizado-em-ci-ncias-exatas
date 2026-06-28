package com.lms.service;

import com.lms.dto.SubmissaoDtos.*;
import com.lms.model.*;
import com.lms.repository.MaterialRepository;
import com.lms.repository.RespostaItemRepository;
import com.lms.repository.SubmissaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** Lógica de correção, relatório de erros (US-07) e sugestões de estudo (US-08). */
@Service
@RequiredArgsConstructor
public class SubmissaoService {

    private final RespostaItemRepository respostaItemRepository;
    private final MaterialRepository materialRepository;
    private final SubmissaoRepository submissaoRepository;

    /** Corrige a submissão, calcula a nota e marca como ENVIADO. */
    public void finalizar(Submissao submissao, AtividadeInfo atividade) {
        Map<Long, RespostaItem> porQuestao = submissao.getRespostas().stream()
                .collect(Collectors.toMap(r -> r.getQuestao().getId(), r -> r));

        int total = atividade.questoes().size();
        int acertos = 0;

        for (Questao questao : atividade.questoes()) {
            RespostaItem item = porQuestao.get(questao.getId());
            if (item == null) {
                item = new RespostaItem();
                item.setSubmissao(submissao);
                item.setQuestao(questao);
                item.setResposta(null);
                submissao.getRespostas().add(item);
            }
            boolean correta = item.getResposta() != null && item.getResposta().equalsIgnoreCase(questao.getGabarito());
            item.setCorreta(correta);
            if (correta) acertos++;
            respostaItemRepository.save(item);
        }

        submissao.setNota(total == 0 ? 0.0 : (acertos * 100.0) / total);
        submissao.setStatus(SubmissaoStatus.ENVIADO);
        submissao.setDataEnvio(LocalDateTime.now());
        submissaoRepository.save(submissao);
    }

    /** US-07 + US-08: monta o relatório de erros com percentuais por tag e sugestões de materiais. */
    public RelatorioResponse gerarRelatorio(Submissao submissao, String titulo) {
        List<ItemRelatorio> itens = new ArrayList<>();
        List<ItemRelatorio> itensErrados = new ArrayList<>();

        // tagId -> [totalQuestoes, acertos]
        Map<Long, String> nomeTag = new LinkedHashMap<>();
        Map<Long, int[]> desempenhoPorTag = new LinkedHashMap<>();

        for (RespostaItem item : submissao.getRespostas()) {
            Questao questao = item.getQuestao();
            boolean correta = Boolean.TRUE.equals(item.getCorreta());

            for (Tag tag : questao.getTags()) {
                nomeTag.putIfAbsent(tag.getId(), tag.getNome());
                int[] contagem = desempenhoPorTag.computeIfAbsent(tag.getId(), k -> new int[2]);
                contagem[0]++; // total
                if (correta) contagem[1]++; // acertos
            }

            List<String> tags = questao.getTags().stream().map(Tag::getNome).toList();
            String justificativa = (questao.getJustificativa() == null || questao.getJustificativa().isBlank())
                    ? "Sem justificativa informada" : questao.getJustificativa();
            ItemRelatorio itemRelatorio = new ItemRelatorio(questao.getId(), questao.getEnunciado(),
                    item.getResposta(), questao.getGabarito(), justificativa, correta, tags, item.getFeedbackProfessor());
            itens.add(itemRelatorio);
            if (!correta) itensErrados.add(itemRelatorio);
        }

        List<TagDesempenho> percentuaisPorTag = desempenhoPorTag.entrySet().stream()
                .map(e -> {
                    int totalQ = e.getValue()[0];
                    int acertosQ = e.getValue()[1];
                    double pct = totalQ == 0 ? 0.0 : (acertosQ * 100.0) / totalQ;
                    return new TagDesempenho(e.getKey(), nomeTag.get(e.getKey()), totalQ, acertosQ, pct);
                })
                .sorted(Comparator.comparingDouble(TagDesempenho::percentualAcerto))
                .toList();

        // US-08: tags com pior desempenho (com pelo menos um erro), ordenadas por taxa de erro desc
        List<Sugestao> sugestoes = percentuaisPorTag.stream()
                .filter(t -> t.acertos() < t.totalQuestoes())
                .map(t -> {
                    double taxaErro = 100.0 - t.percentualAcerto();
                    List<MaterialResumo> materiais = materialRepository.findByTagId(t.tagId()).stream()
                            .map(m -> new MaterialResumo(m.getId(), m.getTitulo(), m.getUrl()))
                            .toList();
                    return new Sugestao(t.tagId(), t.tagNome(), taxaErro, materiais);
                })
                .sorted(Comparator.comparingDouble(Sugestao::taxaErro).reversed())
                .toList();

        return new RelatorioResponse(submissao.getId(), titulo, submissao.getNota(), submissao.getDataEnvio(),
                itens, itensErrados, percentuaisPorTag, sugestoes, submissao.getFeedbackGeral(), submissao.getFeedbackPublicadoEm());
    }
}
