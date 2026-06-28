package com.lms.service;

import com.lms.dto.ProgressoDtos.*;
import com.lms.model.*;
import com.lms.repository.SubmissaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProgressoService {
    private final SubmissaoRepository submissaoRepository;
    private final AtividadeService atividadeService;

    public ProgressoAluno doAluno(User aluno) {
        List<Submissao> todas = submissaoRepository.findByAlunoOrderByDataInicioDesc(aluno).stream()
                .filter(s -> s.getStatus() == SubmissaoStatus.ENVIADO).toList();
        List<Submissao> simulados = todas.stream().filter(s -> s.getTipo() == TipoAtividade.SIMULADO).toList();
        return montarAluno(aluno, todas, simulados);
    }

    public ProgressoAluno doAlunoParaProfessor(User aluno, User professor) {
        List<Submissao> permitidas = submissaoRepository.findByAlunoOrderByDataInicioDesc(aluno).stream()
                .filter(s -> s.getStatus() == SubmissaoStatus.ENVIADO)
                .filter(s -> pertenceAoProfessor(s, professor.getId())).toList();
        return montarAluno(aluno, permitidas,
                permitidas.stream().filter(s -> s.getTipo() == TipoAtividade.SIMULADO).toList());
    }

    public ProgressoTurma daTurma(User professor, Long disciplinaId, Long simuladoId, Long tagId) {
        List<Submissao> filtradas = submissaoRepository.findAll().stream()
                .filter(s -> s.getStatus() == SubmissaoStatus.ENVIADO)
                .filter(s -> pertenceAoProfessor(s, professor.getId()))
                .filter(s -> disciplinaId == null || atividadeService.buscar(s.getTipo(), s.getAtividadeId()).disciplinas()
                        .stream().anyMatch(d -> d.getId().equals(disciplinaId)))
                .filter(s -> simuladoId == null || s.getTipo() == TipoAtividade.SIMULADO && s.getAtividadeId().equals(simuladoId))
                .filter(s -> tagId == null || s.getRespostas().stream().anyMatch(r -> r.getQuestao().getTags().stream()
                        .anyMatch(t -> t.getId().equals(tagId))))
                .toList();

        List<DesempenhoAluno> alunos = filtradas.stream().collect(Collectors.groupingBy(Submissao::getAluno)).entrySet().stream()
                .map(e -> new DesempenhoAluno(e.getKey().getId(), e.getKey().getNome(), e.getValue().size(),
                        e.getValue().stream().mapToDouble(s -> Objects.requireNonNullElse(s.getNota(), 0.0)).average().orElse(0)))
                .sorted(Comparator.comparing(DesempenhoAluno::media)).toList();
        List<DesempenhoTag> tags = agregarTags(filtradas).stream()
                .filter(t -> tagId == null || t.tagId().equals(tagId)).toList();
        List<EvolucaoTag> tendencias = evolucao(filtradas).stream()
                .filter(t -> tagId == null || t.tagId().equals(tagId)).toList();
        return new ProgressoTurma(alunos, tags, tendencias);
    }

    private ProgressoAluno montarAluno(User aluno, List<Submissao> todas, List<Submissao> simulados) {
        List<HistoricoSimulado> historico = new ArrayList<>();
        Double anterior = null;
        List<Submissao> cronologico = simulados.stream().sorted(Comparator.comparing(Submissao::getDataEnvio)).toList();
        for (Submissao s : cronologico) {
            double nota = Objects.requireNonNullElse(s.getNota(), 0.0);
            historico.add(new HistoricoSimulado(s.getId(), atividadeService.buscar(s.getTipo(), s.getAtividadeId()).titulo(),
                    s.getDataEnvio(), nota, anterior == null ? null : nota - anterior));
            anterior = nota;
        }
        Collections.reverse(historico);
        return new ProgressoAluno(aluno.getId(), aluno.getNome(), agregarTags(todas), evolucao(todas), historico);
    }

    private List<DesempenhoTag> agregarTags(List<Submissao> submissoes) {
        Map<Long, long[]> contagem = new LinkedHashMap<>();
        Map<Long, String> nomes = new HashMap<>();
        submissoes.forEach(s -> s.getRespostas().forEach(r -> r.getQuestao().getTags().forEach(t -> {
            nomes.put(t.getId(), t.getNome());
            long[] c = contagem.computeIfAbsent(t.getId(), k -> new long[2]);
            c[0]++;
            if (Boolean.TRUE.equals(r.getCorreta())) c[1]++;
        })));
        return contagem.entrySet().stream().map(e -> {
            double pct = e.getValue()[0] == 0 ? 0 : e.getValue()[1] * 100.0 / e.getValue()[0];
            return new DesempenhoTag(e.getKey(), nomes.get(e.getKey()), e.getValue()[0], e.getValue()[1], pct, pct < 60);
        }).sorted(Comparator.comparingDouble(DesempenhoTag::percentual)).toList();
    }

    private List<EvolucaoTag> evolucao(List<Submissao> submissoes) {
        List<EvolucaoTag> pontos = new ArrayList<>();
        submissoes.stream().sorted(Comparator.comparing(Submissao::getDataEnvio)).forEach(s -> {
            Map<Tag, long[]> porTag = new LinkedHashMap<>();
            s.getRespostas().forEach(r -> r.getQuestao().getTags().forEach(t -> {
                long[] c = porTag.computeIfAbsent(t, k -> new long[2]); c[0]++;
                if (Boolean.TRUE.equals(r.getCorreta())) c[1]++;
            }));
            porTag.forEach((tag, c) -> pontos.add(new EvolucaoTag(s.getId(), tag.getId(), tag.getNome(),
                    s.getDataEnvio(), c[0] == 0 ? 0 : c[1] * 100.0 / c[0])));
        });
        return pontos;
    }

    private boolean pertenceAoProfessor(Submissao s, Long professorId) {
        try {
            return atividadeService.buscar(s.getTipo(), s.getAtividadeId()).disciplinas().stream()
                    .anyMatch(d -> d.getProfessor().getId().equals(professorId));
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
