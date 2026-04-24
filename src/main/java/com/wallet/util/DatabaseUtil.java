package com.wallet.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DatabaseUtil {
    private static final Pattern ENV_PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_]*)?(:([^}]*))?}");

    private static String url;
    private static String username;
    private static String password;
    private static String driver;

    static {
        Properties props = new Properties();
        try (InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                url = System.getenv("DB_URL");
                username = System.getenv("DB_USERNAME");
                password = System.getenv("DB_PASSWORD");
                driver = "org.postgresql.Driver";
            } else {
                props.load(input);
                url = resolveEnvPlaceholders(props.getProperty("db.url"));
                username = resolveEnvPlaceholders(props.getProperty("db.username"));
                password = resolveEnvPlaceholders(props.getProperty("db.password"));
                driver = resolveEnvPlaceholders(props.getProperty("db.driver", "org.postgresql.Driver"));
            }
            Class.forName(driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to initialize database configuration", e);
        }
    }

    private DatabaseUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    public static String getUrl() {
        return url;
    }

    public static String getUsername() {
        return username;
    }

    public static String getPassword() {
        return password;
    }

    private static String resolveEnvPlaceholders(String rawValue) {
        if (rawValue == null || rawValue.isEmpty()) {
            return rawValue;
        }

        Matcher matcher = ENV_PLACEHOLDER_PATTERN.matcher(rawValue);
        StringBuffer resolved = new StringBuffer();

        while (matcher.find()) {
            String envKey = matcher.group(1);
            String defaultValue = matcher.group(3);
            String envValue = envKey == null ? null : System.getenv(envKey);
            String replacement = (envValue != null && !envValue.isEmpty()) ? envValue : (defaultValue != null ? defaultValue : "");
            matcher.appendReplacement(resolved, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(resolved);
        return resolved.toString();
    }
}