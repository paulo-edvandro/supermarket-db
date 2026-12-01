# Modelo lógico e normalização

Entrega das Issues 01 e 02. O contrato de `docs/CONTRATO_BANCO.md` foi seguido sem alteração de nomes, tipos, nulabilidade e constraints. Exatamente 10 tabelas.

## Arquivos

- `modelo-logico.html`, `modelo-logico.png` e `modelo-logico.pdf`: modelo lógico em caixas de tabela, com PK, FK, chaves compostas e cardinalidade mínima e máxima nas duas pontas de cada ligação.
- `DER.html`, `DER.png` e `DER.pdf`: DER em notação entidade-relacionamento, com os relacionamentos em losango e a cardinalidade mínima e máxima anotada.
- `normalizacao.md`: revisão de 1FN, 2FN e 3FN, decisões e limitações.
- `evidencias/01-criacao-banco-vazio.txt`: execução real de `sql/01-criacao.sql` em banco vazio, com tabelas, engine e constraints.

## Chaves

Chaves primárias simples com AUTO_INCREMENT: `filial`, `categoria`, `fornecedor`, `cliente`, `funcionario`, `produto`, `venda` e `pagamento`.

Chaves primárias compostas: `estoque` em (`id_produto`, `id_filial`) e `item_venda` em (`id_venda`, `id_produto`). Nessas duas tabelas as colunas da chave são também chaves estrangeiras, porque a identificação do registro vem dos pais.

## Revisão de normalização

### Primeira forma normal

Todas as colunas guardam um único valor atômico. Não há lista de telefones na mesma linha nem repetição de produtos dentro de `venda`: cada produto comprado virou uma linha de `item_venda`. Não há coluna multivalorada nem grupo repetido.

### Segunda forma normal

As chaves compostas são `estoque` e `item_venda`, então o teste é: todo atributo depende da chave inteira, e não de parte dela.

Em `estoque`, `quantidade` e `quantidade_minima` dependem do par produto mais filial. Não existe estoque de um produto sem filial definida, nem o contrário.

Em `item_venda`, `quantidade` e `preco_unitario` dependem do par venda mais produto. O preço não pode ficar em `venda` porque cada produto tem o seu, e não pode ficar em `produto` porque é o preço praticado naquele momento.

### Terceira forma normal

Nenhum atributo dependente de outro atributo que não seja chave.

`produto` guarda apenas `id_categoria` e `id_fornecedor`, sem repetir nome ou telefone do fornecedor. `funcionario` guarda apenas `id_filial`, sem repetir cidade e endereço da filial. A cidade da venda não é copiada: chega pela filial do funcionário.

## Decisões

`item_venda` e `estoque` são entidades associativas com atributos próprios, e não apenas tabelas de ligação. Por isso receberam colunas que não pertencem a nenhum dos pais.

`preco_unitario` é cópia proposital do preço do dia da venda. Sem ela, mudar `produto.preco` alteraria o passado. É uma duplicação controlada, não violação de normalização, porque representa um fato diferente do preço atual de tabela.

`venda` não tem coluna de total. O total é a soma de quantidade por preço unitário em `item_venda` e é calculado quando necessário. Guardar o total seria uma coluna derivada, sujeita a divergir da soma real.

`id_cliente` em `venda` aceita nulo, porque existe venda sem cliente identificado. É o único campo opcional fora de `telefone` e `descricao`.

## Limitações registradas no contrato

Não há movimentação histórica de estoque: `estoque` é a fotografia atual e venda não baixa essa fotografia. Não há devoluções, impostos, promoções, status de venda nem validação de dígito verificador de CPF e CNPJ. Funcionário não muda de filial, porque isso alteraria a filial atribuída às vendas antigas.

As regras agregadas, como o total pago ser igual à soma dos itens e o item existir no estoque da filial do funcionário, não são garantidas pelo DDL: valem no programa e em `sql/04-validacao.sql`. O banco garante tipos, nulabilidade, unicidade, chaves, integridade referencial sem cascata e os CHECKs numéricos.
