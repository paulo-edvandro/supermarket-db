-- DDL definitivo da AV3 (Ambiente de Dados), 10 tabelas InnoDB em utf8mb4.
-- Executar em um banco vazio ja selecionado: este arquivo nao cria banco,
-- nao executa USE, nao apaga nada e nao insere dados.
-- A ordem de criacao respeita as chaves estrangeiras.

CREATE TABLE filial (
  id_filial INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  cnpj CHAR(14) NOT NULL,
  cidade VARCHAR(100) NOT NULL,
  estado CHAR(2) NOT NULL,
  endereco VARCHAR(255) NOT NULL,
  CONSTRAINT uq_filial_cnpj UNIQUE (cnpj)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categoria (
  id_categoria INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  descricao VARCHAR(255),
  CONSTRAINT uq_categoria_nome UNIQUE (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE fornecedor (
  id_fornecedor INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(150) NOT NULL,
  cnpj CHAR(14) NOT NULL,
  telefone VARCHAR(20),
  CONSTRAINT uq_fornecedor_cnpj UNIQUE (cnpj)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cliente (
  id_cliente INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  cpf CHAR(11) NOT NULL,
  telefone VARCHAR(20),
  CONSTRAINT uq_cliente_cpf UNIQUE (cpf)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE funcionario (
  id_funcionario INT AUTO_INCREMENT PRIMARY KEY,
  id_filial INT NOT NULL,
  nome VARCHAR(100) NOT NULL,
  cpf CHAR(11) NOT NULL,
  cargo VARCHAR(50) NOT NULL,
  salario DECIMAL(10,2) NOT NULL,
  CONSTRAINT uq_funcionario_cpf UNIQUE (cpf),
  CONSTRAINT ck_funcionario_salario CHECK (salario >= 0),
  CONSTRAINT fk_funcionario_filial FOREIGN KEY (id_filial) REFERENCES filial (id_filial)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE produto (
  id_produto INT AUTO_INCREMENT PRIMARY KEY,
  id_categoria INT NOT NULL,
  id_fornecedor INT NOT NULL,
  nome VARCHAR(150) NOT NULL,
  codigo_barras VARCHAR(14) NOT NULL,
  preco DECIMAL(10,2) NOT NULL,
  CONSTRAINT uq_produto_codigo UNIQUE (codigo_barras),
  CONSTRAINT ck_produto_preco CHECK (preco > 0),
  CONSTRAINT fk_produto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria),
  CONSTRAINT fk_produto_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor (id_fornecedor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE estoque (
  id_produto INT NOT NULL,
  id_filial INT NOT NULL,
  quantidade INT NOT NULL,
  quantidade_minima INT NOT NULL,
  PRIMARY KEY (id_produto, id_filial),
  CONSTRAINT ck_estoque_quantidade CHECK (quantidade >= 0),
  CONSTRAINT ck_estoque_minima CHECK (quantidade_minima >= 0),
  CONSTRAINT fk_estoque_produto FOREIGN KEY (id_produto) REFERENCES produto (id_produto),
  CONSTRAINT fk_estoque_filial FOREIGN KEY (id_filial) REFERENCES filial (id_filial)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE venda (
  id_venda INT AUTO_INCREMENT PRIMARY KEY,
  id_cliente INT,
  id_funcionario INT NOT NULL,
  data_hora DATETIME NOT NULL,
  CONSTRAINT fk_venda_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
  CONSTRAINT fk_venda_funcionario FOREIGN KEY (id_funcionario) REFERENCES funcionario (id_funcionario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE item_venda (
  id_venda INT NOT NULL,
  id_produto INT NOT NULL,
  quantidade INT NOT NULL,
  preco_unitario DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (id_venda, id_produto),
  CONSTRAINT ck_item_quantidade CHECK (quantidade > 0),
  CONSTRAINT ck_item_preco CHECK (preco_unitario > 0),
  CONSTRAINT fk_item_venda FOREIGN KEY (id_venda) REFERENCES venda (id_venda),
  CONSTRAINT fk_item_produto FOREIGN KEY (id_produto) REFERENCES produto (id_produto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pagamento (
  id_pagamento INT AUTO_INCREMENT PRIMARY KEY,
  id_venda INT NOT NULL,
  forma_pagamento VARCHAR(20) NOT NULL,
  valor DECIMAL(10,2) NOT NULL,
  CONSTRAINT ck_pagamento_valor CHECK (valor > 0),
  CONSTRAINT fk_pagamento_venda FOREIGN KEY (id_venda) REFERENCES venda (id_venda)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
