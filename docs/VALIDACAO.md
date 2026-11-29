# Evidências de execução

Execução iniciada em 28/11/2026 e revisão/benchmarks FULL continuados em 29/11/2026 (America/Fortaleza), com DDL **provisório**. Código da carga: commit b359fb3. Seed 20261203, batch de 500 vendas, Java -Xmx128m, MySQL 8.0.46 em localhost:3307, instância isolada `.local-mysql/data`. Buffer pool 64 MiB, performance_schema desligado, binlog desligado somente nessa instância. Nenhuma configuração do serviço MySQL80 foi alterada.

## Ambiente

- Repositório inicial limpo, main, commit 0984859. Remoto já existente: paulo-edvandro/supermarket-db. Trabalho em feature/data-generator; sem push ou merge.
- Temurin Java 17.0.21; Maven 3.9.16 encontrado no cache wrapper; MySQL instalado 8.0.46. GitHub CLI ausente; Issues não publicadas.
- Disco inicial: 93.357.641.728 bytes livres. Preflight FULL: 89.568.149.504 bytes livres no volume do datadir confirmado. RAM total 8.301.043.712 bytes; amostras de disponível aproximadamente 0,56–0,75 GB. JVM e buffer pool limitados; máquina sob pressão de memória, importante limitação das medições.
- Credenciais do serviço existente não foram utilizadas. Script criou instância própria em porta 3307 com senhas aleatórias locais e TLS. bootstrap.sql foi removido depois da inicialização. Arquivos de credenciais/dados são ignorados pelo Git.

## Testes

Maven verify: **5 testes, 0 falhas, 0 erros, 0 ignorados**. Testam mesma seed, diferença entre seeds, produtos únicos, referências em faixas válidas, totais BigDecimal, preço positivo e volumes configurados. Não são substitutos dos testes MySQL.

SMALL: carga concluída em **0,691 s**, dez tabelas e **22 consultas de integridade com zero violações**. Testes reais confirmaram nove rejeições esperadas (PK simples/composta, FK, CHECKs e NOT NULL), UPDATE observado e ROLLBACK restaurando quantidade. Nova validação após testes aprovada. Onze consultas de exemplo executadas.

Proteções de repetição testadas: `load SMALL` e `init SMALL` retornaram código 1 e recusaram banco já populado. Validação posterior confirmou as mesmas contagens e zero violações. Nenhum dado foi apagado ou duplicado.

MEDIUM: carga concluída em **23,647 s**, dez tabelas e 22 verificações aprovadas. Consultas de exemplo executadas; três índices adicionais aplicados, SHOW INDEX e EXPLAIN/ANALYZE executados antes/depois.

FULL: **carga concluída em 2.586,040 segundos (43 min 6,040 s)**. O processo retornou código 0. `Validator.validate` executou `SELECT COUNT(*) FROM item_venda`, retornando **10.000.000**, e confirmou as dez contagens abaixo. Todas as 22 consultas de integridade retornaram zero violações. Fonte integral: `docs/evidencias/load-FULL.txt`.

| Tabela | SMALL verificado | MEDIUM verificado | FULL verificado |
|---|---:|---:|---|
| filial | 2 | 10 | 10 |
| funcionario | 10 | 500 | 500 |
| cliente | 100 | 10.000 | 100.000 |
| categoria | 5 | 30 | 30 |
| fornecedor | 10 | 200 | 200 |
| produto | 50 | 5.000 | 5.000 |
| estoque | 100 | 50.000 | 50.000 |
| venda | 100 | 10.000 | 1.000.000 |
| item_venda | 1.000 | 100.000 | 10.000.000 |
| pagamento | 100 | 10.000 | 1.000.000 |

## Medições reais — medianas de cinco amostras, ms

| Perfil/consulta | Antes | Depois |
|---|---:|---:|
| SMALL: período de um dia | 5,817 | 3,054 |
| SMALL: histórico cliente 1 | 4,756 | 2,663 |
| SMALL: funcionário 1 em junho | 7,379 | 3,310 |
| MEDIUM: período de um dia | 13,995 | 2,277 |
| MEDIUM: histórico cliente 1 | 6,179 | 2,652 |
| MEDIUM: funcionário 1 em junho | 6,167 | 3,289 |
| FULL: período de um dia | 655,401 | 4,688 |
| FULL: histórico cliente 1 | 3,705 | 5,152 |
| FULL: funcionário 1 em junho | 36,520 | 8,990 |

MEDIUM: filtro por data passou de table scan (10.000 linhas reais no plano) para covering index range scan (31 linhas). Índice idx_venda_data escolhido. Histórico passou a idx_venda_cliente_data e sem filesort; funcionário/período passou a idx_venda_funcionario_data. Índices antigos isolados de FKs foram substituídos automaticamente pelo InnoDB.

