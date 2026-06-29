# Conecta Exatas

O Conecta Exatas é um LMS (Learning Management System) voltado ao ensino de ciências exatas. O projeto cria um ambiente integrado no qual professores organizam disciplinas, avaliações e materiais, enquanto alunos realizam atividades, recebem correções e acompanham a própria evolução.

O sistema é dividido em duas aplicações:

- um frontend React responsável pela interface e pela experiência do usuário;
- um backend Spring Boot responsável pelas regras de negócio, segurança, persistência e API REST.

## Objetivo do projeto

O projeto procura fechar o ciclo de aprendizagem:

1. O professor cria uma disciplina e matricula os alunos.
2. O professor cadastra conteúdos, questões e materiais.
3. Questionários e simulados são publicados para as turmas.
4. O aluno responde às atividades com salvamento automático.
5. O backend corrige as respostas e calcula a nota.
6. O aluno recebe o gabarito comentado e identifica suas dificuldades.
7. O sistema relaciona os erros às tags de conteúdo e sugere materiais.
8. Professor e aluno acompanham a evolução por meio dos painéis de progresso.
9. O professor pode publicar feedbacks individuais.
10. O sistema atualiza a trilha de estudo e a análise da turma.

## Perfis do sistema

### Professor

O professor administra o conteúdo pedagógico. Ele pode:

- criar, editar e publicar disciplinas;
- matricular alunos por e-mail;
- criar tags que representam tópicos, como Limites, Derivadas ou Cinemática;
- cadastrar questões de múltipla escolha com gabarito e justificativa;
- montar questionários e simulados;
- publicar PDFs, links e vídeos;
- consultar o desempenho da turma e de cada aluno;
- filtrar resultados por disciplina, simulado ou tag;
- escrever feedbacks gerais ou por questão;
- visualizar padrões de dificuldade da turma;
- exportar a análise da turma em PDF.

### Aluno

O aluno consome os conteúdos e realiza as atividades. Ele pode:

- visualizar suas disciplinas e atividades;
- iniciar, salvar e retomar questionários ou simulados;
- enviar respostas para correção;
- consultar nota, gabarito e justificativas;
- acessar o feedback do professor;
- filtrar materiais por disciplina ou tag;
- visualizar PDFs e vídeos na plataforma;
- acompanhar o desempenho por tópico;
- consultar o histórico de simulados;
- receber uma trilha personalizada de estudos;
- aceitar ou ignorar recomendações.

## Visão geral da arquitetura

```mermaid
flowchart LR
    U[Usuário] --> F[Frontend React]
    F -->|HTTP + JSON| A[API Spring Boot]
    F -->|Bearer JWT| A
    A --> S[Serviços de negócio]
    S --> R[Repositórios JPA]
    R --> D[(Banco H2)]
    A --> P[Arquivos PDF]
    S --> I[Motor analítico local]
```

O frontend nunca acessa o banco diretamente. Toda leitura ou alteração passa pela API. O backend identifica o usuário pelo token JWT, executa as regras de autorização e somente então consulta ou altera os dados.

## Como funciona o backend

O backend está localizado em `backend/` e utiliza Java 17 com Spring Boot 3.

### Organização em camadas

```text
backend/src/main/java/com/lms/
├── controller/   Endpoints da API REST
├── service/      Regras de negócio e cálculos
├── repository/   Consultas e persistência com JPA
├── model/        Entidades e enums do domínio
├── dto/          Dados recebidos e devolvidos pela API
├── security/     Autenticação JWT
├── config/       Configuração do Spring Security
└── exception/    Respostas padronizadas de erro
```

### Controllers

Os controllers recebem as requisições do frontend. Eles validam o perfil autenticado, delegam o processamento aos serviços e devolvem objetos JSON.

Exemplos:

- `AuthController`: autenticação;
- `DisciplinaController`: disciplinas e matrículas;
- `QuestaoController`: banco de questões;
- `QuestionarioController`: questionários;
- `SimuladoController`: simulados;
- `MaterialController`: materiais e arquivos PDF;
- `SubmissaoController`: respostas, correção e histórico;
- `ProgressoController`: desempenho do aluno e da turma;
- `FeedbackController`: feedbacks personalizados;
- `NotificacaoController`: notificações persistentes;
- `InteligenciaController`: trilhas, análises e exportação PDF.

### Services

Os serviços concentram as regras que não devem ficar nos controllers.

#### `SubmissaoService`

