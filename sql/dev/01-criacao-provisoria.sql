-- PROVISORIO: referencia executavel; DDL definitivo pertence ao colega.
-- Executar em banco vazio selecionado pelo programa; sem DROP/USE/CREATE DATABASE.
CREATE TABLE filial (
 id_filial INT AUTO_INCREMENT PRIMARY KEY,
 nome VARCHAR(100) NOT NULL, cnpj CHAR(14) NOT NULL UNIQUE,
 cidade VARCHAR(100) NOT NULL, estado CHAR(2) NOT NULL, endereco VARCHAR(255) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE funcionario (
 id_funcionario INT AUTO_INCREMENT PRIMARY KEY,
 id_filial INT NOT NULL, nome VARCHAR(100) NOT NULL, cpf CHAR(11) NOT NULL UNIQUE,
 cargo VARCHAR(50) NOT NULL, salario DECIMAL(10,2) NOT NULL,
 CONSTRAINT ck_funcionario_salario CHECK (salario >= 0),
 FOREIGN KEY (id_filial) REFERENCES filial(id_filial)
) ENGINE=InnoDB;
CREATE TABLE cliente (
 id_cliente INT AUTO_INCREMENT PRIMARY KEY,
 nome VARCHAR(100) NOT NULL, cpf CHAR(11) NOT NULL UNIQUE, telefone VARCHAR(20)
) ENGINE=InnoDB;
CREATE TABLE categoria (
 id_categoria INT AUTO_INCREMENT PRIMARY KEY,
 nome VARCHAR(100) NOT NULL UNIQUE, descricao VARCHAR(255)
) ENGINE=InnoDB;
CREATE TABLE fornecedor (
 id_fornecedor INT AUTO_INCREMENT PRIMARY KEY,
 nome VARCHAR(150) NOT NULL, cnpj CHAR(14) NOT NULL UNIQUE, telefone VARCHAR(20)
) ENGINE=InnoDB;
CREATE TABLE produto (
 id_produto INT AUTO_INCREMENT PRIMARY KEY,
 id_categoria INT NOT NULL, id_fornecedor INT NOT NULL, nome VARCHAR(150) NOT NULL,
 codigo_barras VARCHAR(14) NOT NULL UNIQUE, preco DECIMAL(10,2) NOT NULL,
 CONSTRAINT ck_produto_preco CHECK (preco > 0),
 FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria),
 FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id_fornecedor)
) ENGINE=InnoDB;
CREATE TABLE estoque (
 id_produto INT NOT NULL, id_filial INT NOT NULL,
 quantidade INT NOT NULL, quantidade_minima INT NOT NULL,
 PRIMARY KEY (id_produto,id_filial),
 CONSTRAINT ck_estoque_quantidade CHECK (quantidade >= 0),
 CONSTRAINT ck_estoque_minima CHECK (quantidade_minima >= 0),
 FOREIGN KEY (id_produto) REFERENCES produto(id_produto),
 FOREIGN KEY (id_filial) REFERENCES filial(id_filial)
) ENGINE=InnoDB;
CREATE TABLE venda (
 id_venda INT AUTO_INCREMENT PRIMARY KEY, id_cliente INT,
 id_funcionario INT NOT NULL, data_hora DATETIME NOT NULL,
 FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente),
 FOREIGN KEY (id_funcionario) REFERENCES funcionario(id_funcionario)
) ENGINE=InnoDB;
CREATE TABLE item_venda (
 id_venda INT NOT NULL, id_produto INT NOT NULL, quantidade INT NOT NULL,
 preco_unitario DECIMAL(10,2) NOT NULL,
 PRIMARY KEY (id_venda,id_produto),
 CONSTRAINT ck_item_quantidade CHECK (quantidade > 0),
 CONSTRAINT ck_item_preco CHECK (preco_unitario > 0),
 FOREIGN KEY (id_venda) REFERENCES venda(id_venda),
 FOREIGN KEY (id_produto) REFERENCES produto(id_produto)
) ENGINE=InnoDB;
CREATE TABLE pagamento (
 id_pagamento INT AUTO_INCREMENT PRIMARY KEY, id_venda INT NOT NULL,
 forma_pagamento VARCHAR(20) NOT NULL, valor DECIMAL(10,2) NOT NULL,
 CONSTRAINT ck_pagamento_valor CHECK (valor > 0),
 FOREIGN KEY (id_venda) REFERENCES venda(id_venda)
) ENGINE=InnoDB;
