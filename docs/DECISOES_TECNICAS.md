# Decisões técnicas

Java 17 LTS foi escolhido porque está instalado; também funciona em Java 21. Maven fixa release 17. JDBC/Connector-J 8.4.0, sem ORM. Versões fixas permitem reproduzir a construção, sem alegar serem as mais recentes.

Main coordena comandos; Config lê parâmetros; Profile define volumes; Database gerencia conexão/scripts; DataGenerator gera uma venda; Loader insere; Validator verifica; Benchmark mede; ConstraintChecks provoca erros controlados no SMALL.

Fluxo concreto do comando `load` (nomes iguais aos métodos do código):

```mermaid
flowchart TD
    A[Main.run: perfil e comando] --> B[Config.read: arquivo local e ambiente]
    B --> C[Database.connect e lock]
    C --> D[Loader.load: exigir tabelas vazias]
    D --> E[dimensions: cadastros em lotes]
    E --> F[DataGenerator.sale: uma venda por vez]
    F --> G[sales: acumular venda, dez itens e pagamento]
    G --> H[executeBatch na ordem dos pais e filhos]
    H --> I{Lote válido?}
    I -->|sim| J[commit e próximo lote]
    J --> F
    J -->|último lote| K[Validator.validate]
    I -->|falha| L[rollback do lote e encerramento]
```

Observe no código: `executeBatch()` envia operações; só `commit()` confirma. As setas não representam conexões novas: uma conexão permanece aberta durante o comando.

IDs explícitos em colunas AUTO_INCREMENT permitem referenciar pais sem SELECT por registro. A carga exige tabelas vazias. AUTO_INCREMENT continua disponível para inserções manuais posteriores.

Random com seed padrão 20261203, calendário fixo de 2026 e ordem estável reproduz vendas. Cadastros seguem fórmulas determinísticas, independentes da seed. Mudanças no código podem alterar resultados: registrar commit, seed, perfil e batch.

CPF/CNPJ/telefones e códigos de barras são textos artificiais. Não são documentos verificados. Todas as filiais têm todos os produtos, simplificando a regra do estoque. Estoque representa fotografia atual: não se baixa a quantidade atual por vendas históricas.

Cada venda tem dez produtos aleatórios distintos, quantidades 1–5, desconto histórico de 0–99 centavos, cliente opcional (~20% anônimas) e uma das quatro formas de pagamento. O modelo permite vários pagamentos; o gerador utiliza um no total exato. BigDecimal a partir de centavos inteiros evita imprecisão de double.

Uma venda é gerada por vez. PreparedStatements retêm somente o lote: padrão 500 vendas/5.000 itens; dimensões usam lotes de 1.000. Memória depende do lote, não do total de dez milhões.

Ordem: batch vendas → batch itens → batch pagamentos → commit. Falha desfaz o lote; lotes anteriores permanecem. Nova carga em banco não vazio é recusada. Não há retomada parcial ou limpeza automática. GET_LOCK por banco impede outro processo deste programa, mas não escritores externos. Não usar Workbench para alterar dados durante carga/medição.

DDL tem commits implícitos no MySQL: criação das dez tabelas não é uma transação atômica. Não desabilitar FKs. Configuração local não é versionada. TLS PREFERRED atende teste local; para remoto, usar VERIFY_IDENTITY e certificados. Não habilitar allowPublicKeyRetrieval automaticamente.

## Índices

Índice é uma estrutura ordenada que permite localizar linhas sem percorrer toda a tabela. PKs, UNIQUE e suporte a FKs já criam índices. SHOW INDEX revela os existentes; InnoDB pode substituir um índice de FK redundante por um novo composto que o suporte.

| Índice adicional | Consulta-alvo | Ordem das colunas |
|---|---|---|
| idx_venda_data(data_hora) | período global | faixa por data |
| idx_venda_cliente_data(id_cliente,data_hora) | histórico do cliente | igualdade no cliente, depois data |
| idx_venda_funcionario_data(id_funcionario,data_hora) | funcionário em período | igualdade no funcionário, depois faixa |

Compostos usam prefixo esquerdo: cliente/data não substitui data em filtro global. PK de item_venda começa em id_venda; FK de id_produto já atende acesso por produto. Não duplicar esses índices. Histórico de produto ordenado por data ainda pode exigir sort.

