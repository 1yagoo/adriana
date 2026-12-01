package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.example.Ciclista;
import org.example.db.DatabaseConnection;

public class CiclistaDAO {

    public void inserir(Ciclista ciclista) throws SQLException {
        String sql = "INSERT INTO ciclista (nome, idade, nivel) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, ciclista.getNome());
            stmt.setInt(2, ciclista.getIdade());
            stmt.setString(3, ciclista.getNivel());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    ciclista.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Ciclista> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, idade, nivel FROM ciclista ORDER BY id DESC";
        List<Ciclista> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Ciclista(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("idade"),
                        rs.getString("nivel")
                ));
            }
        }
        return lista;
    }

    public void atualizar(Ciclista ciclista) throws SQLException {
        String sql = "UPDATE ciclista SET nome = ?, idade = ?, nivel = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ciclista.getNome());
            stmt.setInt(2, ciclista.getIdade());
            stmt.setString(3, ciclista.getNivel());
            stmt.setInt(4, ciclista.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM ciclista WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
