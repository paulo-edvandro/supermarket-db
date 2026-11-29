# Contrato inicial v1 — para revisão conjunta

Não houve alteração dos atributos solicitados. O DDL provisório implementa este contrato. Exatamente 10 tabelas, InnoDB, utf8mb4. Identificadores são INT assinados. PK simples tem AUTO_INCREMENT; o gerador fornece IDs sequenciais explícitos em banco vazio para evitar consultas por linha. CPF/CNPJ/código de barras são textos sintéticos, não documentos verificados.

Legenda: PK = chave primária; FK = chave estrangeira; UQ = único; NN = NOT NULL. Todos os campos são NN salvo os explicitamente opcionais. PKs compostas tornam seus componentes NN.

| Tabela | Atributos |
|---|---|
| filial | id_filial INT PK AI; nome VARCHAR(100); cnpj CHAR(14) UQ; cidade VARCHAR(100); estado CHAR(2); endereco VARCHAR(255) |
| funcionario | id_funcionario INT PK AI; id_filial INT FK filial; nome VARCHAR(100); cpf CHAR(11) UQ; cargo VARCHAR(50); salario DECIMAL(10,2) CHECK >= 0 |
| cliente | id_cliente INT PK AI; nome VARCHAR(100); cpf CHAR(11) UQ; telefone VARCHAR(20) opcional |
| categoria | id_categoria INT PK AI; nome VARCHAR(100) UQ; descricao VARCHAR(255) opcional |
| fornecedor | id_fornecedor INT PK AI; nome VARCHAR(150); cnpj CHAR(14) UQ; telefone VARCHAR(20) opcional |
| produto | id_produto INT PK AI; id_categoria INT FK categoria; id_fornecedor INT FK fornecedor; nome VARCHAR(150); codigo_barras VARCHAR(14) UQ; preco DECIMAL(10,2) CHECK > 0 |
| estoque | id_produto INT FK produto; id_filial INT FK filial; quantidade INT CHECK >= 0; quantidade_minima INT CHECK >= 0; PK(id_produto,id_filial) |
| venda | id_venda INT PK AI; id_cliente INT FK cliente opcional; id_funcionario INT FK funcionario; data_hora DATETIME |
| item_venda | id_venda INT FK venda; id_produto INT FK produto; quantidade INT CHECK > 0; preco_unitario DECIMAL(10,2) CHECK > 0; PK(id_venda,id_produto) |
| pagamento | id_pagamento INT PK AI; id_venda INT FK venda; forma_pagamento VARCHAR(20); valor DECIMAL(10,2) CHECK > 0 |

## Cardinalidades esperadas (entrada para revisão do colega)

| Pai → filho | Filhos por pai | Pais por filho |
|---|---|---|
| filial → funcionario | 0..N | 1..1 |
| filial → estoque | 0..N | 1..1 |
| categoria → produto | 0..N | 1..1 |
| fornecedor → produto | 0..N | 1..1 |
| produto → estoque | 0..N | 1..1 |
| produto → item_venda | 0..N | 1..1 |
| funcionario → venda | 0..N | 1..1 |
| cliente → venda | 0..N | 0..1 |
| venda → item_venda | 1..N | 1..1 |
| venda → pagamento | 1..N na venda finalizada | 1..1 |

Permitir cadastros ainda não utilizados explica os mínimos zero. Não existe coluna de status de venda: o populador persiste apenas vendas completas. Dez itens e um pagamento por venda são escolhas de geração, não limites do modelo.

## Onde cada regra é garantida

SQL: tipos, NN, UQ, PK, FKs e CHECKs numéricos. FKs sem cascata (RESTRICT/NO ACTION): apagar pai referenciado deve falhar. FKs não garantem que o pai tenha filhos. CHECK não pode somar outras linhas/tabelas.

Java e `sql/04-validacao.sql`: venda com itens e pagamentos; total pago igual a soma de quantidade × preço histórico; item existente no estoque da filial do funcionário. Inserção da venda, dos itens e pagamento ocorre na mesma transação. SQL manual externo pode violar essas regras agregadas; validar após qualquer alteração. Não há triggers nem garantia concorrente dessas regras para escritores externos.

Limitações deliberadas: funcionário não muda de filial. Alterá-lo mudaria retrospectivamente a filial atribuída às vendas antigas; preservar histórico real exigiria revisar o modelo (não autorizado aqui). Estoque é fotografia atual; vendas históricas não baixam essa fotografia. Não há movimentações históricas, impostos, devoluções, promoções ou validação de dígitos verificadores. `preco_unitario` congela o preço comercial e pode diferir de `produto.preco`.

`estoque` e `item_venda` são entidades associativas com atributos e identificação composta derivada dos pais. A classificação como entidade fraca depende da notação do DER adotada; não confundir toda FK com entidade fraca. A justificativa definitiva de normalização cabe ao colega.

Integração: revisar nomes/tipos/nulabilidade/constraints; criar o DDL definitivo em banco exclusivo vazio, executar SMALL, consultas e validações. Mudanças incompatíveis devem ser discutidas antes de alterar este contrato ou o gerador.
