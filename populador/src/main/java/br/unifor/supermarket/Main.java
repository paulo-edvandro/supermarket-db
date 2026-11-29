package br.unifor.supermarket;

import java.nio.file.Path;
import java.sql.*;
import java.util.Arrays;

public final class Main {
    private Main() {}
    public static void main(String[] args) {
        try { run(args); }
        catch(Exception ex) {
            // Nao imprimir URL com credenciais nem a configuracao.
            if(ex instanceof SQLException sql)
                System.err.printf("Falha SQL: SQLState=%s codigo=%d. %s%n",sql.getSQLState(),sql.getErrorCode(),sql.getMessage());
            else System.err.println("Falha: "+ex.getMessage());
            System.exit(1);
        }
    }
    static void run(String[] args) throws Exception {
        if(args.length<2) throw new IllegalArgumentException("Uso (da raiz): java -jar populador/target/supermarket-populador-1.0.0.jar <init|load|validate|queries|indexes|benchmark|preflight> <SMALL|MEDIUM|FULL> [before|after|--definitive|--full-resources-reviewed]");
        String command=args[0];
        if(!java.util.Set.of("init","load","validate","queries","indexes","benchmark","preflight","check-constraints").contains(command))
            throw new IllegalArgumentException("Comando desconhecido");
        Profile profile=Profile.valueOf(args[1].toUpperCase(java.util.Locale.ROOT));
        Config config=Config.read();
        System.out.printf("Perfil=%s seed=%d batchSales=%d heapMaxMiB=%d%n",profile,config.seed(),config.batchSales(),Runtime.getRuntime().maxMemory()/1024/1024);
        if(command.equals("load") && profile==Profile.FULL && !Arrays.asList(args).contains("--full-resources-reviewed"))
            throw new IllegalArgumentException("Execute preflight FULL e revise disco, RAM e destino antes de usar --full-resources-reviewed");
        boolean serverOnly=command.equals("init");
        try(Connection c=Database.connect(config,profile,serverOnly)) {
            Database.lock(c,profile);
            if(serverOnly) {
                Path ddl=Path.of(Arrays.asList(args).contains("--definitive")?"sql/01-criacao.sql":"sql/dev/01-criacao-provisoria.sql");
                var statements=Database.statements(ddl); // Falhar antes de criar banco se arquivo ausente.
                // Importador aceita apenas CREATE TABLE. Evita USE/DROP em DDL recebido.
                for(String statement:statements)
                    if(!statement.matches("(?is)^CREATE\\s+TABLE\\s+.*")) throw new IllegalArgumentException("DDL deve conter apenas CREATE TABLE");
                try(Statement st=c.createStatement()) {
                    st.execute("CREATE DATABASE IF NOT EXISTS "+profile.database()+" CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");
                    c.setCatalog(profile.database());
                    if(Database.scalar(c,"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE()")!=0)
                        throw new SQLException("Init recusado: banco contem objetos. Nenhum objeto removido.");
                    Database.script(c,ddl);
                    Database.requireTables(c,profile);
                }
                System.out.println("DDL aplicado: "+ddl+" (MySQL DDL nao e atomico entre instrucoes)");
                return;
            }
            if(!profile.database().equals(c.getCatalog())) throw new SQLException("Destino inesperado");
            switch(command) {
                case "check-constraints" -> ConstraintChecks.run(c,profile);
                case "load" -> { new Loader(c,profile,config).load(); Validator.validate(c,profile); }
                case "validate" -> Validator.validate(c,profile);
                case "queries" -> Database.script(c,Path.of("sql/03-consultas.sql"));
                case "indexes" -> { Database.requireTables(c,profile); Benchmark.indexes(c); }
                case "benchmark" -> { if(args.length<3) throw new IllegalArgumentException("Informe before ou after"); Benchmark.run(c,profile,args[2]); }
                case "preflight" -> {
                    Database.requireEmpty(c,profile);
                    System.out.println("Destino exclusivo e tabelas vazias confirmados: "+profile.database());
                    System.out.println("Espaco livre no disco do projeto (NAO necessariamente do MySQL)="+Path.of(".").toFile().getUsableSpace());
                    try(Statement st=c.createStatement();ResultSet rs=st.executeQuery("SELECT @@hostname servidor,@@port porta,@@datadir datadir,@@max_allowed_packet max_packet,@@innodb_buffer_pool_size buffer_pool,@@foreign_key_checks fk_checks")) { Database.print(rs); }
                    System.out.println("Revisar disco do datadir, RAM livre e janela de execucao; reservar margem inicial de 15 GiB (estimativa, nao medicao). Nenhuma carga iniciada.");
                }
                default -> throw new IllegalArgumentException("Comando desconhecido");
            }
        }
    }
}
