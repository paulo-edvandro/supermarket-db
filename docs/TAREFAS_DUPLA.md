# Trabalho independente e integração

Entrega e apresentação: 03/12/2026, AVA, UNIFOR, Ambiente de Dados AV3.

## Mensagem pronta para o colega

> Nossa referência é `docs/CONTRATO_BANCO.md`. Desenvolva em `feature/database-model` o DER visual, cardinalidades mínimas/máximas, modelo lógico, revisão de 1FN/2FN/3FN e DDL definitivo em `sql/01-criacao.sql`. Coloque os artefatos visuais e a documentação em `docs/modelagem/`. Existem exatamente 10 entidades. Preserve nomes, tipos, PKs compostas, FKs e nulabilidade do contrato. `sql/dev/01-criacao-provisoria.sql` é somente referência executável; não representa sua entrega definitiva. Não inclua CREATE DATABASE, USE, DROP, dados ou índices adicionais no DDL definitivo: o programa escolhe o banco e cria as tabelas, e `sql/02-indices.sql` cuida dos índices. Use InnoDB e CHECK. Se quiser alterar o contrato, descreva a proposta antes para revisarmos juntos. Valide seu DDL em banco vazio, execute SMALL e a validação. Envie os arquivos/branch para revisão; não faça merge sem alinharmos.

## Responsabilidades

- Colega: Issues 01–03, DER definitivo, modelo lógico, normalização e DDL definitivo.
- Paulo: Issues 04–05, estrutura, contrato inicial, DDL provisório, JDBC, geração, índices, testes e documentação técnica.
- Dupla: aprovação do contrato, integração, DML, demonstração e entrega (Issue 06).

Os arquivos `docs/issues/01.md` a `06.md` contêm descrições prontas. Publicação das Issues depende de autorização; nenhuma é criada automaticamente. Não é necessário conhecer o username do colega para preparar os textos. Solicitar quando forem atribuídas no GitHub.

Dependências: 01 → 02 → 03; 04 usa contrato e provisório, sem depender da conclusão de 03; 05 depende de 04 e ambiente MySQL; 06 depende de 01–05. Aprovação inicial do contrato é conjunta.

## Git e Issues

Remoto encontrado: https://github.com/paulo-edvandro/supermarket-db. Não criar outro repositório. Verificar visibilidade privada nas configurações do GitHub; não foi alterada. Branch sugerida de índices: `feature/database-indexes`; nesta entrega o código integrado fica em `feature/data-generator`, com commits separados.

Os commits desta implementação são locais. Para o colega receber o contrato agora, envie os arquivos correspondentes diretamente; para acesso pela branch no GitHub, é necessário autorizar e realizar o push posteriormente. Não presumir que os arquivos locais já estão no remoto. Nunca enviar `.env.isolated`, `.env` ou `.local-mysql/`.

Após instalar/autenticar GitHub CLI e autorizar a publicação, executar da raiz (PowerShell):

```powershell
gh auth login
gh issue create --repo paulo-edvandro/supermarket-db --title '01 — Elaborar DER e cardinalidades' --body-file docs/issues/01.md
gh issue create --repo paulo-edvandro/supermarket-db --title '02 — Elaborar modelo lógico e revisar normalização' --body-file docs/issues/02.md
gh issue create --repo paulo-edvandro/supermarket-db --title '03 — Criar scripts DDL definitivos' --body-file docs/issues/03.md
gh issue create --repo paulo-edvandro/supermarket-db --title '04 — Implementar conexão JDBC e populador' --body-file docs/issues/04.md
gh issue create --repo paulo-edvandro/supermarket-db --title '05 — Carga completa, índices e desempenho' --body-file docs/issues/05.md
gh issue create --repo paulo-edvandro/supermarket-db --title '06 — Integração e preparação para apresentação' --body-file docs/issues/06.md
```

Antes de criar, conferir Issues existentes para evitar duplicatas. Os números acima são identificadores de planejamento, não IDs reais do GitHub. Após publicação, substituir referências de dependências pelos números reais.
