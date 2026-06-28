package com.lms.service;

import com.lms.dto.InteligenciaDtos.*;
import com.lms.dto.ProgressoDtos.*;
import com.lms.model.*;
import com.lms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InteligenciaService {
    private final ProgressoService progressoService;
    private final TrilhaPreferenciaRepository preferenciaRepository;
    private final MaterialRepository materialRepository;
    private final MatriculaRepository matriculaRepository;
    private final TagRepository tagRepository;

    @Transactional(readOnly = true)
    public TrilhaResponse trilha(User aluno) {
        ProgressoAluno progresso = progressoService.doAluno(aluno);
        Map<Long, StatusSugestao> status = new HashMap<>();
        preferenciaRepository.findByAluno(aluno).forEach(p -> status.put(p.getTag().getId(), p.getStatus()));
        Set<Long> disciplinas = new HashSet<>();
        matriculaRepository.findByAluno(aluno).forEach(m -> disciplinas.add(m.getDisciplina().getId()));
        List<EtapaTrilha> etapas = new ArrayList<>();
        int prioridade = 1;
        for (DesempenhoTag tag : progresso.desempenhoPorTag()) {
            List<MaterialTrilha> materiais = materialRepository.findByTagId(tag.tagId()).stream()
                    .filter(m -> disciplinas.contains(m.getDisciplina().getId()))
                    .map(m -> new MaterialTrilha(m.getId(), m.getTitulo(),
                            m.getArquivoPath() != null ? "/materiais/" + m.getId() + "/arquivo" : m.getUrl())).toList();
            String recomendacao = tag.percentual() < 40 ? "Revisar a teoria e refazer exercícios básicos"
                    : tag.percentual() < 70 ? "Praticar questões intermediárias e revisar os erros" : "Consolidar com desafios avançados";
            etapas.add(new EtapaTrilha(tag.tagId(), tag.tagNome(), tag.percentual(), prioridade++, recomendacao,
                    status.getOrDefault(tag.tagId(), StatusSugestao.PENDENTE), materiais));
        }
        String resumo = etapas.isEmpty() ? "Conclua um simulado para gerar sua primeira trilha personalizada."
                : "Trilha recalculada com todo o seu histórico, priorizando os tópicos com maior oportunidade de evolução.";
        return new TrilhaResponse(resumo, etapas);
    }

    @Transactional
    public void definirStatus(User aluno, Long tagId, StatusSugestao status) {
        Tag tag = tagRepository.findById(tagId).orElseThrow(() -> new NoSuchElementException("Tag não encontrada"));
        TrilhaPreferencia pref = preferenciaRepository.findByAlunoAndTag(aluno, tag).orElseGet(() -> {
            TrilhaPreferencia nova = new TrilhaPreferencia(); nova.setAluno(aluno); nova.setTag(tag); return nova;
        });
        pref.setStatus(status);
        preferenciaRepository.save(pref);
    }

    @Transactional(readOnly = true)
    public RelatorioIaResponse relatorio(User professor, Long disciplinaId) {
        ProgressoTurma turma = progressoService.daTurma(professor, disciplinaId, null, null);
        List<Destaque> destaques = turma.desempenhoPorTag().stream().limit(6)
                .map(t -> new Destaque(t.tagNome(), 100 - t.percentual(),
                        t.percentual() < 50 ? "Retomar fundamentos e aplicar uma atividade de recuperação"
                                : "Reforçar o tópico com uma revisão dirigida"))
                .toList();
        long alunos = turma.alunos().stream().map(DesempenhoAluno::alunoId).distinct().count();
        String resumo = alunos == 0 ? "Ainda não há submissões suficientes para analisar esta turma."
                : "Foram analisados " + alunos + " aluno(s). O relatório prioriza padrões persistentes de erro e tendências por tópico.";
        return new RelatorioIaResponse("Relatório inteligente de aprendizagem", resumo, destaques, turma.tendencias(), alunos);
    }
}
