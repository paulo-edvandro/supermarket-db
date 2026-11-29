-- Periodo semiaberto: inclui inicio, exclui fim; aproveita indice sem DATE(coluna).
SELECT id_venda,data_hora FROM venda WHERE data_hora >= '2026-06-01' AND data_hora < '2026-07-01' ORDER BY data_hora LIMIT 20;
-- Historico de cliente (trocar 1 por outro ID).
SELECT id_venda,data_hora FROM venda WHERE id_cliente=1 ORDER BY data_hora;
-- Produtos mais vendidos: quantidade e nao apenas numero de linhas.
SELECT p.id_produto,p.nome,SUM(i.quantidade) unidades FROM produto p INNER JOIN item_venda i ON i.id_produto=p.id_produto GROUP BY p.id_produto,p.nome ORDER BY unidades DESC LIMIT 10;
-- Faturamento por filial; nao juntar pagamentos aqui (multiplicaria linhas).
SELECT f.id_filial,f.nome,SUM(i.quantidade*i.preco_unitario) faturamento FROM filial f JOIN funcionario u ON u.id_filial=f.id_filial JOIN venda v ON v.id_funcionario=u.id_funcionario JOIN item_venda i ON i.id_venda=v.id_venda GROUP BY f.id_filial,f.nome;
SELECT c.nome,SUM(i.quantidade*i.preco_unitario) faturamento FROM categoria c JOIN produto p ON p.id_categoria=c.id_categoria JOIN item_venda i ON i.id_produto=p.id_produto GROUP BY c.id_categoria,c.nome HAVING SUM(i.quantidade*i.preco_unitario)>1000;
SELECT p.nome,e.id_filial,e.quantidade,e.quantidade_minima FROM estoque e JOIN produto p ON p.id_produto=e.id_produto WHERE e.quantidade<e.quantidade_minima;
SELECT c.id_cliente,c.nome FROM cliente c LEFT JOIN venda v ON v.id_cliente=c.id_cliente WHERE v.id_venda IS NULL LIMIT 20;
SELECT COUNT(*) produtos,AVG(preco) media,MIN(preco) menor,MAX(preco) maior FROM produto;
SELECT nome,preco FROM produto WHERE preco>(SELECT AVG(preco) FROM produto) ORDER BY preco DESC LIMIT 20;
SELECT id_venda,data_hora FROM venda WHERE id_funcionario=1 AND data_hora>='2026-06-01' AND data_hora<'2026-07-01';
SELECT v.id_venda,v.data_hora,i.quantidade,i.preco_unitario FROM item_venda i JOIN venda v ON v.id_venda=i.id_venda WHERE i.id_produto=1 ORDER BY v.data_hora LIMIT 20;
