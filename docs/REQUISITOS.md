# Checklist AV3

UNIFOR, Ambiente de Dados, dupla, entrega e apresentação em 03/12/2026 pelo AVA. Nota condicionada à apresentação dos integrantes; trabalho vale 100% da AV3. Não foi informada duração obrigatória da apresentação.

| Requisito do professor | Pontos | Arquivo/evidência |
|---|---:|---|
| Tema e 10 entidades; DER e modelo lógico | 2 | CONTRATO_BANCO.md; docs/modelagem/ (definitivos pendentes do colega) |
| Criar MySQL e entregar script em texto separado | 1 | sql/dev/01-criacao-provisoria.sql; futuro sql/01-criacao.sql |
| Conectar por linguagem e popular; tabela com >=10 milhões | 2 | populador/; COUNT(*) real registrado em VALIDACAO.md quando executado |
| Responder questões DML | 4 | GUIA_DE_ESTUDOS.md; PERGUNTAS_APRESENTACAO.md; sql/05-exercicios-dml.sql; avaliação oral pendente |
| Criar índices nas tabelas mais usadas | 1 | sql/02-indices.sql; Benchmark.java; evidências em VALIDACAO.md |

## Controle de entrega

- [x] Contrato inicial e divisão de responsabilidades.
- [x] DDL provisório e Java/JDBC com perfis, batches e transações.
- [x] Scripts de consultas, índices e integridade.
- [x] Issues preparadas, sem publicação.
- [x] Material didático e declaração de IA.
- [x] SMALL e MEDIUM executados e validados no MySQL isolado.
- [x] FULL executado: 10.000.000 de itens, contagens e 22 verificações aprovadas.
- [x] Testes JUnit e rejeições reais de constraints no SMALL aprovados.
- [x] Três índices criados e comparação before/after medida nos três perfis, incluindo regressão observada no histórico de cliente FULL.
- [x] Onze consultas finais executadas nos três perfis; gargalo de agregação global diagnosticado e corrigido.
- [ ] Aprovação conjunta do contrato.
- [ ] DER, modelo lógico, normalização e DDL definitivos.
- [ ] Integração e teste do DDL definitivo.
- [ ] Estudo e demonstração oral de DML.
- [ ] Revisão final das evidências de execução em VALIDACAO.md.
- [ ] Entrega pelo AVA (GitHub não a substitui).

Os controles técnicos adicionais são solicitações do aluno, não novos critérios de nota atribuídos ao professor.
