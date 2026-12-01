# Guia de estudos — implementação primeiro, domínio depois

Estude em ordem. Cada módulo termina com uma pequena aplicação; explique sem ler antes de consultar o gabarito. SQL modificador somente no SMALL e com transação. Os caminhos Java abaixo estão em `populador/src/main/java/br/unifor/supermarket/`. Testes em `populador/src/test/java/`. A modelagem definitiva permanece com o colega.

## 1. Contexto e funcionamento do supermercado

Uma filial vende produtos por meio de funcionários. Venda liga itens a pagamentos; estoque é a disponibilidade atual.

- **Onde:** docs/CONTRATO_BANCO.md; Loader.dimensions e Loader.sales.
- **Por quê:** Separar cadastro, evento de venda e fotografia do estoque permite explicar o domínio.
- **Exemplo:** Venda 1 tem dez itens e um pagamento igual ao total.
- **Erro comum:** Subtrair todas as vendas históricas do estoque atual.
- **Recuperação ativa:** De onde vem a filial de uma venda?
- **Exercício:** Trace venda → funcionário → filial no SMALL.
- **Verificação:** JOIN deve resultar em uma filial por venda; a fotografia de estoque não muda após o gerador de vendas.

## 2. Entidades e relacionamentos

Entidade representa algo relevante; relacionamento conecta ocorrências por chaves.

- **Onde:** sql/dev/01-criacao-provisoria.sql; Profile.counts.
- **Por quê:** As dez tabelas representam o escopo acordado, incluindo estoque e item_venda.
- **Exemplo:** produto referencia categoria e fornecedor.
- **Erro comum:** Guardar lista de produtos em um campo da venda.
- **Recuperação ativa:** Quais tabelas são cadastros e quais representam eventos?
- **Exercício:** Liste as dez tabelas e siga uma FK de cada tabela dependente.
- **Verificação:** Compare com CONTRATO_BANCO; não deve surgir uma décima primeira tabela.

## 3. Cardinalidades

Mínimo indica obrigatoriedade; máximo indica quantas associações são permitidas.

- **Onde:** CONTRATO_BANCO.md, tabela de cardinalidades; DataGenerator.sale.
- **Por quê:** Permite cliente opcional sem permitir funcionário ausente.
- **Exemplo:** venda.id_cliente NULL representa venda anônima; funcionário é NN.
- **Erro comum:** Achar que FK obriga todo pai a ter um filho.
- **Recuperação ativa:** Uma categoria pode existir sem produto? Uma venda finalizada pode não ter pagamento?
- **Exercício:** Identifique no contrato onde o mínimo 1 depende de Java.
- **Verificação:** FK não obriga filhos; validação vendas_sem_itens e vendas_sem_pagamentos deve retornar zero.

## 4. Primary Key e Foreign Key

PK identifica uma linha; FK exige referência existente, salvo NULL permitido.

- **Onde:** DDL provisório; ConstraintChecks.run/rejects.
- **Por quê:** Evita identidade ambígua e referências inexistentes.
- **Exemplo:** INSERT de estoque com produto inexistente deve falhar.
- **Erro comum:** Confundir ID único com relacionamento automaticamente existente.
- **Recuperação ativa:** O que acontece ao apagar categoria referenciada?
- **Exercício:** Execute check-constraints SMALL.
- **Verificação:** Mensagens esperadas incluem 1062 para duplicação e 1452 para FK; validação final aprovada.

## 5. Chaves compostas

A combinação de colunas identifica a linha.

- **Onde:** DDL estoque/item_venda; ConstraintChecks.run.
- **Por quê:** Um produto pode repetir entre filiais ou vendas, mas não dentro do mesmo par.
- **Exemplo:** (produto=1,filial=1) e (produto=1,filial=2) são diferentes.
- **Erro comum:** Atualizar estoque usando apenas id_produto.
- **Recuperação ativa:** Por que FK também pode pertencer à PK?
- **Exercício:** No SMALL, atualize estoque do produto 1 na filial 1 dentro de transação.
- **Verificação:** SELECT das duas filiais mostra só uma alterada; ROLLBACK restaura.

## 6. Entidades associativas e entidades fracas

Associativa resolve N:N e guarda atributos da associação. Identificação dependente pode ser modelada como fraca conforme a notação.

- **Onde:** CONTRATO_BANCO.md; tabelas estoque e item_venda.
- **Por quê:** Quantidade pertence ao par produto/filial ou produto/venda.
- **Exemplo:** Preço praticado está em item_venda, não só no cadastro.
- **Erro comum:** Chamar toda tabela com FK de entidade fraca.
- **Recuperação ativa:** Por que quantidade não está em venda?
- **Exercício:** Explique a diferença entre produto e item_venda usando uma mesma mercadoria em duas vendas.
- **Verificação:** Resposta deve distinguir cadastro, associação e preço histórico; confirmar terminologia com DER do colega.

## 7. Normalização

1FN evita grupos repetidos; 2FN evita dependência parcial de chave composta; 3FN evita dependência transitiva inadequada.

