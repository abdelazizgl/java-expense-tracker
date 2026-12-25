package gestiondepenses.dao;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Db {

    private static final Path DB_PATH =
            Paths.get(System.getProperty("user.home"), "gestiondepenses.db");

    private static final String URL = "jdbc:sqlite:" + DB_PATH.toString();

    static {
        init();
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL);
    }

    private static void init() {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL
                )
            """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS operations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    date TEXT NOT NULL,
                    type TEXT NOT NULL,
                    category TEXT NOT NULL,
                    amount REAL NOT NULL,
                    note TEXT,
                    FOREIGN KEY(user_id) REFERENCES users(id)
                )
            """);

        } catch (Exception e) {
            throw new RuntimeException("DB init failed", e);
        }
    }

    public static String dbLocation() {
        return DB_PATH.toString();
    }
}
