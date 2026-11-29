package br.unifor.supermarket;

import java.nio.file.Path;
import java.sql.*;
import java.util.List;

public final class Benchmark {
    private Benchmark() {}
    public static final List<String> QUERIES=List.of(
        "SELECT COUNT(*) FROM venda WHERE data_hora >= '2026-06-01' AND data_hora < '2026-06-02'",
        "SELECT id_venda,data_hora FROM venda WHERE id_cliente=1 ORDER BY data_hora",
        "SELECT COUNT(*) FROM venda WHERE id_funcionario=1 AND data_hora >= '2026-06-01' AND data_hora < '2026-07-01'");
    public static int indexCount(Connection c) throws SQLException {
        return (int)Database.scalar(c,"SELECT COUNT(DISTINCT index_name) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='venda' AND index_name IN ('idx_venda_data','idx_venda_cliente_data','idx_venda_funcionario_data')");
    }
    public static void indexes(Connection c) throws Exception {
        // Permite recuperar DDL parcial sem apagar dados; confirma definicao existente.
        for(String sql:Database.statements(Path.of("sql/02-indices.sql"))) {
            String name=sql.split("\\s+")[2];
            String columns=sql.substring(sql.indexOf('(')+1,sql.indexOf(')')).replace(" ","");
            try(PreparedStatement st=c.prepareStatement("SELECT GROUP_CONCAT(column_name ORDER BY seq_in_index) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='venda' AND index_name=?")) {
                st.setString(1,name);
                try(ResultSet rs=st.executeQuery()) {
                    rs.next(); String existing=rs.getString(1);
                    if(existing!=null) {
                        if(!existing.equals(columns)) throw new SQLException("Indice existente incompativel: "+name);
                        System.out.println("Indice ja existente: "+name); continue;
                    }
                }
            }
            try(Statement st=c.createStatement()) { st.execute(sql); }
            System.out.println("Indice criado: "+name);
        }
    }
    public static void run(Connection c, Profile p, String phase) throws Exception {
        if(!phase.equals("before") && !phase.equals("after")) throw new IllegalArgumentException("Use before ou after");
        if(indexCount(c)!=(phase.equals("before")?0:3)) throw new SQLException("Indices nao correspondem a fase "+phase);
        // A auditoria integral e feita por load/validate. Medicoes conferem contagens
        // sem repetir todos os joins de integridade sobre dez milhoes de itens.
        Validator.checkCounts(c,p);
        System.out.println("Benchmark fase="+phase+" inicio="+java.time.Instant.now());
        try(Statement st=c.createStatement()) {
            st.execute("ANALYZE TABLE venda");
            for(String table:p.counts().keySet()) {
                System.out.println("SHOW INDEX FROM "+table);
                try(ResultSet rs=st.executeQuery("SHOW INDEX FROM "+table)) { Database.print(rs); }
            }
            for(String query:QUERIES) {
                System.out.println("SQL="+query);
                try(ResultSet rs=st.executeQuery("EXPLAIN "+query)) { Database.print(rs); }
                try(ResultSet rs=st.executeQuery("EXPLAIN ANALYZE "+query)) { Database.print(rs); }
                // Aquecimento (incluindo EXPLAIN ANALYZE) e cinco repeticoes consumindo resultados.
                for(int run=0;run<=5;run++) {
                    long start=System.nanoTime(), rows=0;
                    try(ResultSet rs=st.executeQuery(query)) { while(rs.next()) { for(int col=1;col<=rs.getMetaData().getColumnCount();col++) rs.getObject(col); rows++; } }
                    System.out.printf("%s repeticao=%d linhas=%d ms=%.3f%n",run==0?"warmup":"measure",run,rows,(System.nanoTime()-start)/1e6);
                }
            }
        }
    }
}
