package br.unifor.supermarket;

import java.sql.*;

public final class ConstraintChecks {
    private ConstraintChecks() {}
    public static void run(Connection c, Profile profile) throws Exception {
        if(profile!=Profile.SMALL) throw new IllegalArgumentException("Testes de escrita apenas SMALL");
        Validator.validate(c,profile);
        c.setAutoCommit(false);
        try {
            rejects(c,"INSERT INTO categoria(id_categoria,nome) VALUES (1,'Teste PK')",1062);
            rejects(c,"INSERT INTO estoque VALUES (2000000000,1,1,0)",1452);
            rejects(c,"INSERT INTO estoque VALUES (1,1,1,0)",1062);
            rejects(c,"UPDATE estoque SET quantidade=-1 WHERE id_produto=1 AND id_filial=1",3819);
            rejects(c,"UPDATE item_venda SET quantidade=0 WHERE id_venda=1",3819);
            rejects(c,"UPDATE produto SET preco=0 WHERE id_produto=1",3819);
            rejects(c,"UPDATE pagamento SET valor=0 WHERE id_pagamento=1",3819);
            rejects(c,"UPDATE funcionario SET salario=-1 WHERE id_funcionario=1",3819);
            rejects(c,"UPDATE categoria SET nome=NULL WHERE id_categoria=1",1048);
            long before=Database.scalar(c,"SELECT quantidade FROM estoque WHERE id_produto=1 AND id_filial=1");
            try(Statement st=c.createStatement()) { st.executeUpdate("UPDATE estoque SET quantidade=quantidade+7 WHERE id_produto=1 AND id_filial=1"); }
            if(Database.scalar(c,"SELECT quantidade FROM estoque WHERE id_produto=1 AND id_filial=1")!=before+7) throw new SQLException("UPDATE nao observado");
            c.rollback();
            if(Database.scalar(c,"SELECT quantidade FROM estoque WHERE id_produto=1 AND id_filial=1")!=before) throw new SQLException("ROLLBACK nao restaurou quantidade");
            System.out.println("ROLLBACK confirmado e restricoes testadas");
        } finally { c.rollback(); c.setAutoCommit(true); }
        Validator.validate(c,profile);
    }
    private static void rejects(Connection c,String sql,int expected) throws SQLException {
        Savepoint savepoint=c.setSavepoint();
        try(Statement st=c.createStatement()) {
            try { st.executeUpdate(sql); }
            catch(SQLException ex) {
                if(ex.getErrorCode()!=expected) throw ex;
                System.out.println("Rejeicao esperada confirmada: "+expected); return;
            }
            throw new SQLException("Constraint nao rejeitou operacao de teste");
        } finally { c.rollback(savepoint); c.releaseSavepoint(savepoint); }
    }
}
