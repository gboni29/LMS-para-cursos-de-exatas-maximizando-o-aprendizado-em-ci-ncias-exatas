package com.lms.submissoes.service;

import com.lms.submissoes.dto.ContextoProfessorResponse;
import com.lms.submissoes.dto.NotificarFeedbackRequest;
import com.lms.submissoes.model.Submissao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Optional;

@Component
public class ContextoProfessorClient {
    private final RestClient client;
    private final String serviceKey;

    public ContextoProfessorClient(RestClient apiPrincipalClient,
            @Value("${api-principal.service-key}") String serviceKey) {
        this.client = apiPrincipalClient;
        this.serviceKey = serviceKey;
    }

    public Optional<ContextoProfessorResponse> buscar(Submissao submissao, String authorization) {
        try {
            return Optional.ofNullable(client.get().uri(uri -> uri
                    .path("/integracoes/submissoes/contexto-professor")
                    .queryParam("tipoAtividade", submissao.getTipoAtividade())
                    .queryParam("atividadeId", submissao.getAtividadeId())
                    .queryParam("alunoId", submissao.getAlunoId()).build())
                .header("Authorization", authorization)
                .header("X-Service-Key", serviceKey)
                .retrieve().body(ContextoProfessorResponse.class));
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.FORBIDDEN || ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw ex;
        }
    }

    public ContextoProfessorResponse exigirAcesso(Submissao submissao, String authorization) {
        return buscar(submissao, authorization)
            .orElseThrow(() -> new SecurityException("Submissão não pertence às turmas do professor"));
    }

    public void notificarFeedback(Submissao submissao, String authorization) {
        var request = new NotificarFeedbackRequest(submissao.getId(), submissao.getAlunoId(),
                submissao.getAtividadeId(), submissao.getTipoAtividade());
        client.post().uri("/integracoes/submissoes/notificar-feedback")
            .header("Authorization", authorization)
            .header("X-Service-Key", serviceKey)
            .body(request).retrieve().toBodilessEntity();
    }
}