- **Onde:** CONTRATO_BANCO.md; docs/modelagem/ reservado ao colega.
- **Por quê:** Organizar fatos reduz anomalias de inserção, atualização e exclusão.
- **Exemplo:** nome da categoria fica em categoria; produto guarda id_categoria.
- **Erro comum:** Repetir nome da filial em cada item.
- **Recuperação ativa:** Por que preço histórico do item não é mera cópia redundante do preço atual?
- **Exercício:** Proponha dependências funcionais de estoque e produto para revisão do colega.
- **Verificação:** quantidade depende do par completo; id_produto determina seus atributos; revisão definitiva da normalização é do colega.

## 8. Tipos de dados e constraints

Tipos delimitam representação; NN, UNIQUE, CHECK e FK restringem valores.

- **Onde:** DDL provisório; DataGenerator.productPrice; ConstraintChecks.run.
- **Por quê:** DECIMAL e BigDecimal preservam centavos; texto preserva zeros de documentos.
- **Exemplo:** preco > 0 e quantidade >= 0 são condições diferentes.
- **Erro comum:** Usar double para dinheiro ou INT para CPF.
- **Recuperação ativa:** CHECK garante soma dos pagamentos?
- **Exercício:** Tente quantidade negativa e preco zero usando check-constraints.
- **Verificação:** Erros CHECK esperados; valores reais permanecem íntegros. Agregados são verificados separadamente.

## 9. DDL

Data Definition Language define estruturas e índices.

- **Onde:** sql/dev/01-criacao-provisoria.sql; sql/02-indices.sql; Main.run init.
- **Por quê:** Cria o esquema em ordem de dependência.
- **Exemplo:** CREATE TABLE categoria precede produto.
- **Erro comum:** Esperar que ROLLBACK desfaça todas as tabelas criadas no MySQL.
- **Recuperação ativa:** Por que DDL provisório não é entrega definitiva do colega?
- **Exercício:** Leia a ordem das dez CREATE TABLE e marque seus pais.
- **Verificação:** Toda tabela referenciada já deve existir; init deve confirmar exatamente dez tabelas.

## 10. DML

INSERT cria linhas, UPDATE modifica e DELETE remove. SELECT consulta dados, por vezes tratado separadamente como DQL.

- **Onde:** sql/05-exercicios-dml.sql; Loader.rows/sales.
- **Por quê:** Permite demonstrar manipulação segura do conteúdo.
- **Exemplo:** UPDATE estoque SET quantidade=quantidade+5 WHERE id_produto=1 AND id_filial=1.
- **Erro comum:** Executar UPDATE ou DELETE sem WHERE.
- **Recuperação ativa:** Qual é a diferença entre DELETE e DROP?
- **Exercício:** Execute os blocos de estudo um por vez, apenas SMALL, finalizando com rollback.
- **Verificação:** SELECT antes/depois e validação aprovam restauração. Erros propositais exigem ROLLBACK manual.

## 11. Consultas SQL

JOIN combina relações; WHERE filtra linhas; GROUP BY agrega e HAVING filtra grupos.

- **Onde:** sql/03-consultas.sql; Database.script.
- **Por quê:** Responde perguntas sobre vendas e faturamento.
- **Exemplo:** SUM(i.quantidade*i.preco_unitario) calcula faturamento dos itens.
- **Erro comum:** Juntar itens e pagamentos sem pré-agregar, multiplicando valores.
- **Recuperação ativa:** COUNT de itens equivale a SUM de quantidades?
- **Exercício:** Execute ranking e clientes sem compras; explique LEFT JOIN.
- **Verificação:** Ranking usa SUM(quantidade); clientes sem venda têm v.id_venda IS NULL; compare com NOT EXISTS.

## 12. JDBC

API Java para abrir conexões, executar SQL e ler ResultSet via driver.

- **Onde:** Database.connect; Main.run; pom.xml.
- **Por quê:** Conecta Java ao MySQL sem ORM.
- **Exemplo:** DriverManager.getConnection(url,properties).
- **Erro comum:** Abrir uma conexão para cada linha.
- **Recuperação ativa:** O driver é o banco? Onde a conexão fecha?
- **Exercício:** Trace Main → Config → Database → Loader → Validator.
- **Verificação:** Try-with-resources fecha conexão; Connector/J traduz protocolo. Config não imprime senha.

## 13. PreparedStatement

SQL com parâmetros separados dos dados.

- **Onde:** Loader.rows e Loader.sales.
- **Por quê:** Reutiliza comando e evita concatenar dados em SQL.
- **Exemplo:** item.setBigDecimal(4,product.price()).
- **Erro comum:** Usar aspas manualmente para montar valores do usuário.
- **Recuperação ativa:** É possível parametrizar nome de tabela com ? como se fosse valor?
- **Exercício:** Localize setNull para cliente e setBigDecimal para pagamento.
- **Verificação:** Valores são bindados; nomes de tabelas vêm de constantes internas, não de entrada arbitrária.

## 14. Batch inserts

