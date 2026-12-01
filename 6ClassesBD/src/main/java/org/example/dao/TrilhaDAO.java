package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.example.Trilha;
import org.example.db.DatabaseConnection;

public class TrilhaDAO {

    public void inserir(Trilha trilha) throws SQLException {
        String sql = "INSERT INTO trilha (nome, distancia_km, dificuldade) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, trilha.getNome());
            stmt.setDouble(2, trilha.getDistanciaKm());
            stmt.setString(3, trilha.getDificuldade());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    trilha.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Trilha> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, distancia_km, dificuldade FROM trilha ORDER BY id DESC";
        List<Trilha> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Trilha(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getDouble("distancia_km"),
                        rs.getString("dificuldade")
                ));
            }
        }
        return lista;
    }

    public void atualizar(Trilha trilha) throws SQLException {
        String sql = "UPDATE trilha SET nome = ?, distancia_km = ?, dificuldade = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, trilha.getNome());
            stmt.setDouble(2, trilha.getDistanciaKm());
            stmt.setString(3, trilha.getDificuldade());
            stmt.setInt(4, trilha.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM trilha WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
