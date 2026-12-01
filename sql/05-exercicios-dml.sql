-- SOMENTE supermarket_av3_small. Execute cada bloco separadamente no Workbench.
-- Erros intencionais podem interromper o cliente: depois de cada erro execute ROLLBACK.
START TRANSACTION;
INSERT INTO categoria(id_categoria,nome,descricao) VALUES (2000000000,'Categoria de estudo','Sintetica');
UPDATE categoria SET descricao='Alterada com WHERE' WHERE id_categoria=2000000000;
SELECT * FROM categoria WHERE id_categoria=2000000000;
DELETE FROM categoria WHERE id_categoria=2000000000;
ROLLBACK;

-- PK duplicada: esperado erro 1062 (execute o rollback mesmo se houver erro).
START TRANSACTION;
INSERT INTO categoria(id_categoria,nome) SELECT id_categoria,'Duplicada' FROM categoria WHERE id_categoria=1;
ROLLBACK;

-- FK inexistente: esperado erro 1452.
START TRANSACTION;
INSERT INTO estoque VALUES (2000000000,1,10,2);
ROLLBACK;

-- Chave composta: produto 1/filial 1 ja existe na carga; esperado 1062.
START TRANSACTION;
INSERT INTO estoque VALUES (1,1,10,2);
ROLLBACK;

-- Atualizar apenas uma filial; conferir e desfazer.
START TRANSACTION;
UPDATE estoque SET quantidade=quantidade+5 WHERE id_produto=1 AND id_filial=1;
SELECT * FROM estoque WHERE id_produto=1;
ROLLBACK;

-- CHECK: esperado erro de restricao, nunca quantidade negativa.
START TRANSACTION;
UPDATE estoque SET quantidade=-1 WHERE id_produto=1 AND id_filial=1;
ROLLBACK;

-- Demonstracao COMMIT sem alterar valores finais da carga.
START TRANSACTION;
UPDATE estoque SET quantidade=quantidade+1 WHERE id_produto=1 AND id_filial=1;
UPDATE estoque SET quantidade=quantidade-1 WHERE id_produto=1 AND id_filial=1;
COMMIT;
-- Nao usar DDL neste estudo: CREATE/ALTER/DROP causam commit implicito no MySQL.
