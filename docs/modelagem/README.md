# Modelagem definitiva (Issues 01 a 03)

Entrega do colega para revisão. Segue `docs/CONTRATO_BANCO.md` sem alterar nomes, tipos, nulabilidade e constraints. Exatamente 10 tabelas.

## Arquivos

| Arquivo | Conteúdo | Issue |
|---|---|---|
| `DER.png`, `DER.pdf`, `DER.html` | DER visual com as 10 entidades, os 10 relacionamentos e cardinalidade mínima e máxima nas duas pontas | 01 |
| `modelo-logico.png`, `modelo-logico.pdf`, `modelo-logico.html` | Modelo lógico em caixas de tabela, com PK, FK, chaves compostas, marca de valor único (U) e de coluna que aceita nulo (*), notação pé de galinha | 02 |
| `normalizacao.md` | Revisão de 1FN, 2FN e 3FN, decisões e limitações declaradas | 02 |
| `evidencias/01-criacao-banco-vazio.txt` | Execução real de `sql/01-criacao.sql` em banco vazio | 03 |
| `../../sql/01-criacao.sql` | DDL definitivo, 10 tabelas InnoDB em utf8mb4, sem CREATE DATABASE, USE, DROP ou dados | 03 |

Os arquivos `.html` são a fonte dos diagramas. Os `.png` e `.pdf` são as versões para leitura e impressão, geradas a partir deles. A impressão é em A3 deitado; em A4 o texto fica pequeno.

## Cardinalidades usadas

| Pai para filho | Filhos por pai | Pais por filho |
|---|---|---|
| filial para funcionario | 0,N | 1,1 |
| filial para estoque | 0,N | 1,1 |
| categoria para produto | 0,N | 1,1 |
| fornecedor para produto | 0,N | 1,1 |
| produto para estoque | 0,N | 1,1 |
| produto para item_venda | 0,N | 1,1 |
| funcionario para venda | 0,N | 1,1 |
| cliente para venda | 0,N | 0,1 |
| venda para item_venda | 1,N | 1,1 |
| venda para pagamento | 1,N | 1,1 |

O zero nos mínimos vem da possibilidade de existir cadastro ainda não utilizado, como fornecedor sem produto ou cliente sem compra. `estoque` e `item_venda` têm chave primária composta, formada pelas duas chaves estrangeiras.
