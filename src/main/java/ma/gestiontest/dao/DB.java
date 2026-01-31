package ma.gestiontest.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DB {

    private static final Logger LOGGER = Logger.getLogger(DB.class.getName());
    private static final Properties FILE_PROPS = loadFileProps();

    private DB() {
    }

    public static Connection getConnection() throws SQLException {
        String url = valueOrDefault("DB_URL",
                "jdbc:mysql://localhost:3306/gestion_tests?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
        String user = valueOrDefault("DB_USER", "root");
        String password = valueOrDefault("DB_PASSWORD", "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found on classpath.", e);
        }

        ensureDatabaseExists(url, user, password);

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database connection failed. url=" + url + ", user=" + user, e);
            throw e;
        }
    }

    private static void ensureDatabaseExists(String url, String user, String password) {
        if (url == null) {
            return;
        }

        final String prefix = "jdbc:mysql://";
        int start = url.startsWith(prefix) ? prefix.length() : -1;
        if (start < 0) {
            return;
        }

        int slash = url.indexOf('/', start);
        if (slash < 0 || slash + 1 >= url.length()) {
            return;
        }

        int q = url.indexOf('?', slash + 1);
        String dbName = (q >= 0 ? url.substring(slash + 1, q) : url.substring(slash + 1)).trim();
        if (dbName.isEmpty()) {
            return;
        }

        String baseUrl = url.substring(0, slash + 1) + (q >= 0 ? url.substring(q) : "");

        try (Connection con = DriverManager.getConnection(baseUrl, user, password);
             java.sql.Statement st = con.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName.replace("`", "") + "`");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to ensure database exists. baseUrl=" + baseUrl + ", db=" + dbName, e);
        }
    }

    private static String valueOrDefault(String key, String defaultValue) {
        String v = System.getProperty(key);
        if (v == null || v.isBlank()) {
            v = System.getenv(key);
        }
        if (v == null || v.isBlank()) {
            v = FILE_PROPS.getProperty(key);
        }
        if (v == null || v.isBlank()) {
            return defaultValue;
        }
        return v;
    }

    private static Properties loadFileProps() {
        Properties props = new Properties();
        try (InputStream in = DB.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to load db.properties", e);
        }
        return props;
    }
}
