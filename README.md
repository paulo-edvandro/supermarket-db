# supermarket-db — AV3 Ambiente de Dados

UNIFOR · dupla · entrega e apresentação em **03/12/2026 pelo AVA**. Banco relacional de uma rede de supermercados, Java/JDBC e dez entidades. Sem frontend, API ou ORM.

Comece por [VALIDACAO](docs/VALIDACAO.md) para saber o que foi realmente executado. O [contrato](docs/CONTRATO_BANCO.md) e a [mensagem para o colega](docs/TAREFAS_DUPLA.md) permitem desenvolvimento independente. DER, modelo lógico, normalização e DDL definitivos ainda pertencem ao colega.

**Carga FULL executada com o DDL provisório: 10.000.000 de itens persistidos e integridade aprovada.** SMALL e MEDIUM também foram executados. Isso não substitui a integração e validação do DDL definitivo do colega.

## Preparação (PowerShell, na raiz)

Java 17+ e Maven 3.9.x. MySQL >= 8.0.18 (CHECK e EXPLAIN ANALYZE); preferir 8.4 LTS em novas instalações. Ambiente encontrado: Java 17 e MySQL 8.0.46. O script de build procura Maven no PATH ou no cache wrapper existente, sem instalar globalmente.

```powershell
java -version
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/build.ps1
# Alternativa, se Maven estiver no PATH:
mvn -f populador/pom.xml clean verify
```

ExecutionPolicy acima afeta somente o processo, sem mudar a política global. Se faltar Maven, baixar ZIP binário do site oficial, extrair em pasta pessoal e adicionar seu bin ao PATH da sessão.

Para utilizar seu servidor, copie `.env.example` para `.env` (não sobrescreva configuração existente) e preencha credenciais localmente. Variáveis de ambiente têm precedência. Formato KEY=value literal, UTF-8, sem aspas ou export. Não enviar senha pelo chat nem versionar. `SUPERMARKET_ENV_FILE` seleciona arquivo alternativo.

No **Workbench**, um administrador pode preparar acesso exclusivo (substituir a senha localmente; não executar CREATE USER se já existir):

```sql
CREATE USER 'supermarket_app'@'localhost' IDENTIFIED BY 'SUBSTITUA_POR_SENHA_LOCAL';
GRANT ALL PRIVILEGES ON supermarket_av3_small.* TO 'supermarket_app'@'localhost';
GRANT ALL PRIVILEGES ON supermarket_av3_medium.* TO 'supermarket_app'@'localhost';
GRANT ALL PRIVILEGES ON supermarket_av3_full.* TO 'supermarket_app'@'localhost';
```

Não são necessários privilégios globais. Para servidor remoto, configurar TLS VERIFY_IDENTITY com certificados. O programa não altera usuários ou configuração global do servidor.

## Instância isolada opcional