Ranking e faturamento globais leem muitos itens; um índice não elimina a soma. quantidade < quantidade_minima compara colunas; um índice simples não promete benefício, então não foi acrescentado. O otimizador pode preferir scan em tabelas pequenas ou filtros pouco seletivos. Índices custam disco, memória e manutenção em INSERT/UPDATE/DELETE; criar depois da carga evita essa manutenção durante a inserção.

## Comparação

Benchmark executa mesmos três SELECTs antes/depois, ANALYZE TABLE, SHOW INDEX, EXPLAIN, EXPLAIN ANALYZE, aquecimento e cinco amostras. before exige ausência dos três índices; after exige presença. Mesmos dados/perfil/seed/commit, sem escritores concorrentes. Comparar medianas, preservando amostras.

O benchmark verifica as dez contagens e as tabelas esperadas. A auditoria completa das 22 regras ocorre ao final de load e no comando validate; não é repetida a cada medição. Executar benchmark somente depois de carga validada e sem modificações externas nos dados. Contagens iguais, isoladamente, não provam todas as regras de negócio.

EXPLAIN ANALYZE executa consultas e aquece cache. São medições aquecidas, não de cache frio. Tempo JDBC inclui consumo dos resultados e comunicação; plano mostra medições do servidor. Sistema operacional, concorrência e construção de índices interferem. SMALL testa funcionalidade, não ganho representativo de escala. Não comparar custo estimado como tempo real.

## Consultas globais: gargalo encontrado no FULL

O ranking original juntava produto a todos os itens antes de agrupar. No FULL, EXPLAIN mostrou nested loop com busca pelo índice FK de produto, que não contém quantidade. Isso exige buscar os registros completos e provoca leituras dispersas. A consulta permaneceu ativa por mais de 210 segundos na observação e foi interrompida sem resultado final; não há tempo total de referência para ela.

ANALYZE TABLE atualizou estatísticas das dez tabelas, mas não mudou esse formato do plano. Estatísticas são estimativas: mesmo depois de atualizadas não substituem COUNT(*).

A versão final soma os itens antes de buscar os dez produtos vencedores. `USE INDEX (PRIMARY)` favorece leitura sequencial dos registros completos nessa agregação global. EXPLAIN ANALYZE observou 10.000.000 linhas lidas, 5.000 grupos, dez buscas de nomes e cerca de 33,387 s totais. É uma amostra real, não comparação de medianas com a versão interrompida. Não há novo índice: o hint é específico dessa consulta e deve ser reavaliado se volume, servidor ou índices mudarem. Não copiar a estratégia para consultas seletivas de um único produto.

Faturamentos também agregam antes dos joins: por venda para filial, por produto para categoria. Reduzem repetições na busca dos cadastros e conservam a mesma soma exata. Ranking e faturamentos das versões original/final foram comparados em SMALL e MEDIUM e coincidiram. As consultas finais estão em sql/03-consultas.sql; os três SELECTs do benchmark de índices não foram alterados por essa revisão.

## Recursos FULL

Volume C: tinha aproximadamente 93,36 GB livres na inspeção inicial; isso não é tamanho estimado do banco. Preflight confirma @@datadir, servidor, porta e banco vazio. Conferir disco do datadir e RAM disponível. Margem inicial recomendada: 15 GiB para dados, índices, temporários e logs; é estimativa operacional, não requisito do professor ou medição. Rever conforme MEDIUM e binlogs. Não alterar parâmetros globais do serviço existente.

## Referências

- [Connector/J](https://dev.mysql.com/doc/connectors/en/connector-j-reference-configuration-properties.html): rewriteBatchedStatements=true permite reescrever batches INSERT em múltiplos valores para reduzir viagens ao servidor. Não substitui transações; padrão é false.
- [MySQL CHECK](https://dev.mysql.com/doc/refman/8.0/en/create-table-check-constraints.html): aplicado desde 8.0.16; não cobre agregados entre tabelas.
- [EXPLAIN](https://dev.mysql.com/doc/refman/8.0/en/explain.html): EXPLAIN ANALYZE desde 8.0.18 executa a consulta.
- [Maven](https://maven.apache.org/download.cgi): distribuição portátil oficial.
