# Gabarito — consultar após tentar

1. O tema e contrato fixam filial, funcionario, cliente, categoria, fornecedor, produto, estoque, venda, item_venda e pagamento. Duas associativas registram relações N:N; não inventar entidades extras.
2. Estoque identifica produto em filial; item associa venda a produto e guarda quantidade/preço histórico.
3. PK trata identidade; FK trata referência. A mesma coluna pode cumprir os dois papéis.
4. Erros de restrição (normalmente 1062 e 1452); a operação falha. Fazer rollback da unidade de trabalho quando necessário.
5. START TRANSACTION; INSERT INTO categoria(id_categoria,nome) VALUES (2000000000,'Estudo'); SELECT * FROM categoria WHERE id_categoria=2000000000; ROLLBACK;
6. UPDATE estoque SET quantidade=quantidade+5 WHERE id_produto=1 AND id_filial=1; selecionar todas as filiais do produto antes/depois e desfazer.
7. Sem WHERE todas as linhas elegíveis são atualizadas/removidas; constraints podem rejeitar a operação. Não experimentar na carga definitiva.
8. DELETE manipula linhas; DROP remove estrutura e causa commit implícito; ROLLBACK desfaz mudanças transacionais não confirmadas.
9. SELECT id_produto,SUM(quantidade) unidades FROM item_venda GROUP BY id_produto ORDER BY unidades DESC;
10. Caminho item_venda → venda → funcionario → filial; agrupar por filial e somar quantidade × preco_unitario. Código completo em sql/03-consultas.sql.
11. SELECT * FROM estoque WHERE quantidade < quantidade_minima; adicionar JOIN produto para nome.
12. LEFT JOIN venda e WHERE v.id_venda IS NULL; alternativa: SELECT c.* FROM cliente c WHERE NOT EXISTS (SELECT 1 FROM venda v WHERE v.id_cliente=c.id_cliente);
13. WHERE filtra linhas antes da agregação; HAVING SUM(...)>1000 filtra grupos após agregação.
14. SELECT nome,preco FROM produto WHERE preco>(SELECT AVG(preco) FROM produto);
15. COUNT(*) conta linhas, COUNT(coluna) ignora NULL; SUM soma, AVG calcula média, MIN/MAX extremos. Quantidade de itens não equivale a unidades vendidas.
16. data_hora >= '2026-06-01' AND data_hora < '2026-07-01'. Intervalo semiaberto inclui todo o mês sem função sobre coluna.
17. DELETE FROM categoria WHERE id_categoria=2000000000; FK RESTRICT impede apagar pai com produtos. Usar registro de teste e rollback.
18. Duas coleções 1:N produzem combinações; pré-agregar cada uma por id_venda antes de juntar ou usar somente itens para faturamento.
19. DriverManager + Connector/J abre Connection, PreparedStatement envia SQL e ResultSet lê retorno; try-with-resources fecha tudo.
20. Profile.FULL define 1 milhão de vendas; DataGenerator.sale produz só uma por vez; lotes guardam 500 vendas/5.000 itens. PK composta exige dez produtos distintos.
21. Parâmetros separam valores de SQL; batch reduz viagens ao servidor. executeBatch não equivale a commit quando AutoCommit=false.
22. Rollback desfaz vendas/itens/pagamentos do lote atual. Quatro lotes anteriores já confirmados permanecem; nova carga total é recusada.
23. SELECT COUNT(*) FROM item_venda no banco FULL e validações. Constantes e estimativas do catálogo não provam linhas persistidas.
24. Data para períodos; cliente/data e funcionário/data para igualdade seguida de intervalo/ordem. PK, UNIQUE e FKs já têm índices de suporte; conferir SHOW INDEX.
25. EXPLAIN apresenta plano estimado; ANALYZE executa e traz medidas. Observar key/acesso/linhas e não só tempo isolado.
26. Cache aquecido reduz leituras físicas; medir repetidamente nas mesmas condições. Registrar regressão e discutir seletividade/estatísticas/custo, sem esconder resultados.
27. Filial histórica é derivada do funcionário atual; mudá-lo reatribuiria vendas antigas. Modelo deliberadamente proíbe a transferência conceitual, sem trigger de imutabilidade.
28. SQL: NN, UQ, PK, FK, CHECK. Java/validação: filhos obrigatórios, total pago e estoque da filial do item.
29. Estoque é fotografia atual; não há entidade de movimentação ou reconstrução temporal.
30. Sim, a FK de pagamento para venda não é UNIQUE. Gerador usa um por venda, suficiente para representar sua carga. Vários pagamentos devem somar o total dos itens.

Para conferir consultas, execute SQL de referência no mesmo SMALL, compare resultados e termine operações de escrita com rollback. A correção oral exige explicar o raciocínio, não decorar o texto.
