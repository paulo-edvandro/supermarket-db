-- Periodo semiaberto: inclui inicio, exclui fim; aproveita indice sem DATE(coluna).
SELECT id_venda,data_hora FROM venda WHERE data_hora >= '2026-06-01' AND data_hora < '2026-07-01' ORDER BY data_hora LIMIT 20;
-- Historico de cliente (trocar 1 por outro ID).
SELECT id_venda,data_hora FROM venda WHERE id_cliente=1 ORDER BY data_hora;
-- Ranking global: agregar itens antes de buscar os dez nomes.
-- PRIMARY favorece leitura sequencial: o indice FK de produto nao cobre quantidade.
-- Escolha para esta consulta global, diagnosticada no FULL; nao aplicar a filtros seletivos.
SELECT p.id_produto,p.nome,r.unidades
FROM (SELECT id_produto,SUM(quantidade) unidades FROM item_venda USE INDEX (PRIMARY)
      GROUP BY id_produto ORDER BY unidades DESC,id_produto LIMIT 10) r
INNER JOIN produto p ON p.id_produto=r.id_produto
ORDER BY r.unidades DESC,p.id_produto;
-- Faturamento por filial; nao juntar pagamentos aqui (multiplicaria linhas).
-- Somar por venda antes de juntar aos cadastros reduz o numero de joins.
SELECT f.id_filial,f.nome,SUM(t.total) faturamento
FROM (SELECT id_venda,SUM(quantidade*preco_unitario) total
      FROM item_venda USE INDEX (PRIMARY) GROUP BY id_venda) t
JOIN venda v ON v.id_venda=t.id_venda
JOIN funcionario u ON u.id_funcionario=v.id_funcionario
JOIN filial f ON f.id_filial=u.id_filial GROUP BY f.id_filial,f.nome;
-- Mesma ideia por produto para faturamento por categoria.
SELECT c.nome,SUM(t.total) faturamento
FROM (SELECT id_produto,SUM(quantidade*preco_unitario) total
      FROM item_venda USE INDEX (PRIMARY) GROUP BY id_produto) t
JOIN produto p ON p.id_produto=t.id_produto
JOIN categoria c ON c.id_categoria=p.id_categoria
GROUP BY c.id_categoria,c.nome HAVING SUM(t.total)>1000;
SELECT p.nome,e.id_filial,e.quantidade,e.quantidade_minima FROM estoque e JOIN produto p ON p.id_produto=e.id_produto WHERE e.quantidade<e.quantidade_minima;
SELECT c.id_cliente,c.nome FROM cliente c LEFT JOIN venda v ON v.id_cliente=c.id_cliente WHERE v.id_venda IS NULL LIMIT 20;
SELECT COUNT(*) produtos,AVG(preco) media,MIN(preco) menor,MAX(preco) maior FROM produto;
SELECT nome,preco FROM produto WHERE preco>(SELECT AVG(preco) FROM produto) ORDER BY preco DESC LIMIT 20;
SELECT id_venda,data_hora FROM venda WHERE id_funcionario=1 AND data_hora>='2026-06-01' AND data_hora<'2026-07-01';
SELECT v.id_venda,v.data_hora,i.quantidade,i.preco_unitario FROM item_venda i JOIN venda v ON v.id_venda=i.id_venda WHERE i.id_produto=1 ORDER BY v.data_hora LIMIT 20;