Agrupa várias operações antes de enviar ao servidor.

- **Onde:** Loader.rows/sales; Config.batchSales; Database.connect.
- **Por quê:** Reduz viagens cliente/servidor sem reter toda a carga.
- **Exemplo:** 500 vendas acumulam 5.000 itens por lote.
- **Erro comum:** Confundir executeBatch com commit.
- **Recuperação ativa:** rewriteBatchedStatements faz o quê?
- **Exercício:** Compare execução SMALL em ambientes vazios com batches 50 e 500.
- **Verificação:** Validar mesmos dados com mesma seed; medir tempos reais, sem presumir ganho no volume pequeno.

## 15. Transactions

Unidade de trabalho deve confirmar ou desfazer mudanças relacionadas.

- **Onde:** Loader.load/sales; ConstraintChecks.run.
- **Por quê:** Evita confirmar venda sem seus itens/pagamento se lote falhar.
- **Exemplo:** Vendas, itens e pagamentos do lote antecedem um único commit.
- **Erro comum:** Achar que rollback desfaz commits anteriores.
- **Recuperação ativa:** Qual parte permanece após erro no quinto lote?
- **Exercício:** Desenhe o fluxo de falha entre executeBatch de itens e pagamento.
- **Verificação:** Quatro lotes anteriores permanecem; o quinto é desfeito. Retentativa total é recusada pelo banco não vazio.

## 16. Commit e rollback

Commit torna mudanças permanentes; rollback abandona mudanças ainda não confirmadas.

- **Onde:** Loader.load; sql/05-exercicios-dml.sql; ConstraintChecks.run.
- **Por quê:** Controla persistência e estudo sem comprometer carga.
- **Exemplo:** UPDATE + SELECT + ROLLBACK deve restaurar quantidade.
- **Erro comum:** Deixar sessão aberta depois de erro proposital.
- **Recuperação ativa:** AutoCommit true faz o quê?
- **Exercício:** Execute o bloco de commit que soma e subtrai 1, depois o de rollback.
- **Verificação:** Valores finais iguais aos iniciais e Validator aprovado; DDL fica fora desses exercícios.

## 17. Geração dos 10 milhões de registros

Volume nasce de 1.000.000 de vendas × 10 pares distintos persistidos.

- **Onde:** Profile.FULL; DataGenerator.sale; Loader.sales.
- **Por quê:** A tabela associativa é grande sem violar PK composta.
- **Exemplo:** COUNT(*) FROM item_venda é a comprovação exata.
- **Erro comum:** Apresentar constante do código ou TABLE_ROWS como contagem real.
- **Recuperação ativa:** Como o uso de memória fica limitado?
- **Exercício:** Calcule volume e estime duração a partir de MEDIUM, declarando a incerteza.
- **Verificação:** Aritmética dá 10 milhões; só COUNT(*) no FULL prova execução; estimativa de tempo não é resultado.

## 18. Índices

Estrutura auxiliar ordenada acelera acesso seletivo e custa escrita/disco.

- **Onde:** sql/02-indices.sql; Benchmark.indexes; DECISOES_TECNICAS.md.
- **Por quê:** Atende período global e histórico por cliente/funcionário.
- **Exemplo:** (id_cliente,data_hora) começa pela igualdade do cliente.
- **Erro comum:** Criar índice repetindo PK/FK sem conferir SHOW INDEX.
- **Recuperação ativa:** Esse composto atende bem filtro só por data?
- **Exercício:** Leia SHOW INDEX antes/depois e identifique prefixos.
- **Verificação:** Três índices adicionais definidos; suporte à FK pode ser substituído pelo composto pelo InnoDB.

## 19. EXPLAIN

Plano estimado mostra acesso escolhido; ANALYZE executa e mede.

- **Onde:** Benchmark.run/QUERIES.
- **Por quê:** Permite justificar índice por evidência.
- **Exemplo:** EXPLAIN SELECT ... WHERE data_hora >= inicio AND data_hora < fim.
- **Erro comum:** Confundir custo estimado com milissegundos reais.
- **Recuperação ativa:** Por que scan pode vencer índice no SMALL?
- **Exercício:** Compare before/after no mesmo perfil e calcule mediana de cinco tempos.
- **Verificação:** Observe key/acesso/linhas e planos; documente cache aquecido e qualquer regressão, sem inventar ganho.

## 20. Validação da integridade

Combina contagens e invariantes para verificar resultado persistido.

- **Onde:** Validator.validate; sql/04-validacao.sql; ConstraintChecks.run.
- **Por quê:** Constraints isoladas não bastam para regras agregadas.
- **Exemplo:** Totais pré-agregados de itens e pagamentos devem ser iguais.
- **Erro comum:** Somar após join direto de duas relações 1:N.
- **Recuperação ativa:** Que regras SQL não consegue impor sozinho neste modelo?
- **Exercício:** Rode validate; explique cada consulta que retorna violações.
- **Verificação:** Contagens iguais ao perfil e todas as 22 consultas de violações retornam zero; validar de novo após integração.
