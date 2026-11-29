package br.unifor.supermarket;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class Database {
    private Database() {}
    public static Connection connect(Config config, Profile profile, boolean serverOnly) throws SQLException {
        Properties properties=new Properties();
        properties.setProperty("user",config.user()); properties.setProperty("password",config.password());
        properties.setProperty("rewriteBatchedStatements","true");
        properties.setProperty("sslMode",config.sslMode());
        properties.setProperty("connectTimeout","10000");
        String url="jdbc:mysql://"+config.host()+":"+config.port()+"/"+(serverOnly ? "" : profile.database());
        Connection connection=DriverManager.getConnection(url,properties);
        try {
            try (Statement st=connection.createStatement(); ResultSet rs=st.executeQuery("SELECT VERSION()")) {
                rs.next(); String version=rs.getString(1);
                String[] parts=version.split("[.-]");
                int major=Integer.parseInt(parts[0]), minor=Integer.parseInt(parts[1]), patch=Integer.parseInt(parts[2]);
                if (version.toLowerCase().contains("mariadb") || major<8 || (major==8 && minor==0 && patch<18))
                    throw new SQLException("Exige MySQL >= 8.0.18 para CHECK e EXPLAIN ANALYZE");
                System.out.println("MySQL="+version+" destino="+config.host()+":"+config.port()+"/"+profile.database());
            }
            try (Statement st=connection.createStatement()) {
                st.execute("SET SESSION sql_mode='STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION'");
            }
            return connection;
        } catch (Exception ex) {
            connection.close();
            if (ex instanceof SQLException sql) throw sql;
            throw new SQLException("Nao foi possivel verificar versao MySQL",ex);
        }
    }
    public static void lock(Connection c, Profile p) throws SQLException {
        try (PreparedStatement st=c.prepareStatement("SELECT GET_LOCK(?,0)")) {
            st.setString(1,p.database()+"_loader");
            try (ResultSet rs=st.executeQuery()) {
                rs.next(); if (rs.getInt(1)!=1) throw new SQLException("Outro processo do projeto esta usando este banco");
            }
        } // O lock e liberado quando a conexao fecha.
    }
    public static long scalar(Connection c, String sql) throws SQLException {
        try (Statement st=c.createStatement(); ResultSet rs=st.executeQuery(sql)) { rs.next(); return rs.getLong(1); }
    }
    public static void requireTables(Connection c, Profile p) throws SQLException {
        List<String> actual=new ArrayList<>();
        try (Statement st=c.createStatement(); ResultSet rs=st.executeQuery(
                "SELECT table_name FROM information_schema.tables WHERE table_schema=DATABASE() AND table_type='BASE TABLE'")) {
            while(rs.next()) actual.add(rs.getString(1));
        }
        if (!new java.util.HashSet<>(actual).equals(p.counts().keySet()))
            throw new SQLException("Esquema deve conter exatamente as 10 tabelas do contrato: "+actual);
    }
    public static void requireEmpty(Connection c, Profile p) throws SQLException {
        requireTables(c,p);
        for (String table:p.counts().keySet())
            if (scalar(c,"SELECT EXISTS(SELECT 1 FROM "+table+" LIMIT 1)")!=0)
                throw new SQLException("Carga recusada: tabela "+table+" nao vazia. Nenhum dado foi apagado.");
    }
    // Leitor para os scripts deste projeto: sem procedures, DELIMITER ou ';' em literais.
    public static List<String> statements(Path path) throws Exception {
        StringBuilder sql=new StringBuilder();
        for(String line:Files.readAllLines(path)) {
            if (!line.stripLeading().startsWith("--")) sql.append(line).append('\n');
        }
        return java.util.Arrays.stream(sql.toString().split(";")).map(String::trim).filter(s->!s.isBlank()).toList();
    }
    public static void script(Connection c, Path path) throws Exception {
        for(String sql:statements(path)) {
            try(Statement st=c.createStatement()) {
                boolean result=st.execute(sql);
                if(result) try(ResultSet rs=st.getResultSet()) { print(rs); }
            }
        }
    }
    public static void print(ResultSet rs) throws SQLException {
        ResultSetMetaData metadata=rs.getMetaData();
        while(rs.next()) {
            StringBuilder row=new StringBuilder();
            for(int i=1;i<=metadata.getColumnCount();i++) {
                if(i>1) row.append(" | ");
                row.append(metadata.getColumnLabel(i)).append('=').append(rs.getString(i));
            }
            System.out.println(row);
        }
    }
}
