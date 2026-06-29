package com.lms.submissoes.service;

import com.lms.submissoes.dto.QuestaoApiResponse;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;

@Component
public class QuestaoClient {
    private final RestClient client;
    private final String serviceKey;

    public QuestaoClient(RestClient apiPrincipalClient,
                         @Value("${api-principal.service-key}") String serviceKey) {
        this.client = apiPrincipalClient;
        this.serviceKey = serviceKey;
    }

    public QuestaoApiResponse buscar(Long questaoId, String authorization) {
        QuestaoApiResponse questao = client.get().uri("/questoes/{id}", questaoId)
            .header("Authorization", authorization)
            .header("X-Service-Key", serviceKey)
            .retrieve().body(QuestaoApiResponse.class);
        if (questao == null) throw new IllegalStateException("A API principal retornou uma questão vazia");
        return questao;
    }
}