**Limitação importante:** cliente 1 não tem vendas em SMALL/MEDIUM; funcionário 1 não teve vendas em junho no MEDIUM. Essas consultas vazias testam acesso e plano, mas não demonstram ganho no processamento de um histórico preenchido. No FULL, o cliente 1 tem seis vendas e o funcionário 1 tem 149 vendas em junho. Diferenças de poucos milissegundos têm ruído de ambiente/JDBC/cache; não generalizar fatores de aceleração.

FULL: idx_venda_data substituiu varredura de 1.000.000 de linhas por range scan coberto de 2.738 entradas; idx_venda_funcionario_data reduziu o acesso de 2.024 vendas do funcionário para a faixa de 149 do mês. idx_venda_cliente_data removeu filesort e cobriu as seis linhas, **mas a mediana medida no cliente piorou de 3,705 para 5,152 ms**. Não há ganho de tempo demonstrado para esse caso. O índice tem justificativa estrutural para histórico/ordenação, mas a amostra pequena e ruído impedem prometer aceleração. Não esconder regressões nem inferir causalidade apenas desses milissegundos.

Três índices adicionais confirmados por SHOW INDEX nos três perfis: idx_venda_data(data_hora), idx_venda_cliente_data(id_cliente,data_hora), idx_venda_funcionario_data(id_funcionario,data_hora). Os scripts e logs incluem os índices automáticos para demonstrar que não foram duplicados indiscriminadamente.

EXPLAIN ANALYZE e uma execução extra aquecem cache antes das cinco amostras. Dados/perfil/seed/consultas iguais antes/depois, sem reexecutar carga. Horário, amostras e planos completos ficam em docs/evidencias. Tempos de carga excluem conexão inicial e validação final; não representam duração de ponta a ponta do comando.

## Falhas observadas e limites

Primeiro build falhou ao acessar Maven Central por restrição do sandbox; build autorizado baixou dependências e passou. Recompilação dentro do sandbox encontrou restrição de acesso ao cache; execução autorizada passou. Nenhuma ferramenta foi instalada globalmente.

Uma tentativa de queries SMALL falhou com SQLState 08S01 (comunicação, antes de obter conexão). Repetições passaram sem alteração de dados. Causa exata não demonstrada; não atribuir com certeza ao código ou servidor. A máquina estava com pouca RAM livre. Logs de falha e repetição foram preservados localmente.

Em 29/11, a primeira tentativa de benchmark FULL repetia desnecessariamente a auditoria integral já aprovada. Foi interrompida ainda na consulta de órfãos, antes de medir ou criar índices; dados não foram alterados. O commit e9f912c separou `Validator.checkCounts` da auditoria `validate`. Build e cinco testes passaram novamente, assim como validate SMALL. As medições FULL before/after utilizam essa mesma versão corrigida; SMALL/MEDIUM foram medidos na versão anterior, mantendo a mesma versão dentro de cada par. As consultas medidas não mudaram. O log interrompido não é usado como resultado de desempenho.

Não houve execução do DDL definitivo, DER ou revisão de normalização do colega; integração segue pendente. Preparação de material DML não comprova domínio oral. Issues, push, merge e entrega AVA não foram realizados.

## Diagnóstico das consultas globais

O ranking original FULL foi interrompido após observação de mais de 210 s ainda em execução. EXPLAIN mostrou busca por produto em índice secundário sem cobertura de quantidade. Atualizar as estatísticas com ANALYZE TABLE nas dez tabelas não alterou esse padrão. A versão final pré-agrega os itens e usa PRIMARY para leitura sequencial antes de buscar dez nomes. EXPLAIN ANALYZE concluiu com 10.000.000 linhas lidas e cerca de **33,387 s**. Não há medição final da versão anterior e, portanto, não é apresentado um fator de ganho.

Faturamentos foram igualmente reescritos para agregar antes dos joins. Comparação automatizada dos rankings e faturamentos em SMALL/MEDIUM: resultados idênticos aos logs originais. As alterações são apenas SELECTs; nenhum dado foi modificado e nenhum índice adicional foi criado. Planos em `ranking-plan-*.txt` e manutenção de estatísticas em `analyze-FULL.txt`.

**Execução final das onze consultas do script concluída nos três perfis, com código 0.** Resultados de ranking/faturamento resumidos em `queries-summary.txt`; transcrições completas locais em `evidencias/queries-*-otimizado.log`. Assim, as consultas finais foram verificadas também no FULL após o diagnóstico e a correção.

## Pendências e estado para retomada

Não há bloqueio de credenciais no ambiente isolado: `.env.isolated` contém o acesso local gerado. O MySQL do projeto permanece em execução na porta 3307, com dados persistidos em `.local-mysql/data`; o README explica como parar/reiniciar sem apagar nada. Não executar init/load de novo nesses bancos já preenchidos.

Permanecem: revisão conjunta do contrato; DER visual, modelo lógico, normalização e `sql/01-criacao.sql` do colega; integração e teste desse DDL definitivo; estudo e defesa oral; verificação de normas de IA; autorização para publicação no GitHub e entrega pelo AVA. Não foi verificada a visibilidade privada do remoto nem publicados commits ou Issues.
