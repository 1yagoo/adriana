package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.example.MascaraPintada;
import org.example.db.DatabaseConnection;

public class MascaraPintadaDAO {

    public void inserir(MascaraPintada mascara) throws SQLException {
        String sql = "INSERT INTO mascara_pintada (cor_principal, estilo, preco) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, mascara.getCorPrincipal());
            stmt.setString(2, mascara.getEstilo());
            stmt.setDouble(3, mascara.getPreco());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    mascara.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<MascaraPintada> listarTodos() throws SQLException {
        String sql = "SELECT id, cor_principal, estilo, preco FROM mascara_pintada ORDER BY id DESC";
        List<MascaraPintada> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new MascaraPintada(
                        rs.getInt("id"),
                        rs.getString("cor_principal"),
                        rs.getString("estilo"),
                        rs.getDouble("preco")
                ));
            }
        }
        return lista;
    }

    public void atualizar(MascaraPintada mascara) throws SQLException {
        String sql = "UPDATE mascara_pintada SET cor_principal = ?, estilo = ?, preco = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mascara.getCorPrincipal());
            stmt.setString(2, mascara.getEstilo());
            stmt.setDouble(3, mascara.getPreco());
            stmt.setInt(4, mascara.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM mascara_pintada WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