- compara as respostas com o gabarito;
- calcula o percentual de acertos;
- marca cada resposta como correta ou incorreta;
- agrupa o desempenho por tag;
- monta o gabarito comentado;
- encontra materiais relacionados às dificuldades.

#### `ProgressoService`

- reúne o histórico de submissões;
- calcula médias por aluno e por tag;
- calcula variações entre simulados;
- cria pontos de evolução ao longo do tempo;
- restringe a visão do professor às próprias turmas.

#### `InteligenciaService`

- analisa todo o histórico do aluno;
- ordena tópicos pela maior oportunidade de melhoria;
- produz recomendações de estudo;
- relaciona recomendações com materiais;
- identifica dificuldades coletivas da turma.

O módulo inteligente é local e determinístico. Não utiliza uma API externa de IA e não exige chave de acesso. Os resultados são recalculados a partir dos dados reais do sistema.

### Persistência

O projeto utiliza Spring Data JPA e Hibernate. As entidades são persistidas em um banco H2 armazenado em arquivo.

As principais relações são:

```mermaid
erDiagram
    USER ||--o{ DISCIPLINA : leciona
    USER ||--o{ MATRICULA : possui
    DISCIPLINA ||--o{ MATRICULA : recebe
    DISCIPLINA ||--o{ QUESTAO : possui
    QUESTAO }o--o{ TAG : classificada_por
    DISCIPLINA ||--o{ MATERIAL : possui
    MATERIAL }o--o{ TAG : classificado_por
    USER ||--o{ SUBMISSAO : realiza
    SUBMISSAO ||--o{ RESPOSTA_ITEM : contem
    QUESTAO ||--o{ RESPOSTA_ITEM : respondida_em
    USER ||--o{ NOTIFICACAO : recebe
```

O Hibernate utiliza `ddl-auto=update`, portanto cria novas tabelas e colunas sem apagar os dados existentes.

### Materiais e arquivos

Os materiais podem ser de três tipos:

- `PDF`: arquivo enviado pelo professor;
- `LINK`: endereço externo;
- `VIDEO`: URL de embed do YouTube ou Vimeo.

PDFs são limitados a 20 MB e ficam em `backend/data/uploads`. O backend não expõe o diretório diretamente: o arquivo é entregue por um endpoint protegido, após verificar se o usuário tem acesso à disciplina.

### Segurança

O backend utiliza Spring Security e JWT.

- O login é o único endpoint público da API.
- O token identifica o usuário em cada requisição.
- Endpoints administrativos exigem o papel `PROFESSOR`.
- Endpoints de atividades e trilha exigem o papel `ALUNO`.
- Professores só manipulam suas próprias disciplinas.
- Alunos só acessam atividades e materiais das disciplinas em que estão matriculados.
- Um aluno não consegue consultar a submissão de outro aluno.

## Como funciona o frontend

O frontend está localizado em `frontend/` e utiliza React 19 com Vite.

### Organização

```text
frontend/src/
├── api/          Cliente HTTP compartilhado
├── auth/         Sessão e autenticação
├── components/   Componentes reutilizáveis
├── pages/
│   ├── aluno/    Funcionalidades do aluno
│   └── professor/Funcionalidades do professor
├── theme/        Tema claro e escuro
├── App.jsx       Rotas e proteção de páginas
└── index.css     Sistema visual responsivo
```

### Rotas e perfis

O `App.jsx` define as rotas principais:

- `/login`: autenticação;
- `/professor`: painel exclusivo do professor;
- `/aluno`: painel exclusivo do aluno.

O componente `PrivateRoute` verifica se existe uma sessão e se o papel do usuário é compatível com a página. Essa proteção melhora a experiência, mas a autorização definitiva sempre ocorre no backend.

### Autenticação no frontend

O `AuthContext` mantém o usuário autenticado e o token. Após o login:

1. O frontend salva o JWT e os dados básicos do usuário no `localStorage`.
2. O interceptor do Axios adiciona `Authorization: Bearer <token>` às requisições.
3. Se a API responder com `401`, a sessão local é removida e o usuário volta ao login.

### Componentes compartilhados

- `Topbar`: identidade, usuário, tema, notificações e saída;
- `ThemeToggle`: alterna entre tema claro e escuro;
- `NotificationProvider`: toasts e confirmações personalizadas;
- `NotificationsMenu`: notificações persistentes recebidas da API;
- `MaterialCard`: links, vídeos e visualização protegida de PDFs;
- `ProgressChart`: gráfico SVG de evolução;
- `StudentProgressView`: visão individual reutilizada pelos dois perfis.

