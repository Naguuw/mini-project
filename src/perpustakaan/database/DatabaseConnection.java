package perpustakaan.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class DatabaseConnection {
    private static final Map<String, String> ENV = bacaEnv();

    private static Map<String, String> bacaEnv() {
        Map<String, String> env = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(".env"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] bagian = line.split("=", 2);
                if (bagian.length == 2) {
                    env.put(bagian[0].trim(), bagian[1].trim());
                }
            }
        } catch (IOException e) {
            return env;
        }
        return env;
    }

    public static Connection getConnection() throws SQLException {
        String host = ENV.get("DB_HOST");
        String port = ENV.get("DB_PORT");
        String dbName = ENV.get("DB_NAME");
        String user = ENV.get("DB_USER");
        String password = ENV.get("DB_PASSWORD");

        if (kosong(host) || kosong(port) || kosong(dbName) || kosong(user) || kosong(password)) {
            throw new SQLException("Konfigurasi database pada file .env belum lengkap. "
                    + "Periksa DB_HOST, DB_PORT, DB_NAME, DB_USER, dan DB_PASSWORD.");
        }

        String url = String.format(
            "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=true;trustServerCertificate=true;",
            host, port, dbName
        );
        return DriverManager.getConnection(url, user, password);
    }

    private static boolean kosong(String nilai) {
        return nilai == null || nilai.trim().isEmpty();
    }
}
