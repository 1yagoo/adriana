package org.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gerencia a conexão JDBC com o banco de dados MySQL rodando no Docker.
 */
public class DatabaseConnection {
    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "3306");
    private static final String DB_NAME = System.getenv().getOrDefault("DB_NAME", "seisclasses_db");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "appuser");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "apppass");

    private static final String URL = String.format(
            "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
            HOST, PORT, DB_NAME
    );

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Garante que todas as tabelas existam ao iniciar a aplicação.
     */
    public static void initDatabase() throws SQLException {
        String[] ddlStatements = {
                """
                CREATE TABLE IF NOT EXISTS ciclista (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(255) NOT NULL,
                    idade INT NOT NULL,
                    nivel VARCHAR(100) NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS trilha (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(255) NOT NULL,
                    distancia_km DOUBLE NOT NULL,
                    dificuldade VARCHAR(100) NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS mascara_madeira (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    origem VARCHAR(255) NOT NULL,
                    tipo_madeira VARCHAR(255) NOT NULL,
                    altura_cm DOUBLE NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS mascara_pintada (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    cor_principal VARCHAR(100) NOT NULL,
                    estilo VARCHAR(150) NOT NULL,
                    preco DOUBLE NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS mascara_cerimonial (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(255) NOT NULL,
                    finalidade VARCHAR(255) NOT NULL,
                    estado_conservacao VARCHAR(100) NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS penteado_curto (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    cor VARCHAR(100) NOT NULL,
                    textura VARCHAR(150) NOT NULL,
                    comprimento_cm DOUBLE NOT NULL
                )
                """
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.execute(ddl);
            }
        }
    }
}
