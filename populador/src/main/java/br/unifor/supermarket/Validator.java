package br.unifor.supermarket;

import java.nio.file.Path;
import java.sql.*;

public final class Validator {
    private Validator() {}
    public static void checkCounts(Connection c, Profile p) throws SQLException {
        Database.requireTables(c,p);
        int failures=0;
        for(var entry:p.counts().entrySet()) {
            long actual=Database.scalar(c,"SELECT COUNT(*) FROM "+entry.getKey());
            System.out.printf("COUNT %s=%d esperado=%d%n",entry.getKey(),actual,entry.getValue());
            if(actual!=entry.getValue()) failures++;
        }
        if(failures>0) throw new SQLException("Contagens incorretas: "+failures+" tabelas");
    }
    public static void validate(Connection c, Profile p) throws Exception {
        checkCounts(c,p);
        int failures=0;
        // Cada consulta retorna uma unica contagem de violacoes; todas devem ser zero.
        for(String sql:Database.statements(Path.of("sql/04-validacao.sql"))) {
            try(Statement st=c.createStatement(); ResultSet rs=st.executeQuery(sql)) {
                rs.next(); long violations=rs.getLong(1);
                System.out.println(rs.getMetaData().getColumnLabel(1)+"="+violations);
                if(violations!=0) failures++;
            }
        }
        if(failures>0) throw new SQLException("Validacao reprovada: "+failures+" verificacoes");
        System.out.println("VALIDACAO APROVADA: contagens e regras verificadas");
    }
}