### Painel do professor

O painel organiza as funcionalidades em abas:

- Disciplinas;
- Tags;
- Banco de Questões;
- Questionários;
- Simulados;
- Materiais;
- Progresso;
- Feedbacks;
- Análise inteligente.

### Painel do aluno

O painel do aluno contém:

- Minhas Atividades;
- Materiais;
- Meu Progresso;
- Histórico;
- Minha Trilha.

### Tema e interface

O tema é controlado por `ThemeContext`. A preferência é salva no navegador e aplicada por meio do atributo `data-theme` no elemento raiz. O CSS utiliza variáveis para alterar cores, superfícies e bordas sem duplicar componentes.

Framer Motion é utilizado na tela de login, nas transições das abas e nas notificações.

## Como frontend e backend se integram

O arquivo `frontend/src/api/client.js` cria a instância do Axios com a URL base:

```text
http://localhost:8080/api
```

As páginas chamam caminhos relativos, como `/materiais`, `/submissoes/historico` ou `/progresso/meu`. O Axios combina esses caminhos com a URL base e inclui o JWT automaticamente.

### Fluxo de autenticação

```mermaid
sequenceDiagram
    participant U as Usuário
    participant F as React
    participant B as Spring Boot
    participant D as H2

    U->>F: Informa e-mail e senha
    F->>B: POST /api/auth/login
    B->>D: Busca o usuário
    D-->>B: Usuário e senha criptografada
    B-->>F: JWT e dados do perfil
    F->>F: Salva sessão e abre o painel
```

### Fluxo de uma atividade

```mermaid
sequenceDiagram
    participant A as Aluno
    participant F as React
    participant B as Spring Boot
    participant D as H2

    A->>F: Abre um simulado
    F->>B: POST /submissoes/iniciar
    B->>D: Cria ou recupera a submissão
    B-->>F: Questões e respostas salvas
    A->>F: Marca uma alternativa
    F->>B: PUT /submissoes/{id}/respostas
    B->>D: Salva automaticamente
    A->>F: Finaliza
    F->>B: POST /submissoes/{id}/finalizar
    B->>B: Corrige e calcula nota/tags
    B->>D: Persiste o resultado
    B-->>F: Gabarito comentado e sugestões
```

### Fluxo de feedback

1. O professor abre uma submissão no painel de feedbacks.
2. O frontend envia o feedback geral e os comentários por questão.
3. O backend verifica se a submissão pertence a uma turma do professor.
4. O feedback é salvo na submissão e nas respostas.
5. Uma notificação é criada para o aluno.
6. O menu de notificações consulta a API periodicamente.
7. O feedback passa a aparecer no histórico do aluno.

### Fluxo de um PDF protegido

1. O professor envia o PDF como `multipart/form-data`.
2. O backend valida tipo e tamanho e salva o arquivo.
3. O aluno solicita o arquivo utilizando Axios e JWT.
4. O backend verifica a matrícula.
5. O frontend transforma a resposta em uma URL temporária (`Blob URL`).
6. O navegador exibe o PDF dentro de um `iframe`.

## API resumida

| Módulo | Caminho base | Responsabilidade |
|---|---|---|
| Autenticação | `/api/auth` | Login e emissão do JWT |
| Disciplinas | `/api/disciplinas` | Disciplinas, publicação e matrículas |
| Tags | `/api/tags` | Tópicos de conteúdo |
| Questões | `/api/questoes` | Banco de questões |
| Questionários | `/api/questionarios` | Avaliações por disciplina |
| Simulados | `/api/simulados` | Simulados reutilizáveis |
| Materiais | `/api/materiais` | PDFs, links e vídeos |
| Submissões | `/api/submissoes` | Respostas, correção e histórico |
| Progresso | `/api/progresso` | Desempenho individual e coletivo |
| Feedbacks | `/api/feedbacks` | Comentários do professor |
| Notificações | `/api/notificacoes` | Avisos persistentes |
| Inteligência | `/api/inteligencia` | Trilhas, análises e PDF |

## Microsserviço de Submissões e Correção

O projeto nasceu como um monólito modular. A análise por Event Storming evidenciou Bounded Contexts com ciclos e regras diferentes; o contexto escolhido para a primeira extração foi **Submissões e Correção**. Ele é crítico para o negócio, recebe alto volume de operações durante atividades e concentra regras próprias de tentativa, correção, nota, desempenho por tag e recomendações.

