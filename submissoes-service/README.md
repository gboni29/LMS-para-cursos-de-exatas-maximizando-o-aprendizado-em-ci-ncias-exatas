# Submissões e Correção

Microsserviço Spring Boot do Bounded Context de submissões do Conecta Exatas.

## Executar

Com a API principal já iniciada na porta `8080`:

```bash
mvn spring-boot:run
```

O serviço inicia em `http://localhost:8081` e cria seu banco isolado em `data/submissoes` (relativo a este diretório).

As rotas `/api/submissoes/**` exigem um JWT de aluno emitido pela API principal. `JWT_SECRET` e `SUBMISSOES_SERVICE_KEY` podem substituir os valores acadêmicos padrão; use os mesmos valores no backend principal.

## Testar

```bash
mvn test
```
