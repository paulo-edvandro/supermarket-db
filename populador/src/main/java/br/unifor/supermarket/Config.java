package br.unifor.supermarket;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public record Config(String host, int port, String user, String password, long seed, int batchSales, String sslMode) {
    public static Config read() throws IOException {
        Map<String,String> values = new HashMap<>();
        Path file = Path.of(System.getenv().getOrDefault("SUPERMARKET_ENV_FILE", ".env"));
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank() || line.stripLeading().startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq < 1) throw new IllegalArgumentException(".env: use KEY=value");
                values.put(line.substring(0,eq).trim(), line.substring(eq+1));
            }
        }
        values.putAll(System.getenv());
        String host=values.getOrDefault("DB_HOST","localhost");
        if (!host.matches("[a-zA-Z0-9.-]+")) throw new IllegalArgumentException("DB_HOST invalido");
        int port=Integer.parseInt(values.getOrDefault("DB_PORT","3306"));
        int batch=Integer.parseInt(values.getOrDefault("BATCH_SALES","500"));
        if (port<1 || port>65535 || batch<1 || batch>5000) throw new IllegalArgumentException("Porta ou batch fora do limite (1..5000 vendas)");
        String mode=values.getOrDefault("DB_SSL_MODE","PREFERRED");
        if (!java.util.Set.of("PREFERRED","REQUIRED","VERIFY_CA","VERIFY_IDENTITY").contains(mode))
            throw new IllegalArgumentException("DB_SSL_MODE invalido");
        String user=values.get("DB_USER"), password=values.get("DB_PASSWORD");
        if (user==null || user.isBlank() || password==null || password.equals("preencha-localmente"))
            throw new IllegalArgumentException("Configure DB_USER e DB_PASSWORD no .env local; nunca versione a senha");
        return new Config(host,port,user,password,Long.parseLong(values.getOrDefault("SEED","20261203")),batch,mode);
    }
    // Nao usar o toString de record: ele exporia a senha.
    @Override public String toString() { return "Config[credenciais omitidas]"; }
}