O diretório `submissoes-service/` contém uma aplicação Spring Boot independente. Ela roda na porta `8081`, possui seu próprio banco H2 (`jdbc:h2:file:./data/submissoes`) e não acessa repositories nem tabelas da API principal. A API principal continua na porta `8080`, responsável por autenticação, disciplinas, atividades, questões, materiais e demais módulos existentes.

```mermaid
flowchart LR
    F[Frontend React :5173] -->|conteúdo e autenticação HTTP/JSON| A[API principal :8080]
    F -->|submissões HTTP/JSON + JWT| S[Submissões :8081]
    S -->|consulta de questão HTTP/JSON + JWT + chave interna| A
    A --> D1[(H2 lms)]
    S --> D2[(H2 submissões)]
```

O frontend usa clientes separados: `frontend/src/api/client.js` aponta para `8080` e `frontend/src/api/submissoesClient.js` aponta para `8081`. Ao corrigir, o microsserviço consulta `GET /api/questoes/{questaoId}` na API principal; a chamada encaminha o JWT e inclui `X-Service-Key`, impedindo que o gabarito seja obtido diretamente pelo aluno.

O JWT emitido pela API contém `userId` e `role`. O microsserviço valida a assinatura com a mesma chave e restringe todos os endpoints de submissão ao papel `ALUNO`. Em produção, defina as mesmas variáveis nos dois processos:

```text
JWT_SECRET=<segredo JWT compartilhado>
SUBMISSOES_SERVICE_KEY=<credencial interna entre serviços>
```

Após atualizar o projeto, faça login novamente para receber um token com os novos claims.

### API do microsserviço

| Método | Caminho | Responsabilidade |
|---|---|---|
| `POST` | `/api/submissoes/iniciar` | Inicia ou retoma uma tentativa |
| `POST` | `/api/submissoes/{id}/respostas` | Salva ou atualiza uma resposta |
| `POST` | `/api/submissoes/{id}/finalizar` | Corrige, calcula nota e gera recomendações |
| `GET` | `/api/submissoes/{id}/resultado` | Retorna gabarito e resultado persistido |
| `GET` | `/api/submissoes/aluno/{alunoId}` | Lista as submissões do aluno autenticado |

O resultado final contém nota em escala de 0 a 10, percentual de acertos, respostas corrigidas, comentário do gabarito, desempenho por tag e recomendações. Esses dados formam o contrato para a evolução dos contextos de Progresso e Recomendações sem acoplamento ao banco do serviço.

### Execução das três aplicações

Terminal 1:

```bash
cd backend
mvn spring-boot:run
```

Terminal 2:

```bash
cd submissoes-service
mvn spring-boot:run
```

Terminal 3:

```bash
cd frontend
npm install
npm run dev
```

- Front-end: `http://localhost:5173`
- API principal: `http://localhost:8080`
- Microsserviço de submissões: `http://localhost:8081`

## Executando o projeto

### Requisitos

- Java 17 ou superior;
- Maven 3.9 ou superior;
- Node.js 20.19+/22.12+;
- npm.

### Backend

```bash
cd backend
mvn spring-boot:run
```

O backend inicia em `http://localhost:8080`.

### Frontend

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

No PowerShell, se `npm.ps1` estiver bloqueado:

```powershell
npm.cmd install
npm.cmd run dev
```

O frontend inicia em `http://localhost:5173`.

## Contas de demonstração

Senha de todas as contas: `senha123`.

| Perfil | E-mail |
|---|---|
| Professor | `professor@lms.com` |
| Aluno | `aluno1@lms.com` |
| Aluno | `aluno2@lms.com` |
| Aluno | `aluno3@lms.com` |

## Banco H2

```text
Console: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:file:./data/lms
Usuário: sa
Senha: vazia
```

Os dados iniciais são carregados por `backend/src/main/resources/data.sql`.

## Testes e build

Backend:

```bash
cd backend
mvn test
```

Frontend:

```bash
cd frontend
npm run lint
npm run build
```

Os testes de integração do backend utilizam um banco H2 em memória e verificam autenticação, materiais, progresso, feedbacks, trilha e geração de PDF.

## Configurações importantes

As configurações do backend ficam em `backend/src/main/resources/application.properties`.

| Propriedade | Padrão |
|---|---|
| Porta da API | `8080` |
| Banco | `jdbc:h2:file:./data/lms` |
| Uploads | `./data/uploads` |
| Limite de PDF | `20MB` |
| Validade do JWT | `24 horas` |

Em produção, o segredo JWT, as origens de CORS e as configurações de armazenamento devem ser externalizados e protegidos.
