-- Dados de exemplo (seed) para desenvolvimento e testes manuais.
-- Senha de todos os usuários: senha123

MERGE INTO users (id, nome, email, senha, role) VALUES
 (1, 'Prof. Arthur Gonçalves', 'professor@lms.com', '$2b$10$pk54EkAVpZ0FfnqPQNIxXeUPy600REZaPQdj6GxTJfoDCXSZpT6Hu', 'PROFESSOR'),
 (2, 'Ana Beatriz', 'aluno1@lms.com', '$2b$10$pk54EkAVpZ0FfnqPQNIxXeUPy600REZaPQdj6GxTJfoDCXSZpT6Hu', 'ALUNO'),
 (3, 'Bruno Silva', 'aluno2@lms.com', '$2b$10$pk54EkAVpZ0FfnqPQNIxXeUPy600REZaPQdj6GxTJfoDCXSZpT6Hu', 'ALUNO'),
 (4, 'Carla Souza', 'aluno3@lms.com', '$2b$10$pk54EkAVpZ0FfnqPQNIxXeUPy600REZaPQdj6GxTJfoDCXSZpT6Hu', 'ALUNO');

MERGE INTO disciplinas (id, nome, codigo, ementa, carga_horaria, status, professor_id) VALUES
 (1, 'Cálculo I', 'CALC1', 'Limites, derivadas, integrais e aplicações.', 80, 'PUBLICADA', 1),
 (2, 'Física I', 'FIS1', 'Cinemática, dinâmica e leis de Newton.', 60, 'PUBLICADA', 1),
 (3, 'Álgebra Linear', 'ALG1', 'Matrizes, vetores e transformações lineares.', 60, 'RASCUNHO', 1);

MERGE INTO matriculas (id, aluno_id, disciplina_id) VALUES
 (1, 2, 1),
 (2, 3, 1),
 (3, 4, 1),
 (4, 2, 2);

MERGE INTO tags (id, nome) VALUES
 (1, 'Limites'),
 (2, 'Derivadas'),
 (3, 'Integrais'),
 (4, 'Cinemática'),
 (5, 'Leis de Newton');

-- Questões de Cálculo I
MERGE INTO questoes (id, enunciado, alternativaa, alternativab, alternativac, alternativad, gabarito, justificativa, disciplina_id) VALUES
 (1, 'Qual o valor do limite de (x^2 - 1)/(x - 1) quando x tende a 1?', '0', '1', '2', 'Indefinido', 'C', 'Fatorando, (x-1)(x+1)/(x-1) = x+1, que tende a 2 quando x->1.', 1),
 (2, 'O limite de sen(x)/x quando x tende a 0 é igual a:', '0', '1', 'Infinito', 'Não existe', 'B', 'É um limite fundamental do cálculo, igual a 1.', 1),
 (3, 'A derivada de f(x) = x^3 é:', '3x', '3x^2', 'x^2', 'x^3/3', 'B', 'Pela regra do tombo (regra da potência), d/dx[x^n] = n*x^(n-1), logo 3x^2.', 1),
 (4, 'A derivada de f(x) = sen(x) é:', 'cos(x)', '-cos(x)', '-sen(x)', 'sen(x)', 'A', 'A derivada da função seno é a função cosseno.', 1),
 (5, 'A integral indefinida de f(x) = 2x é:', 'x^2 + C', '2x^2 + C', 'x + C', 'x^2/2 + C', 'A', 'A integral de 2x dx é x^2 + C, pois d/dx[x^2] = 2x.', 1),
 (6, 'A integral definida de f(x) = 1 no intervalo [0,5] é:', '0', '1', '5', '10', 'C', 'A integral de uma constante c no intervalo [a,b] é c*(b-a) = 1*(5-0) = 5.', 1);

