package com.lms.submissoes.service;

import com.lms.submissoes.dto.QuestaoApiResponse;
import com.lms.submissoes.dto.SalvarRespostaRequest;
import com.lms.submissoes.model.*;
import com.lms.submissoes.repository.RespostaItemRepository;
import com.lms.submissoes.repository.SubmissaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SubmissaoServiceTest {
    private SubmissaoRepository submissaoRepository;
    private RespostaItemRepository respostaRepository;
    private QuestaoClient questaoClient;
    private ContextoProfessorClient contextoProfessorClient;
    private SubmissaoService service;

    @BeforeEach
    void setUp() {
        submissaoRepository = mock(SubmissaoRepository.class);
        respostaRepository = mock(RespostaItemRepository.class);
        questaoClient = mock(QuestaoClient.class);
        contextoProfessorClient = mock(ContextoProfessorClient.class);
        service = new SubmissaoService(submissaoRepository, respostaRepository, questaoClient,
            contextoProfessorClient);
    }

    @Test
    void corrigeCalculaNotaAgrupaTagsEGeraRecomendacao() {
        Submissao submissao = submissaoComId(1L, 2L);
        submissao.getRespostas().add(resposta(submissao, 10L, "B"));
        submissao.getRespostas().add(resposta(submissao, 11L, "A"));
        when(submissaoRepository.findById(1L)).thenReturn(Optional.of(submissao));
        when(questaoClient.buscar(eq(10L), anyString())).thenReturn(questao(10L, "B", "Funções"));
        when(questaoClient.buscar(eq(11L), anyString())).thenReturn(questao(11L, "C", "Funções"));

        var resultado = service.finalizar(1L, 2L, "Bearer token");

        assertThat(resultado.nota()).isEqualTo(5.0);
        assertThat(resultado.percentualAcertos()).isEqualTo(50.0);
        assertThat(resultado.status()).isEqualTo(StatusSubmissao.CORRIGIDA);
        assertThat(resultado.desempenhoPorTag()).singleElement().satisfies(tag -> {
            assertThat(tag.tag()).isEqualTo("Funções");
            assertThat(tag.acertos()).isEqualTo(1);
            assertThat(tag.erros()).isEqualTo(1);
        });
        assertThat(resultado.recomendacoes()).containsExactly(
            "Revisar o conteúdo de Funções e refazer exercícios relacionados ao tema.");
        verify(submissaoRepository).save(submissao);
    }

    @Test
    void submissaoCorrigidaNaoAceitaNovaResposta() {
        Submissao submissao = submissaoComId(1L, 2L);
        submissao.setStatus(StatusSubmissao.CORRIGIDA);
        when(submissaoRepository.findById(1L)).thenReturn(Optional.of(submissao));

        assertThatThrownBy(() -> service.salvarResposta(1L, new SalvarRespostaRequest(10L, "A"), 2L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("não aceita novas respostas");
        verifyNoInteractions(respostaRepository);
    }

    @Test
    void professorVisualizaRespostasEPublicaFeedback() {
        Submissao submissao = submissaoComId(1L, 2L);
        submissao.setStatus(StatusSubmissao.CORRIGIDA);
        RespostaItem resposta = resposta(submissao, 10L, "B");
        resposta.setEnunciado("Questão de funções");
        resposta.setCorreta(true);
        submissao.getRespostas().add(resposta);
        var contexto = new com.lms.submissoes.dto.ContextoProfessorResponse(
            2L, "Ana", 5L, TipoAtividade.SIMULADO, "Simulado de funções");
        when(submissaoRepository.findByStatusOrderByDataFinalizacaoDesc(StatusSubmissao.CORRIGIDA))
            .thenReturn(List.of(submissao));
        when(contextoProfessorClient.buscar(submissao, "Bearer professor"))
            .thenReturn(Optional.of(contexto));

        var listagem = service.listarParaProfessor("Bearer professor");

        assertThat(listagem).singleElement().satisfies(item -> {
            assertThat(item.alunoNome()).isEqualTo("Ana");
            assertThat(item.respostas()).singleElement()
                .extracting(com.lms.submissoes.dto.RespostaProfessorResponse::resposta)
                .isEqualTo("B");
        });

        when(submissaoRepository.findById(1L)).thenReturn(Optional.of(submissao));
        when(contextoProfessorClient.exigirAcesso(submissao, "Bearer professor")).thenReturn(contexto);
        service.publicarFeedback(1L, new com.lms.submissoes.dto.PublicarFeedbackRequest(
            "Continue estudando", Map.of(10L, "Boa resposta")), "Bearer professor");

        assertThat(submissao.getFeedbackGeral()).isEqualTo("Continue estudando");
        assertThat(resposta.getFeedbackProfessor()).isEqualTo("Boa resposta");
        verify(contextoProfessorClient).notificarFeedback(submissao, "Bearer professor");
    }

    private Submissao submissaoComId(Long id, Long alunoId) {
        Submissao submissao = new Submissao();
        ReflectionTestUtils.setField(submissao, "id", id);
        submissao.setAlunoId(alunoId);
        submissao.setAtividadeId(5L);
        submissao.setTipoAtividade(TipoAtividade.SIMULADO);
        submissao.setStatus(StatusSubmissao.EM_ANDAMENTO);
        return submissao;
    }

    private RespostaItem resposta(Submissao submissao, Long questaoId, String alternativa) {
        RespostaItem resposta = new RespostaItem();
        resposta.setSubmissao(submissao);
        resposta.setQuestaoId(questaoId);
        resposta.setAlternativaSelecionada(alternativa);
        return resposta;
    }

    private QuestaoApiResponse questao(Long id, String gabarito, String tag) {
        return new QuestaoApiResponse(id, "Questão " + id, gabarito, "Comentário",
            List.of(new QuestaoApiResponse.TagResumo(1L, tag)));
    }
}
