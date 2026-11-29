-- Aplicar uma vez, depois da carga e da medicao baseline.
CREATE INDEX idx_venda_data ON venda(data_hora);
CREATE INDEX idx_venda_cliente_data ON venda(id_cliente,data_hora);
CREATE INDEX idx_venda_funcionario_data ON venda(id_funcionario,data_hora);
-- Nao duplicar PK(item_venda.id_venda,id_produto) ou indice FK(id_produto).