-- Questões de Física I
MERGE INTO questoes (id, enunciado, alternativaa, alternativab, alternativac, alternativad, gabarito, justificativa, disciplina_id) VALUES
 (7, 'Um corpo em movimento retilíneo uniforme percorre 100m em 20s. Sua velocidade é:', '2 m/s', '5 m/s', '20 m/s', '100 m/s', 'B', 'Velocidade = distância / tempo = 100/20 = 5 m/s.', 2),
 (8, 'A aceleração da gravidade na superfície da Terra é aproximadamente:', '0,98 m/s²', '9,8 m/s²', '98 m/s²', '980 m/s²', 'B', 'O valor padrão de g é aproximadamente 9,8 m/s².', 2),
 (9, 'Segundo a 2ª Lei de Newton, a força resultante em um corpo é igual a:', 'massa dividida pela aceleração', 'massa vezes a velocidade', 'massa vezes a aceleração', 'massa vezes a distância', 'C', 'A 2ª Lei de Newton estabelece F = m*a (força = massa x aceleração).', 2);

-- Associação questão <-> tag
MERGE INTO questao_tags (questao_id, tag_id) VALUES
 (1, 1), (2, 1),
 (3, 2), (4, 2),
 (5, 3), (6, 3),
 (7, 4), (8, 4),
 (9, 5);

-- Questionário (US-02) - Lista de exercícios de Cálculo I
MERGE INTO questionarios (id, titulo, disciplina_id, data_disponibilizacao, prazo_entrega, status) VALUES
 (1, 'Lista 1 - Limites e Derivadas', 1, '2026-06-01T00:00:00', '2026-06-30T23:59:59', 'PUBLICADO');

MERGE INTO questionario_questoes (questionario_id, questao_id, ordem) VALUES
 (1, 1, 0),
 (1, 2, 1),
 (1, 3, 2),
 (1, 4, 3);

-- Simulado (US-05) - montado filtrando questões pela tag "Limites" e "Derivadas"
MERGE INTO simulados (id, titulo, data_disponibilizacao, prazo_entrega, status, criado_por_id) VALUES
 (1, 'Simulado - Limites e Derivadas', '2026-06-01T00:00:00', '2026-06-30T23:59:59', 'PUBLICADO', 1);

MERGE INTO simulado_disciplinas (simulado_id, disciplina_id) VALUES
 (1, 1);

MERGE INTO simulado_questoes (simulado_id, questao_id, ordem) VALUES
 (1, 1, 0),
 (1, 2, 1),
 (1, 3, 2),
 (1, 4, 3);

-- Materiais de estudo (US-08 / US-09) associados a tags
MERGE INTO materiais (id, titulo, descricao, url, disciplina_id) VALUES
 (1, 'Limites - resumo e exemplos', 'Material introdutório sobre limites de funções.', 'https://exemplo.edu/materiais/limites.pdf', 1),
 (2, 'Derivadas - regras básicas', 'Tabela de derivadas e exercícios resolvidos.', 'https://exemplo.edu/materiais/derivadas.pdf', 1),
 (3, 'Integrais - introdução', 'Vídeo introdutório sobre integrais indefinidas.', 'https://www.youtube.com/embed/exemplo-integrais', 1),
 (4, 'Cinemática - movimento uniforme', 'Material sobre MRU e MRUV.', 'https://exemplo.edu/materiais/cinematica.pdf', 2);

MERGE INTO material_tags (material_id, tag_id) VALUES
 (1, 1),
 (2, 2),
 (3, 3),
 (4, 4);

-- Ajusta as sequências de identidade do H2 para não colidir com os IDs inseridos manualmente
ALTER TABLE users ALTER COLUMN id RESTART WITH 100;
ALTER TABLE disciplinas ALTER COLUMN id RESTART WITH 100;
ALTER TABLE matriculas ALTER COLUMN id RESTART WITH 100;
ALTER TABLE tags ALTER COLUMN id RESTART WITH 100;
ALTER TABLE questoes ALTER COLUMN id RESTART WITH 100;
ALTER TABLE questionarios ALTER COLUMN id RESTART WITH 100;
ALTER TABLE simulados ALTER COLUMN id RESTART WITH 100;
ALTER TABLE materiais ALTER COLUMN id RESTART WITH 100;
