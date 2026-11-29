# Perguntas e demonstração

Responda sem consultar. O gabarito está em arquivo separado: `GABARITO_APRESENTACAO.md`. Priorize DML (4 pontos do enunciado). Estude primeiro os conceitos e depois pratique no SMALL, com rollback.

## Inicial — modelo e manipulação

1. Por que existem exatamente essas dez entidades?
2. Por que estoque tem PK composta? Por que item_venda é associativa?
3. Por que uma FK pode fazer parte de uma PK?
4. O que acontece ao inserir PK duplicada ou FK inexistente?
5. Escreva INSERT de categoria de teste e desfaça a transação.
6. Atualize estoque do produto 1 apenas na filial 1. Como provar que só ela mudou?
7. O que ocorre com UPDATE sem WHERE? E DELETE sem WHERE?
8. Qual a diferença entre DELETE, DROP e ROLLBACK?

## Intermediário — consultas DML

9. Como descobrir os produtos mais vendidos em unidades?
10. Como calcular o faturamento por filial?
11. Como localizar produtos abaixo do mínimo em cada filial?
12. Como encontrar clientes que nunca compraram usando LEFT JOIN? E NOT EXISTS?
13. Diferencie WHERE e HAVING com um exemplo de faturamento.
14. Encontre produtos acima do preço médio com uma subquery.
15. Mostre COUNT, SUM, AVG, MIN e MAX e explique o que cada um conta/agrega.
16. Como consultar um mês inteiro sem aplicar DATE() sobre a coluna filtrada?
17. Como excluir a categoria de teste sem apagar dados da carga? E se houver produtos referenciando-a?
18. Por que juntar diretamente itens e pagamentos pode inflar o faturamento?

## Avançado — execução e defesa

19. Como JDBC funciona e onde os recursos são fechados?
20. Como o programa gera dez milhões de itens sem dez milhões de objetos em memória?
21. Por que PreparedStatement e batch? executeBatch confirma a transação?
22. O que acontece se o batch de pagamentos falhar? E se for o quinto lote?
23. Como comprovar dez milhões reais? Constante do código é evidência?
24. Por que os três índices foram escolhidos e quais índices já existiam?
25. Como verificar uso de índice? EXPLAIN e EXPLAIN ANALYZE fazem a mesma coisa?
26. Qual o efeito do cache nas medições? E se a consulta piorar depois do índice?
27. Por que funcionário não pode mudar de filial neste modelo histórico?
28. Quais regras são garantidas por SQL e quais pelo Java/validação?
29. O estoque representa todas as movimentações históricas? Por quê?
30. O modelo permite vários pagamentos? O gerador os produz?

## Exercícios de recuperação ativa

Sem olhar os scripts, escreva consultas 6, 9–16. Antes de executar, descreva quantas linhas espera e por quê. Para 5–8 e 17 use SMALL e START TRANSACTION; confirme SELECT e termine com ROLLBACK. Não rode UPDATE sem WHERE na carga para “ver o que acontece”. Execute erros intencionais individualmente; clientes podem parar no primeiro erro e deixar transação aberta.

## Roteiro sugerido (sem duração obrigatória inventada)

1. **Colega:** contexto, dez entidades, DER, cardinalidades, modelo lógico, normalização e limites.
2. **Paulo:** contrato entre partes, DDL definitivo integrado e conexão JDBC; mostrar perfil/seed/batches.
3. **Paulo:** demonstrar SMALL previamente preparado, SELECT COUNT(*) no FULL somente se realmente executado, validações e evidências. Não rodar carga inteira ao vivo como dependência da apresentação.
4. **Ambos:** alternar SELECT, JOIN, GROUP BY/HAVING, INSERT/UPDATE/DELETE seguros, PK/FK, COMMIT/ROLLBACK. Cada integrante deve conseguir explicar todas as consultas.
5. **Paulo:** SHOW INDEX e planos before/after, tempos medidos e limitações.
6. **Colega e Paulo:** integração, limitações históricas, uso de IA declarado e decisões que conseguiriam alterar.

Checklist da demonstração: servidor ativo, credenciais locais, dados de estudo separados, evidências salvas, DER legível, script em texto, JAR reconstruível, logs sem senhas e divisão de falas ensaiada. Atribuir falas não elimina a necessidade de ambos estudarem DML.
