package br.unifor.supermarket;

import java.math.BigDecimal;
import java.sql.*;

public final class Loader {
    @FunctionalInterface private interface Row { Object[] values(int id); }
    private final Connection connection;
    private final Profile profile;
    private final Config config;
    public Loader(Connection connection, Profile profile, Config config) {
        this.connection=connection; this.profile=profile; this.config=config;
    }
    public void load() throws SQLException {
        Database.requireEmpty(connection,profile);
        long start=System.nanoTime();
        connection.setAutoCommit(false);
        try {
            dimensions();
            sales(start);
        } catch (SQLException | RuntimeException ex) {
            try { connection.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
            throw ex;
        } finally { connection.setAutoCommit(true); }
        System.out.printf("Carga concluida em %.3f s%n",(System.nanoTime()-start)/1e9);
    }
    private static String digits(long value,int width) {
        return String.format(java.util.Locale.ROOT,"%0"+width+"d",value);
    }
    private void rows(String sql, int count, Row row) throws SQLException {
        try (PreparedStatement st=connection.prepareStatement(sql)) {
            for(int id=1;id<=count;id++) {
                Object[] values=row.values(id);
                for(int col=0;col<values.length;col++) st.setObject(col+1,values[col]);
                st.addBatch();
                if(id%1000==0 || id==count) { st.executeBatch(); st.clearBatch(); connection.commit(); }
            }
        }
        System.out.println("Cadastros confirmados: "+count+" — "+sql.substring(0,sql.indexOf('(')));
    }
    private void dimensions() throws SQLException {
        rows("INSERT INTO filial(id_filial,nome,cnpj,cidade,estado,endereco) VALUES (?,?,?,?,?,?)",profile.branches,
            id->new Object[]{id,"Filial "+id,digits(10_000_000L+id,14),id%2==0?"Fortaleza":"Caucaia","CE","Rua Sintetica, "+id});
        rows("INSERT INTO funcionario(id_funcionario,id_filial,nome,cpf,cargo,salario) VALUES (?,?,?,?,?,?)",profile.employees,
            id->new Object[]{id,1+(id-1)%profile.branches,"Funcionario "+id,digits(100_000L+id,11),id%10==0?"Supervisor":"Caixa",BigDecimal.valueOf(150000L+id*137L,2)});
        rows("INSERT INTO cliente(id_cliente,nome,cpf,telefone) VALUES (?,?,?,?)",profile.customers,
            id->new Object[]{id,"Cliente "+id,digits(1_000_000L+id,11),id%5==0?null:"000"+digits(id,8)});
        rows("INSERT INTO categoria(id_categoria,nome,descricao) VALUES (?,?,?)",profile.categories,
            id->new Object[]{id,"Categoria "+id,id%3==0?null:"Grupo sintetico "+id});
        rows("INSERT INTO fornecedor(id_fornecedor,nome,cnpj,telefone) VALUES (?,?,?,?)",profile.suppliers,
            id->new Object[]{id,"Fornecedor "+id,digits(20_000_000L+id,14),id%5==0?null:"000"+digits(id,8)});
        rows("INSERT INTO produto(id_produto,id_categoria,id_fornecedor,nome,codigo_barras,preco) VALUES (?,?,?,?,?,?)",profile.products,
            id->new Object[]{id,1+(id-1)%profile.categories,1+(id-1)%profile.suppliers,"Produto "+id,digits(id,14),DataGenerator.productPrice(id)});
        rows("INSERT INTO estoque(id_produto,id_filial,quantidade,quantidade_minima) VALUES (?,?,?,?)",profile.products*profile.branches,
            id->new Object[]{1+(id-1)/profile.branches,1+(id-1)%profile.branches,(id*37)%501,20+(id%30)});
    }
    private void sales(long start) throws SQLException {
        DataGenerator generator=new DataGenerator(profile,config.seed());
        try (PreparedStatement sale=connection.prepareStatement("INSERT INTO venda(id_venda,id_cliente,id_funcionario,data_hora) VALUES (?,?,?,?)");
             PreparedStatement item=connection.prepareStatement("INSERT INTO item_venda(id_venda,id_produto,quantidade,preco_unitario) VALUES (?,?,?,?)");
             PreparedStatement payment=connection.prepareStatement("INSERT INTO pagamento(id_pagamento,id_venda,forma_pagamento,valor) VALUES (?,?,?,?)")) {
            for(int id=1;id<=profile.sales;id++) {
                DataGenerator.Sale data=generator.sale(id);
                sale.setInt(1,id);
                if(data.customer()==null) sale.setNull(2,Types.INTEGER); else sale.setInt(2,data.customer());
                sale.setInt(3,data.employee()); sale.setObject(4,data.date()); sale.addBatch();
                for(DataGenerator.Item product:data.items()) {
                    item.setInt(1,id); item.setInt(2,product.product()); item.setInt(3,product.quantity());
                    item.setBigDecimal(4,product.price()); item.addBatch();
                }
                payment.setInt(1,id); payment.setInt(2,id); payment.setString(3,data.paymentMethod());
                payment.setBigDecimal(4,data.total()); payment.addBatch();
                if(id%config.batchSales()==0 || id==profile.sales) {
                    // Ordem respeita FKs. Um commit engloba as tres tabelas.
                    sale.executeBatch(); item.executeBatch(); payment.executeBatch();
                    connection.commit(); sale.clearBatch(); item.clearBatch(); payment.clearBatch();
                    if(id%10_000==0 || id==profile.sales || profile==Profile.SMALL)
                        System.out.printf("Confirmadas %,d/%,d vendas; %,d itens; %.2f s%n",id,profile.sales,(long)id*10,(System.nanoTime()-start)/1e9);
                }
            }
        }
    }
}
