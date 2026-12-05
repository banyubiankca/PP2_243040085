package inventaris;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final Path CONFIG = Path.of("config", "db.properties");

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        if (!Files.isRegularFile(CONFIG)) {
            throw new SQLException("File config/db.properties tidak ditemukan. Salin db.properties.example menjadi db.properties.");
        }

        Properties props = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG)) {
            props.load(input);
        } catch (IOException e) {
            throw new SQLException("Gagal membaca konfigurasi database.", e);
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.username");
        String password = props.getProperty("db.password", "");
        if (url == null || user == null) {
            throw new SQLException("db.url dan db.username wajib diisi.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