O script abaixo usa o binário MySQL já instalado, porta 3307 e dados em `.local-mysql/`, sem mexer no serviço MySQL80. Gera credenciais locais aleatórias em `.env.isolated` e `.local-mysql/admin.cnf`, ambos ignorados pelo Git. Recusa reinicializar diretório existente.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/start-isolated-mysql.ps1
$env:SUPERMARKET_ENV_FILE='.env.isolated'
Get-Content .local-mysql/stderr.log -Tail 10
```

Após confirmar `ready for connections`, remover apenas `.local-mysql/bootstrap.sql`, que contém senhas e só é necessário na primeira inicialização. Credenciais administrativas permanecem no arquivo local protegido por sua conta do Windows. Não compartilhar essa pasta. Para parar/reiniciar preservando dados:

```powershell
$adminFile = Join-Path $PWD '.local-mysql/admin.cnf'
& 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqladmin.exe' "--defaults-extra-file=$adminFile" shutdown
$serverConfig = Join-Path $PWD '.local-mysql/server.ini'
Start-Process -FilePath 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe' -ArgumentList "--defaults-file=`"$serverConfig`"" -WindowStyle Hidden
```

## SMALL

Comandos de PowerShell, **sempre na raiz**. Conferir `$LASTEXITCODE` após cada comando Java e parar em caso de falha.

```powershell
$jar='populador/target/supermarket-populador-1.0.0.jar'
New-Item -ItemType Directory -Force evidencias
java -jar $jar init SMALL
java -Xmx128m -jar $jar load SMALL 2>&1 | Tee-Object evidencias/small-load.log
java -jar $jar check-constraints SMALL 2>&1 | Tee-Object evidencias/small-constraints.log
java -jar $jar queries SMALL 2>&1 | Tee-Object evidencias/small-queries.log
java -jar $jar benchmark SMALL before 2>&1 | Tee-Object evidencias/small-before.log
java -jar $jar indexes SMALL
java -jar $jar benchmark SMALL after 2>&1 | Tee-Object evidencias/small-after.log
java -jar $jar validate SMALL
```

## MEDIUM

```powershell
java -jar $jar init MEDIUM
java -Xmx128m -jar $jar load MEDIUM 2>&1 | Tee-Object evidencias/medium-load.log
java -jar $jar benchmark MEDIUM before 2>&1 | Tee-Object evidencias/medium-before.log
java -jar $jar indexes MEDIUM
java -jar $jar benchmark MEDIUM after 2>&1 | Tee-Object evidencias/medium-after.log
java -jar $jar queries MEDIUM
```

## FULL

```powershell
java -jar $jar init FULL
java -Xmx128m -jar $jar preflight FULL
# Conferir servidor, datadir, disco desse servidor, RAM e janela de execucao.
java -Xmx128m -jar $jar load FULL --full-resources-reviewed 2>&1 | Tee-Object evidencias/full-load.log
java -Xmx128m -jar $jar benchmark FULL before 2>&1 | Tee-Object evidencias/full-before.log
java -jar $jar indexes FULL
java -Xmx128m -jar $jar benchmark FULL after 2>&1 | Tee-Object evidencias/full-after.log
java -Xmx128m -jar $jar validate FULL 2>&1 | Tee-Object evidencias/full-validation.log
java -jar $jar queries FULL
```

O sinalizador confirma revisão humana dos recursos; não mede RAM por si só. FULL não é executado automaticamente. No **Workbench**, selecionando supermarket_av3_full, comprovar:

```sql
SELECT DATABASE(), VERSION();
SELECT COUNT(*) FROM item_venda;
SHOW INDEX FROM venda;
```

Não usar TABLE_ROWS como contagem exata. Salvar resultados reais em docs/VALIDACAO.md.

| Tabela | SMALL | MEDIUM | FULL |
|---|---:|---:|---:|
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

## Falhas e integração

`init` recusa banco com objetos; `load` recusa tabelas não vazias. Não há reset ou retomada automática. Lotes anteriores a uma falha permanecem; o atual sofre rollback. Antes de limpar manualmente pelo Workbench, conferir banco exato do projeto, preservar evidências e fazer backup se necessário. Nunca apagar bancos alheios. Nenhum comando de DROP é automatizado.

`indexes` pode completar aplicação parcial: confere definição e pula índices existentes. `benchmark before` recusa presença dos índices adicionais para não produzir comparação falsa. Medição deve ocorrer antes/depois sobre a mesma carga.

Quando o colega entregar `sql/01-criacao.sql`, revisar compatibilidade, preparar SMALL vazio explicitamente e executar `java -jar $jar init SMALL --definitive`, depois repetir todos os testes. O importador aceita somente CREATE TABLE separados por ponto e vírgula, comentários em linhas iniciadas por --; sem USE, DROP, procedures, DELIMITER ou ponto e vírgula dentro de literais. DDL pode deixar tabelas parciais se falhar (commit implícito MySQL).

## Estudo e entrega

[Guia em 20 módulos](docs/GUIA_DE_ESTUDOS.md), [perguntas e demonstração](docs/PERGUNTAS_APRESENTACAO.md), [decisões](docs/DECISOES_TECNICAS.md), [checklist de requisitos](docs/REQUISITOS.md) e [uso de IA](docs/USO_IA.md).

Entregar código, documentação, diagramas e DDL definitivo em texto separado. Se AVA exigir .txt, copiar o DDL revisado para criacao-banco.txt. Excluir .env*, .local-mysql/, target/, caches e dados gigantescos. GitHub não substitui AVA. Não há push, merge ou publicação automática de Issues.
